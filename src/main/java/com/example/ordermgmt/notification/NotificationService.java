package com.example.ordermgmt.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    @Async
    public void sendOrderCreatedNotification(String customerEmail, Long orderId) {
        Objects.requireNonNull(customerEmail, "customerEmail must not be null");
        Objects.requireNonNull(orderId, "orderId must not be null");
        log.info("Sending order-created notification: email={} orderId={}", customerEmail, orderId);
        // TODO: integrate with email / message-bus provider
    }

    @Async
    public void sendPaymentConfirmation(String customerEmail, String transactionId) {
        Objects.requireNonNull(customerEmail, "customerEmail must not be null");
        Objects.requireNonNull(transactionId, "transactionId must not be null");
        log.info("Sending payment confirmation: email={} transactionId={}", customerEmail, transactionId);
    }
}
