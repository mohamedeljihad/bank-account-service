package ma.enset.bankaccountservice;

import ma.enset.bankaccountservice.entities.BankAccount;
import ma.enset.bankaccountservice.entities.Customer;
import ma.enset.bankaccountservice.enums.AccountType;
import ma.enset.bankaccountservice.repositories.BankAccountRepository;
import ma.enset.bankaccountservice.repositories.CustomerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@SpringBootApplication
public class BankAccountServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BankAccountServiceApplication.class, args);
    }

    /** Étape 4 : test de la couche DAO au démarrage (3 clients, 2 à 4 comptes chacun). */
    @Bean
    CommandLineRunner start(BankAccountRepository bankAccountRepository, CustomerRepository customerRepository) {
        return args -> {
            List.of("Mohammed", "Salma", "Karim").forEach(name ->
                    customerRepository.save(Customer.builder().name(name).build()));

            customerRepository.findAll().forEach(customer -> {
                for (int i = 0; i < 2 + (int) (Math.random() * 3); i++) {
                    bankAccountRepository.save(BankAccount.builder()
                            .id(UUID.randomUUID().toString())
                            .type(Math.random() > 0.5 ? AccountType.CURRENT_ACCOUNT : AccountType.SAVING_ACCOUNT)
                            .balance(10000 + Math.round(Math.random() * 90000) / 1.0)
                            .createdAt(new Date())
                            .currency("MAD")
                            .customer(customer)
                            .build());
                }
            });

            bankAccountRepository.findAll().forEach(account ->
                    System.out.printf("%s | %s | %.2f %s | %s%n", account.getId(), account.getType(),
                            account.getBalance(), account.getCurrency(), account.getCustomer().getName()));
        };
    }
}
