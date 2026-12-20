package ru.asu.delivery.dto;
import java.math.BigDecimal;import java.time.Instant;
public record OrderCreatedEvent(String eventId,Long orderId,String customerName,String productName,String deliveryAddress,BigDecimal totalPrice,Instant createdAt,String requestId){}
