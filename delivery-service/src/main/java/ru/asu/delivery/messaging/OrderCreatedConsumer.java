package ru.asu.delivery.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.asu.delivery.dto.OrderCreatedEvent;
import ru.asu.delivery.service.DeliveryService;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

@Component
public class OrderCreatedConsumer {
    private static final Logger log = LoggerFactory.getLogger(OrderCreatedConsumer.class);
    private final ObjectMapper mapper;
    private final DeliveryService service;

    public OrderCreatedConsumer(ObjectMapper mapper, DeliveryService service) {
        this.mapper = mapper;
        this.service = service;
    }

    @KafkaListener(topics = "order-created", groupId = "delivery-service")
    public void consume(ConsumerRecord<String, String> record) {
        String requestId = "none";
        Header header = record.headers().lastHeader("X-Request-ID");
        if (header != null) requestId = new String(header.value(), StandardCharsets.UTF_8);
        final String correlationId = requestId;

        final OrderCreatedEvent event;
        try {
            event = mapper.readValue(record.value(), OrderCreatedEvent.class);
        } catch (Exception ex) {
            log.error("Cannot deserialize OrderCreated requestId={}", correlationId, ex);
            throw new IllegalArgumentException("Invalid OrderCreated event", ex);
        }

        log.info("[KAFKA] received topic={} key={} requestId={}", record.topic(), record.key(), correlationId);
        try {
            // This listener runs on a dedicated Kafka consumer thread, not a Reactor HTTP/event-loop thread.
            // Wait for the R2DBC write so Kafka acknowledges only after the idempotent persistence has completed.
            var persisted = service.createFromEvent(event).block(Duration.ofSeconds(10));
            if (persisted == null) throw new IllegalStateException("OrderCreated produced no delivery");
            log.info("[KAFKA] delivery persisted id={} orderId={} requestId={}",
                    persisted.getId(), persisted.getOrderId(), correlationId);
        } catch (Exception ex) {
            log.error("OrderCreated processing failed; Kafka listener will report the failure requestId={}", correlationId, ex);
            throw new IllegalStateException("Could not persist delivery for order " + event.orderId(), ex);
        }
    }
}
