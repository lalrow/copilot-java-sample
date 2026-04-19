package com.example.ordermgmt.payment;

import com.example.ordermgmt.common.exception.InvalidRequestException;
import com.example.ordermgmt.order.OrderDTO;
import com.example.ordermgmt.order.OrderService;
import com.example.ordermgmt.order.OrderStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@Transactional
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentGateway paymentGateway;
    private final OrderService orderService;
    private final AuditService auditService;

    public PaymentService(PaymentGateway paymentGateway,
                          OrderService orderService,
                          AuditService auditService) {
        this.paymentGateway = paymentGateway;
        this.orderService = orderService;
        this.auditService = auditService;
    }

    public PaymentResponse process(PaymentRequest request) {
        Objects.requireNonNull(request, "request must not be null");
        log.info("Processing payment for orderId={} amount={} {}",
                request.orderId(), request.amount(), request.currency());

        OrderDTO order = orderService.getOrder(request.orderId());
        if (order.status() != OrderStatus.PENDING) {
            throw new InvalidRequestException(
                    "Cannot process payment for order in status: " + order.status());
        }
        if (order.totalAmount().compareTo(request.amount()) != 0) {
            throw new InvalidRequestException(
                    "Payment amount does not match order total");
        }

        PaymentResult result = paymentGateway.charge(request);
        auditService.logPayment(request.orderId(), result.transactionId(), result.status());
        log.info("Payment processed: orderId={} transactionId={} status={}",
                request.orderId(), result.transactionId(), result.status());

        return new PaymentResponse(
                result.transactionId(),
                request.orderId(),
                result.amount(),
                result.currency(),
                result.status(),
                result.processedAt()
        );
    }
}
