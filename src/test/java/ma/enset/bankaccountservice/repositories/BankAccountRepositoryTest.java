package ma.enset.bankaccountservice.repositories;

import ma.enset.bankaccountservice.entities.BankAccount;
import ma.enset.bankaccountservice.enums.AccountType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

/** Étape 4 : test de la couche DAO sur une base H2 vide. */
@DataJpaTest
class BankAccountRepositoryTest {

    @Autowired
    private BankAccountRepository bankAccountRepository;

    @Test
    void savesAndFindsAccountsByType() {
        // La classe principale insère des données de démonstration au démarrage : on repart d'une table vide.
        bankAccountRepository.deleteAll();
        bankAccountRepository.save(BankAccount.builder().id("a1").balance(5000.0).currency("MAD")
                .type(AccountType.SAVING_ACCOUNT).createdAt(new Date()).build());
        bankAccountRepository.save(BankAccount.builder().id("a2").balance(1200.0).currency("MAD")
                .type(AccountType.CURRENT_ACCOUNT).createdAt(new Date()).build());

        assertThat(bankAccountRepository.findAll()).hasSize(2);
        assertThat(bankAccountRepository.findByType(AccountType.SAVING_ACCOUNT))
                .extracting(BankAccount::getId).containsExactly("a1");
    }
}
