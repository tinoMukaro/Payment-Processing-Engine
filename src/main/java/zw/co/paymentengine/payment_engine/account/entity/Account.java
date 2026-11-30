package zw.co.paymentengine.payment_engine.account.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import zw.co.paymentengine.payment_engine.account.enums.AccountStatus;
import zw.co.paymentengine.payment_engine.account.enums.AccountType;
import zw.co.paymentengine.payment_engine.account.enums.OwnershipType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull
    @Column(nullable = false, unique = true)
    private String accountNumber;

    private String ownerReference;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OwnershipType ownershipType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountType accountType;

    @Column(nullable = false, length = 3)
    private String currency = "USD";

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus status = AccountStatus.ACTIVE;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;


    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;

    protected Account() {
    }

    public Account(
            String accountNumber,
            String ownerReference,
            OwnershipType ownershipType,
            AccountType accountType
    ) {
        this.accountNumber = accountNumber;
        this.ownerReference = ownerReference;
        this.ownershipType = ownershipType;
        this.accountType = accountType;
    }


}
