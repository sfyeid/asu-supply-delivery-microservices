package ru.asu.order.service;
import ru.asu.order.dto.OrderCreatedEvent;import ru.asu.order.model.PurchaseOrder;import java.util.UUID;import java.time.Instant;
public class OrderEventFactory {public OrderCreatedEvent create(PurchaseOrder o,String productName,String requestId){return new OrderCreatedEvent(UUID.randomUUID().toString(),o.getId(),o.getCustomerName(),productName,o.getDeliveryAddress(),o.getTotalPrice(),Instant.now(),requestId);}}
