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
public class TransferService {

    private final AccountRepository accountRepository;
    private final PostingService postingService;

    public Transaction transfer(
            UUID senderId,
            UUID receiverId,
            BigDecimal amount
    ) {
        if (senderId == null || receiverId == null) {
            throw new IllegalArgumentException("Accounts are required");
        }

        if (senderId.equals(receiverId)) {
            throw new IllegalArgumentException("Cannot transfer to yourself");
        }

        validateWallet(senderId);
        validateWallet(receiverId);

        List<PostingInstruction> instructions = List.of(
                new PostingInstruction(senderId, EntryType.DEBIT, amount),
                new PostingInstruction(receiverId, EntryType.CREDIT, amount)
        );

        return postingService.post(
                TransactionType.TRANSFER,
                amount,
                instructions
        );
    }
//helper function to validate account id
    private void validateWallet(UUID accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Account not found"));

        if (account.getOwnershipType() != OwnershipType.USER
                || account.getAccountType() != AccountType.LIABILITY) {
            throw new IllegalArgumentException("Invalid customer wallet");
        }
    }
}
