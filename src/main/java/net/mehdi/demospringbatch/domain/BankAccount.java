package net.mehdi.demospringbatch.domain;

import jakarta.persistence.*;
import lombok.*;
import net.mehdi.demospringbatch.enums.AccountType;
import net.mehdi.demospringbatch.enums.TransactionStatus;
import net.mehdi.demospringbatch.enums.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BankAccount {
    @Id String id;
    private BigDecimal balance;
    private Instant createdAt;
    private String customerId;
    @Enumerated(EnumType.STRING)
    private AccountType type;
    private String currency;

    public void apply(AccountTransaction tx) {
        if (tx.getStatus() == TransactionStatus.EXECUTED) {
            balance = tx.getType() == TransactionType.CREDIT
                    ? balance.add(tx.getAmount())
                    : balance.subtract(tx.getAmount());
        }
    }
}
