package com.example.ordermgmt.payment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditService.class);

    public void logPayment(Long orderId, String transactionId, PaymentStatus status) {
        Objects.requireNonNull(orderId, "orderId must not be null");
        Objects.requireNonNull(transactionId, "transactionId must not be null");
        Objects.requireNonNull(status, "status must not be null");
        log.info("AUDIT payment: orderId={} transactionId={} status={}",
                orderId, transactionId, status);
    }
}
