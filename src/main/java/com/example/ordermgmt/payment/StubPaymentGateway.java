package com.example.ordermgmt.payment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
class StubPaymentGateway implements PaymentGateway {

    private static final Logger log = LoggerFactory.getLogger(StubPaymentGateway.class);

    @Override
    public PaymentResult charge(PaymentRequest request) {
        log.info("Stub gateway charging: orderId={} amount={} {}",
                request.orderId(), request.amount(), request.currency());
        return new PaymentResult(
                UUID.randomUUID().toString(),
                PaymentStatus.CAPTURED,
                request.amount(),
                request.currency(),
                Instant.now()
        );
    }

    @Override
    public PaymentResult refund(String transactionId) {
        log.info("Stub gateway refunding: transactionId={}", transactionId);
        return new PaymentResult(
                transactionId,
                PaymentStatus.REFUNDED,
                java.math.BigDecimal.ZERO,
                "USD",
                Instant.now()
        );
    }
}
