package ma.enset.bankaccountservice.entities;

import jakarta.persistence.*;
import lombok.*;
import ma.enset.bankaccountservice.enums.AccountType;

import java.util.Date;

/** Étape 2 : l'entité JPA Compte. */
@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder @ToString(exclude = "customer")
public class BankAccount {
    @Id
    private String id;
    private Date createdAt;
    private Double balance;
    private String currency;
    @Enumerated(EnumType.STRING)
    private AccountType type;

    @ManyToOne
    private Customer customer;
}
