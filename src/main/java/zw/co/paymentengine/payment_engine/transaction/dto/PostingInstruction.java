package zw.co.paymentengine.payment_engine.transaction.dto;

import zw.co.paymentengine.payment_engine.ledger.enums.EntryType;

import java.math.BigDecimal;
import java.util.UUID;

public record PostingInstruction(
        UUID accountId,
        EntryType entryType,
        BigDecimal amount
) {}
