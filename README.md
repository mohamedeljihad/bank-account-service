# Activité Pratique N°1 : implémentation d'un micro-service

**Mohammed ELJIHAD** · Master II-BDCC · ENSET Mohammedia · Module *Systèmes Distribués Agentiques* · Pr. Mohamed YOUSSFI

## Contexte

`bank-account-service` est un micro-service Spring Boot qui gère des comptes bancaires : création, consultation, modification et suppression. Le même modèle est exposé de quatre façons, pour comparer les approches vues en cours :

- un **web service REST** écrit à la main, qui passe par des DTO et une couche service ;
- une **API Spring Data REST** générée à partir du repository, avec des projections ;
- une **documentation Swagger** générée par springdoc ;
- une **API GraphQL**, où le client choisit les champs qu'il veut recevoir.

Vidéos de référence : [micro-service](https://www.youtube.com/watch?v=2-qIoZcvhAw) · [GraphQL](https://www.youtube.com/watch?v=FsdR09jlqaE)

## Stack et arborescence

| Élément | Version |
|---|---|
| Java | 21 |
| Spring Boot | 3.5.16 (Web, Data JPA, Data REST, GraphQL) |
| H2 | base en mémoire |
| springdoc-openapi-starter-webmvc-ui | 2.8.13 |
| Lombok | géré par Spring Boot |

```
bank-account-service/
├── pom.xml
└── src/main/
    ├── java/ma/enset/bankaccountservice/
    │   ├── BankAccountServiceApplication.java   démarrage + jeu de données (test DAO)
    │   ├── entities/      BankAccount, Customer, AccountProjection
    │   ├── enums/         AccountType (CURRENT_ACCOUNT, SAVING_ACCOUNT)
    │   ├── repositories/  BankAccountRepository, CustomerRepository
    │   ├── dto/           BankAccountRequestDTO, BankAccountResponseDTO
    │   ├── mappers/       AccountMapper
    │   ├── service/       AccountService, AccountServiceImpl
    │   ├── web/           AccountRestController, BankAccountGraphQLController
    │   └── exceptions/    CustomDataFetcherExceptionResolver (erreurs GraphQL)
    └── resources/
        ├── application.properties
        └── graphql/schema.graphqls
```

## Architecture

```
 Client (Postman, navigateur, GraphiQL)
      │
      ├── /api/bankAccounts ──────► AccountRestController ─► AccountService ─► AccountMapper
      │                                                            │              (DTO ⇄ entité)
      ├── /bankAccounts (Data REST) ───────────────────────────────┤
      │                                                            ▼
      ├── /graphql ───────────────► BankAccountGraphQLController ─► BankAccountRepository
      │                                                            CustomerRepository
      └── /swagger-ui.html                                              │
                                                                         ▼
                                                                H2 (account-db)
 Micro-service : port 8081
```

## 1. Création du projet

Projet Spring Boot (Java 21) avec les dépendances **Spring Web**, **Spring Data JPA**, **H2** et **Lombok**. Data REST, GraphQL et springdoc sont ajoutés aux étapes suivantes.

## 2. L'entité JPA `BankAccount`

| Champ | Type | Rôle |
|---|---|---|
| `id` | `String` | identifiant (UUID) |
| `createdAt` | `Date` | date de création |
| `balance` | `Double` | solde |
| `currency` | `String` | devise |
| `type` | `AccountType` | `CURRENT_ACCOUNT` ou `SAVING_ACCOUNT`, stocké en texte |
| `customer` | `Customer` | propriétaire (`@ManyToOne`) |

`Customer` (id, name) porte la relation inverse `@OneToMany`, masquée en JSON (`WRITE_ONLY`) pour éviter une boucle infinie à la sérialisation.

## 3. Le repository Spring Data

`BankAccountRepository extends JpaRepository<BankAccount, String>` fournit le CRUD sans code. On y ajoute une méthode de recherche dérivée de son nom : `findByType(AccountType type)`.

## 4. Test de la couche DAO

- Au démarrage, un `CommandLineRunner` crée 3 clients et 2 à 4 comptes par client, puis les affiche dans la console.
- Un test `@DataJpaTest` (`BankAccountRepositoryTest`) vérifie l'enregistrement et la recherche par type.

## 5. Le web service RESTful

`AccountRestController` (préfixe `/api`) :

| Méthode | Chemin | Description |
|---|---|---|
| GET | `/api/bankAccounts` | liste des comptes |
| GET | `/api/bankAccounts/{id}` | un compte (404 s'il n'existe pas) |
| POST | `/api/bankAccounts` | créer un compte : `{"balance":5000,"currency":"MAD","type":"SAVING_ACCOUNT"}` |
| PUT | `/api/bankAccounts/{id}` | modifier les champs fournis |
| DELETE | `/api/bankAccounts/{id}` | supprimer |

## 6. Tests avec un client REST

```bash
curl localhost:8081/api/bankAccounts
curl -X POST localhost:8081/api/bankAccounts -H 'Content-Type: application/json' \
     -d '{"balance":5000,"currency":"MAD","type":"SAVING_ACCOUNT"}'
curl -X PUT localhost:8081/api/bankAccounts/ID -H 'Content-Type: application/json' -d '{"balance":7500}'
curl -X DELETE localhost:8081/api/bankAccounts/ID
```

Les mêmes requêtes se font dans Postman.

## 7. Documentation Swagger

La dépendance `springdoc-openapi-starter-webmvc-ui` **2.8.13** (celle demandée, à la place de celle de la vidéo) génère la documentation OpenAPI :

- Swagger UI : `http://localhost:8081/swagger-ui.html`
- Description JSON : `http://localhost:8081/v3/api-docs`

## 8. API Spring Data REST avec projections

`spring-boot-starter-data-rest` expose les repositories annotés `@RepositoryRestResource`, sans contrôleur :

| Requête | Résultat |
|---|---|
| `GET /bankAccounts` | comptes au format HAL, paginés |
| `GET /bankAccounts?projection=p1` | uniquement `id`, `balance` et `type` |
| `GET /bankAccounts/search/byType?t=SAVING_ACCOUNT` | recherche par type (`@RestResource(path="/byType")`) |
| `GET /customers` | clients |

La projection `p1` est l'interface `AccountProjection`, annotée `@Projection(types = BankAccount.class, name = "p1")`.

## 9. DTO et mappers

- `BankAccountRequestDTO` contient ce que le client envoie (solde, devise, type).
- `BankAccountResponseDTO` contient ce que l'API renvoie.
- `AccountMapper` convertit entre entité et DTO avec `BeanUtils.copyProperties`.

L'entité JPA ne sort donc jamais du micro-service par l'API REST.

## 10. Couche service

`AccountService` / `AccountServiceImpl` (`@Service`, `@Transactional`) concentre la logique métier :

- génération de l'UUID et de la date de création ;
- modification partielle (seuls les champs fournis changent) ;
- erreur « Compte … introuvable ».

Le contrôleur REST et les mutations GraphQL passent tous deux par cette couche.

## 11. Web service GraphQL

Le schéma `src/main/resources/graphql/schema.graphqls` définit trois requêtes (`accountsList`, `bankAccountById`, `customers`) et trois mutations (`addAccount`, `updateAccount`, `deleteAccount`). `BankAccountGraphQLController` les implémente avec `@QueryMapping` et `@MutationMapping`. `CustomDataFetcherExceptionResolver` renvoie le message métier en cas d'erreur.

Interface de test : `http://localhost:8081/graphiql`

```graphql
query {
  accountsList { id balance type customer { name } }
}

mutation {
  addAccount(bankAccount: { balance: 9000, currency: "MAD", type: "CURRENT_ACCOUNT" }) { id balance }
}

query {
  customers { name bankAccounts { id balance } }
}
```

## Lancement

```bash
mvn spring-boot:run        # http://localhost:8081
mvn test                   # test de la couche DAO
```

Console H2 : `http://localhost:8081/h2-console` (URL JDBC `jdbc:h2:mem:account-db`).

## Captures

Captures prises en exécutant réellement le micro-service (`mvn package`, puis `java -jar`). Le test `@DataJpaTest` passe (`Tests run: 1, Failures: 0`).

**Test de la couche DAO** : au démarrage, le `CommandLineRunner` crée les clients et leurs comptes, puis les affiche.
![Console](captures/01-console-dao.png)

**GET `/api/bankAccounts`** : le web service REST renvoie des DTO.
![GET](captures/02-get-accounts.png)

**POST, PUT et DELETE** sur `/api/bankAccounts`, puis GET du compte supprimé (404 avec le message métier).
![CRUD](captures/03-post-put-delete.png)

**Swagger UI** (springdoc 2.8.13).
![Swagger](captures/04-swagger.png)

**Spring Data REST** : projection `p1` (seulement `id`, `type` et `balance`).
![Projection](captures/05-projection-p1.png)

**Spring Data REST** : recherche `/bankAccounts/search/byType?t=SAVING_ACCOUNT`.
![byType](captures/06-search-bytype.png)

**GraphQL : requête** : les clients et leurs comptes en un seul appel.
![Query](captures/07-graphql-query.png)

**GraphQL : mutation** `addAccount`.
![Mutation](captures/08-graphql-mutation.png)

Les mêmes requêtes GraphQL se tapent dans l'interface GraphiQL (`/graphiql`).

## Conclusion

Ce micro-service montre plusieurs façons d'exposer un même modèle :

- **Spring Data REST** donne une API complète presque sans code, mais lie l'API à la structure de la base.
- **DTO + couche service** gardent le contrôle sur ce qui entre et sort, et sur les règles métier.
- **GraphQL** laisse le client choisir les champs et parcourir les relations (compte → client → comptes) en une seule requête.
- **Swagger** documente le tout automatiquement.

Ce service sert de base aux activités suivantes : découpage en plusieurs micro-services, gateway et discovery.
