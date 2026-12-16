package zw.co.paymentengine.payment_engine.transaction.entity;


import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import zw.co.paymentengine.payment_engine.transaction.enums.TransactionStatus;
import zw.co.paymentengine.payment_engine.transaction.enums.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String reference;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TransactionType type;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency="USD";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionStatus status = TransactionStatus.PENDING;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reversal_of_id")
    private Transaction reversalOf;


    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;

    protected Transaction() {
    }

    public Transaction(
            String reference,
            TransactionType type,
            BigDecimal amount
    ) {
        this.reference = reference;
        this.type = type;
        this.amount = amount;
    }

    public void complete() {
        if (status != TransactionStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending transactions can be completed"
            );
        }

        this.status = TransactionStatus.COMPLETED;
    }
}
