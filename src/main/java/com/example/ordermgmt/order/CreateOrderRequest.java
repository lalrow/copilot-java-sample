package com.example.ordermgmt.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record CreateOrderRequest(
        @NotNull Long customerId,
        @NotEmpty @Valid List<LineItem> items
) {
    public record LineItem(
            @NotNull String sku,
            @Positive int quantity
    ) {}
}
