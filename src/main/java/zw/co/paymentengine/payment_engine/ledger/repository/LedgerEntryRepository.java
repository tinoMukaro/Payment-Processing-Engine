package zw.co.paymentengine.payment_engine.ledger.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import zw.co.paymentengine.payment_engine.ledger.entity.LedgerEntry;

import java.util.List;
import java.util.UUID;

public interface LedgerEntryRepository
        extends JpaRepository<LedgerEntry, UUID> {

    Page<LedgerEntry> findByAccountIdOrderByCreatedAtDesc(
            UUID accountId,
            Pageable pageable
    );

    List<LedgerEntry> findByTransactionId(UUID transactionId);
}
