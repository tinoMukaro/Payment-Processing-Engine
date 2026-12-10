package zw.co.paymentengine.payment_engine.account.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import zw.co.paymentengine.payment_engine.account.entity.Account;

import java.util.Optional;
import java.util.UUID;

public interface AccountRepository
        extends JpaRepository<Account, UUID> {

    Optional<Account> findByAccountNumber(String accountNumber);

    boolean existsByAccountNumber(String accountNumber);
}
