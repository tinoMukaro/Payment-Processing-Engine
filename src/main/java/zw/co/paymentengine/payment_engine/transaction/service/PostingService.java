package zw.co.paymentengine.payment_engine.transaction.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import zw.co.paymentengine.payment_engine.account.entity.Account;
import zw.co.paymentengine.payment_engine.account.enums.AccountStatus;
import zw.co.paymentengine.payment_engine.account.repository.AccountRepository;
import zw.co.paymentengine.payment_engine.ledger.entity.LedgerEntry;
import zw.co.paymentengine.payment_engine.ledger.enums.EntryType;
import zw.co.paymentengine.payment_engine.ledger.repository.LedgerEntryRepository;
import zw.co.paymentengine.payment_engine.transaction.dto.PostingInstruction;
import zw.co.paymentengine.payment_engine.transaction.entity.Transaction;
import zw.co.paymentengine.payment_engine.transaction.enums.TransactionType;
import zw.co.paymentengine.payment_engine.transaction.repository.TransactionRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class PostingService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final LedgerEntryRepository ledgerEntryRepository;



//============================================
// main method (post)
//============================================
@Transactional
public Transaction post(
        TransactionType type,
        BigDecimal amount,
        List<PostingInstruction> instructions
) {
    if (type == null || amount == null
            || amount.compareTo(BigDecimal.ZERO) <= 0) {
        throw new IllegalArgumentException("Invalid transaction details");
    }

    amount = amount.setScale(2, RoundingMode.UNNECESSARY);

    validateInstructions(instructions);

    Map<UUID, Account> accounts = lockAccounts(instructions);

    validateAccounts(accounts, "USD");

    Transaction transaction = createTransaction(type, amount);

    applyInstructions(transaction, instructions, accounts);

    throw new UnsupportedOperationException("Not implemented yet");
}

// =================================================
//    helper functions
// =================================================

//validate instructions
    private void validateInstructions(
            List<PostingInstruction> instructions
    ) {
        if (instructions == null || instructions.isEmpty()) {
            throw new IllegalArgumentException("Instructions are required");
        }

        BigDecimal totalDebits = BigDecimal.ZERO;
        BigDecimal totalCredits = BigDecimal.ZERO;

        for (PostingInstruction instruction : instructions) {

            if (instruction == null
                    || instruction.accountId() == null
                    || instruction.entryType() == null
                    || instruction.amount() == null) {
                throw new IllegalArgumentException("Invalid instruction");
            }

            BigDecimal amount = instruction.amount();

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Amount must be positive");
            }

            amount = amount.setScale(2, RoundingMode.UNNECESSARY);

            if (instruction.entryType() == EntryType.DEBIT) {
                totalDebits = totalDebits.add(amount);
            } else {
                totalCredits = totalCredits.add(amount);
            }
        }

        if (totalDebits.compareTo(totalCredits) != 0) {
            throw new IllegalArgumentException("Unbalanced transaction");
        }
    }
//lock account
    private Map<UUID, Account> lockAccounts(
            List<PostingInstruction> instructions
    ) {
        List<UUID> accountIds = instructions.stream()
                .map(PostingInstruction::accountId)
                .distinct()
                .sorted()
                .toList();

        Map<UUID, Account> accounts = new HashMap<>();

        for (UUID accountId : accountIds) {
            Account account = accountRepository
                    .findByIdForUpdate(accountId)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Account not found"));

            accounts.put(accountId, account);
        }

        return accounts;
    }

    // validate accounts
    private void validateAccounts(
            Map<UUID, Account> accounts,
            String currency
    ) {
        for (Account account : accounts.values()) {

            if (account.getStatus() != AccountStatus.ACTIVE) {
                throw new IllegalStateException(
                        "Account is not active"
                );
            }

            if (!currency.equals(account.getCurrency())) {
                throw new IllegalArgumentException(
                        "Account currency mismatch"
                );
            }
        }
    }
// create a transaction
    private Transaction createTransaction(
            TransactionType type,
            BigDecimal amount
    ) {
        String reference = "TXN-" + UUID.randomUUID();

        Transaction transaction = new Transaction(
                reference,
                type,
                amount
        );

        return transactionRepository.save(transaction);
    }
// apply the instructions
    private void applyInstructions(
            Transaction transaction,
            List<PostingInstruction> instructions,
            Map<UUID, Account> accounts
    ) {
        for (PostingInstruction instruction : instructions) {

            Account account = accounts.get(instruction.accountId());

            BigDecimal amount = instruction.amount()
                    .setScale(2, RoundingMode.UNNECESSARY);

            if (instruction.entryType() == EntryType.DEBIT) {
                account.debit(amount);
            } else {
                account.credit(amount);
            }

            LedgerEntry entry = new LedgerEntry(
                    account,
                    transaction,
                    instruction.entryType(),
                    amount
            );

            ledgerEntryRepository.save(entry);
        }
    }

}
