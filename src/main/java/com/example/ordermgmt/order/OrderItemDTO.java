package com.example.ordermgmt.order;

import java.math.BigDecimal;

public record OrderItemDTO(
        String sku,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {}
