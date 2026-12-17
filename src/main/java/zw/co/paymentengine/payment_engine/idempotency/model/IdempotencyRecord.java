package zw.co.paymentengine.payment_engine.idempotency.model;


import java.util.UUID;

public record IdempotencyRecord(
        String requestHash,
        UUID transactionId
) {}

