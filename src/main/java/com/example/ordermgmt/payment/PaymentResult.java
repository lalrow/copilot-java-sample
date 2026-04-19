package com.example.ordermgmt.payment;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

public record PaymentResult(
        String transactionId,
        PaymentStatus status,
        BigDecimal amount,
        String currency,
        Instant processedAt
) {
    public PaymentResult {
        Objects.requireNonNull(transactionId, "transactionId must not be null");
        Objects.requireNonNull(status, "status must not be null");
        Objects.requireNonNull(amount, "amount must not be null");
        Objects.requireNonNull(currency, "currency must not be null");
        Objects.requireNonNull(processedAt, "processedAt must not be null");
    }
}
