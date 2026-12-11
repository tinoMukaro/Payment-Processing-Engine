package zw.co.paymentengine.payment_engine.account.service;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import zw.co.paymentengine.payment_engine.account.entity.Account;
import zw.co.paymentengine.payment_engine.account.enums.AccountType;
import zw.co.paymentengine.payment_engine.account.enums.OwnershipType;
import zw.co.paymentengine.payment_engine.account.repository.AccountRepository;

@Service
@RequiredArgsConstructor
public class AccountService {
    final AccountRepository accountRepository;

    public Account createUserAccount(String ownerReference){
        if(ownerReference == null || ownerReference.isBlank()){
            throw new IllegalArgumentException("Invalid owner reference");
        }
        long number = accountRepository.getNextAccountNumber();
        String accountNumber = String.format("ACC%08d", number);

        Account account = new Account(
                accountNumber,
                ownerReference,
                OwnershipType.USER,
                AccountType.LIABILITY
        );
                return accountRepository.save(account);
    }

}
