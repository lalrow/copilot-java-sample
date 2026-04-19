package com.example.ordermgmt.payment;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(
        String transactionId,
        Long orderId,
        BigDecimal amount,
        String currency,
        PaymentStatus status,
        Instant processedAt
) {}
