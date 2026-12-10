CREATE INDEX idx_ledger_account_created
ON ledger_entries(account_id, created_at DESC);

CREATE INDEX idx_ledger_transaction
ON ledger_entries(transaction_id);