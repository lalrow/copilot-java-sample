package com.example.ordermgmt.product;

import java.math.BigDecimal;

public record ProductDTO(
        Long id,
        String sku,
        String name,
        BigDecimal unitPrice,
        int stockQuantity
) {}
