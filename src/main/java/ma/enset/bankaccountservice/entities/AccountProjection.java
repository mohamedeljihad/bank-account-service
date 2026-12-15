package ma.enset.bankaccountservice.entities;

import ma.enset.bankaccountservice.enums.AccountType;
import org.springframework.data.rest.core.config.Projection;

/**
 * Étape 8 : projection Spring Data REST.
 * GET /bankAccounts?projection=p1 ne renvoie que ces champs.
 */
@Projection(types = BankAccount.class, name = "p1")
public interface AccountProjection {
    String getId();
    Double getBalance();
    AccountType getType();
}
