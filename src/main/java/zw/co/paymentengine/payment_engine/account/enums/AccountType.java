package zw.co.paymentengine.payment_engine.account.enums;

public enum AccountType {

    ASSET(true),
    LIABILITY(false),
    REVENUE(false),
    EXPENSE(true),
    EQUITY(false);

    private final boolean debitNormal;

    AccountType(boolean debitNormal) {
        this.debitNormal = debitNormal;
    }

    public boolean isDebitNormal() {
        return debitNormal;
    }
}
