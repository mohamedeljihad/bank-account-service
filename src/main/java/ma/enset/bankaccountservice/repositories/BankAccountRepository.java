package ma.enset.bankaccountservice.repositories;

import ma.enset.bankaccountservice.entities.BankAccount;
import ma.enset.bankaccountservice.enums.AccountType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.data.rest.core.annotation.RestResource;

import java.util.List;

/**
 * Étape 3 : repository Spring Data.
 * Étape 8 : exposé en REST par Spring Data REST sur /bankAccounts.
 */
@RepositoryRestResource
public interface BankAccountRepository extends JpaRepository<BankAccount, String> {

    /** GET /bankAccounts/search/byType?t=SAVING_ACCOUNT */
    @RestResource(path = "/byType")
    List<BankAccount> findByType(@Param("t") AccountType type);
}
