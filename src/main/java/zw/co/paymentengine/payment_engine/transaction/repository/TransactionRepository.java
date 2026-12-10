package zw.co.paymentengine.payment_engine.transaction.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import zw.co.paymentengine.payment_engine.transaction.entity.Transaction;

import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository
        extends JpaRepository<Transaction, UUID> {

    Optional<Transaction> findByReference(String reference);
}
