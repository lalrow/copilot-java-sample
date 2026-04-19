package com.example.ordermgmt.order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderDTO(
        Long id,
        Long customerId,
        OrderStatus status,
        List<OrderItemDTO> items,
        BigDecimal totalAmount,
        Instant createdAt,
        Instant updatedAt
) {}
