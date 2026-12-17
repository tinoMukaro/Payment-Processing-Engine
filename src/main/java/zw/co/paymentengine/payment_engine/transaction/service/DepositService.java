package zw.co.paymentengine.payment_engine.transaction.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import zw.co.paymentengine.payment_engine.account.entity.Account;
import zw.co.paymentengine.payment_engine.account.enums.AccountType;
import zw.co.paymentengine.payment_engine.account.enums.OwnershipType;
import zw.co.paymentengine.payment_engine.account.repository.AccountRepository;
import zw.co.paymentengine.payment_engine.ledger.enums.EntryType;
import zw.co.paymentengine.payment_engine.transaction.dto.PostingInstruction;
import zw.co.paymentengine.payment_engine.transaction.entity.Transaction;
import zw.co.paymentengine.payment_engine.transaction.enums.TransactionType;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DepositService {

    private final AccountRepository accountRepository;
    private final PostingService postingService;

    public Transaction deposit(
            UUID customerAccountId,
            BigDecimal amount
    ) {
        Account customer = accountRepository
                .findById(customerAccountId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Account not found"));

        if (customer.getOwnershipType() != OwnershipType.USER
                || customer.getAccountType() != AccountType.LIABILITY) {
            throw new IllegalArgumentException("Invalid customer wallet");
        }

        Account cashAccount = accountRepository
                .findByAccountNumber("SYS-CASH-USD")
                .orElseThrow(() ->
                        new IllegalStateException("System cash account missing"));

        List<PostingInstruction> instructions = List.of(
                new PostingInstruction(
                        cashAccount.getId(),
                        EntryType.DEBIT,
                        amount
                ),
                new PostingInstruction(
                        customer.getId(),
                        EntryType.CREDIT,
                        amount
                )
        );

        return postingService.post(
                TransactionType.DEPOSIT,
                amount,
                instructions
        );
    }
}
