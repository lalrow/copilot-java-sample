package com.example.ordermgmt.order;

import java.util.Objects;

final class OrderMapper {

    private OrderMapper() {
        // utility class
    }

    static OrderDTO toDTO(Order order) {
        Objects.requireNonNull(order, "order must not be null");
        return new OrderDTO(
                order.getId(),
                order.getCustomerId(),
                order.getStatus(),
                order.getItems().stream()
                        .map(OrderMapper::toItemDTO)
                        .toList(),
                order.getTotalAmount(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }

    static OrderItemDTO toItemDTO(OrderItem item) {
        return new OrderItemDTO(
                item.getSku(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.lineTotal()
        );
    }
}
