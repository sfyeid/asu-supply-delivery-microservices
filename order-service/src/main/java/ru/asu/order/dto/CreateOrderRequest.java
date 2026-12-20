package ru.asu.order.dto;
import jakarta.validation.constraints.*;
public record CreateOrderRequest(@NotNull @Positive Long supplierProductId,@NotNull @Positive Integer quantity,@NotBlank String customerName,@NotBlank String deliveryAddress){}
