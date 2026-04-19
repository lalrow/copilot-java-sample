package com.example.ordermgmt.payment;

public interface PaymentGateway {

    PaymentResult charge(PaymentRequest request);

    PaymentResult refund(String transactionId);
}
