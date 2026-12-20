package ru.asu.delivery;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import ru.asu.delivery.dto.OrderCreatedEvent;
import ru.asu.delivery.model.Delivery;
import ru.asu.delivery.repo.DeliveryRepository;
import ru.asu.delivery.service.DeliveryEventBus;
import ru.asu.delivery.service.DeliveryService;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeliveryIdempotencyTest {
    @Mock DeliveryRepository repository;
    @Mock DeliveryEventBus eventBus;

    @Test
    void duplicateEventIdReturnsExistingDeliveryWithoutSavingOrReemitting() {
        Instant now = Instant.now();
        OrderCreatedEvent event = new OrderCreatedEvent(
                "evt-1001", 1001L, "Иван Петров", "Кофемашина",
                "Москва, ул. Тверская, 10", new BigDecimal("18990.00"), now, "trace-1001");
        Delivery existing = new Delivery(7L, 1001L, "evt-1001", "Иван Петров", "Кофемашина",
                "Москва, ул. Тверская, 10", new BigDecimal("18990.00"), "CREATED", now, now);
        when(repository.findByEventId("evt-1001")).thenReturn(Mono.just(existing));

        DeliveryService service = new DeliveryService(repository, eventBus);

        StepVerifier.create(service.createFromEvent(event))
                .expectNext(existing)
                .verifyComplete();

        verify(repository, never()).save(any(Delivery.class));
        verify(repository, never()).findByOrderId(anyLong());
        verifyNoInteractions(eventBus);
    }

    @Test
    void duplicateOrderIdWithDifferentEventIdDoesNotCreateSecondDelivery() {
        Instant now = Instant.now();
        OrderCreatedEvent replay = new OrderCreatedEvent(
                "evt-replayed", 1001L, "Иван Петров", "Кофемашина",
                "Москва, ул. Тверская, 10", new BigDecimal("18990.00"), now, "trace-1001");
        Delivery existing = new Delivery(7L, 1001L, "evt-original", "Иван Петров", "Кофемашина",
                "Москва, ул. Тверская, 10", new BigDecimal("18990.00"), "CREATED", now, now);
        when(repository.findByEventId("evt-replayed")).thenReturn(Mono.empty());
        when(repository.findByOrderId(1001L)).thenReturn(Mono.just(existing));

        DeliveryService service = new DeliveryService(repository, eventBus);

        StepVerifier.create(service.createFromEvent(replay))
                .expectNext(existing)
                .verifyComplete();

        verify(repository, never()).save(any(Delivery.class));
        verifyNoInteractions(eventBus);
    }
}
