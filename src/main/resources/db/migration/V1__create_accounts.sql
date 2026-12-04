
CREATE TABLE accounts(
id UUID PRIMARY KEY,
account_number VARCHAR(50) UNIQUE NOT NULL,
owner_reference VARCHAR(255),
ownership_type VARCHAR(20) NOT NULL CHECK(ownership_type IN ('SYSTEM', 'USER')),
account_type VARCHAR(20) NOT NULL CHECK(account_type IN ('ASSET', 'LIABILITY', 'REVENUE', 'EXPENSE', 'EQUITY')),
currency VARCHAR(3) NOT NULL DEFAULT('USD'),
balance NUMERIC(19,2) NOT NULL DEFAULT(0),
status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'  CHECK (status IN ('ACTIVE', 'SUSPENDED', 'CLOSED')) ,
created_at TIMESTAMPTZ NOT NULL,
updated_at TIMESTAMPTZ NOT NULL,

CONSTRAINT chk_account_owner CHECK (
    ownership_type <> 'USER'
    OR owner_reference IS NOT NULL
)

);