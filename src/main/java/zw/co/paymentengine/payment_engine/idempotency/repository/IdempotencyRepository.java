package zw.co.paymentengine.payment_engine.idempotency.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import zw.co.paymentengine.payment_engine.idempotency.model.IdempotencyRecord;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class IdempotencyRepository {

    private final JdbcTemplate jdbcTemplate;

    public boolean reserve(
            String clientScope,
            String key,
            String requestHash
    ) {
        int rows = jdbcTemplate.update("""
                INSERT INTO idempotency_records (
                    client_scope,
                    idempotency_key,
                    request_hash
                )
                VALUES (?, ?, ?)
                ON CONFLICT (client_scope, idempotency_key)
                DO NOTHING
                """, clientScope, key, requestHash);

        return rows == 1;
    }

    public Optional<IdempotencyRecord> find(
            String clientScope,
            String key
    ) {
        return jdbcTemplate.query("""
            SELECT request_hash, transaction_id
            FROM idempotency_records
            WHERE client_scope = ?
            AND idempotency_key = ?
            """,
                (rs, rowNum) -> new IdempotencyRecord(
                        rs.getString("request_hash"),
                        rs.getObject("transaction_id", UUID.class)
                ),
                clientScope, key
        ).stream().findFirst();
    }

    public void complete(
            String clientScope,
            String key,
            UUID transactionId
    ) {
        int rows = jdbcTemplate.update("""
            UPDATE idempotency_records
            SET transaction_id = ?
            WHERE client_scope = ?
            AND idempotency_key = ?
            AND transaction_id IS NULL
            """, transactionId, clientScope, key);

        if (rows != 1) {
            throw new IllegalStateException(
                    "Failed to complete reservation"
            );
        }
    }
}