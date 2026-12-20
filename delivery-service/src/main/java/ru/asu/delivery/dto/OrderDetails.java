package ru.asu.delivery.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderDetails(
        Long id,
        Long supplierProductId,
        String customerName,
        String deliveryAddress,
        Integer quantity,
        BigDecimal totalPrice,
        String status,
        Instant createdAt
) {
}
