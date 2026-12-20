package ru.asu.delivery.dto;
import java.time.Instant;public record DeliveryEvent(Long deliveryId,String eventType,String status,String message,Instant occurredAt,String requestId){}
