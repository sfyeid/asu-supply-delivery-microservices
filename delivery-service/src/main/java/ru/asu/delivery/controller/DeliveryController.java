package ru.asu.delivery.controller;

import java.util.UUID;

import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.asu.delivery.client.OrderQueryClient;
import ru.asu.delivery.dto.DeliveryEvent;
import ru.asu.delivery.dto.OrderDetails;
import ru.asu.delivery.dto.StatusUpdateRequest;
import ru.asu.delivery.model.Delivery;
import ru.asu.delivery.service.DeliveryService;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

    private final DeliveryService service;
    private final OrderQueryClient orderQueryClient;

    public DeliveryController(DeliveryService service, OrderQueryClient orderQueryClient) {
        this.service = service;
        this.orderQueryClient = orderQueryClient;
    }

    @GetMapping
    public Flux<Delivery> all() {
        return service.all();
    }

    @GetMapping("/{id}")
    public Mono<Delivery> one(@PathVariable long id) {
        return service.one(id);
    }

    @GetMapping("/{id}/order")
    public Mono<OrderDetails> order(
            @PathVariable long id,
            @RequestHeader(value = "X-Request-ID", required = false) String requestId) {
        String rid = requestId == null || requestId.isBlank()
                ? UUID.randomUUID().toString()
                : requestId;
        return service.one(id)
                .flatMap(delivery -> orderQueryClient.getOrder(delivery.getOrderId(), rid));
    }

    @PutMapping("/{id}/status")
    public Mono<Delivery> status(
            @PathVariable long id,
            @Valid @RequestBody StatusUpdateRequest req,
            @RequestHeader(value = "X-Request-ID", required = false) String requestId) {
        return service.updateStatus(id, req.status(), requestId == null ? UUID.randomUUID().toString() : requestId);
    }

    @GetMapping(value = "/{id}/events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<DeliveryEvent>> events(
            @PathVariable long id,
            @RequestHeader(value = "X-Request-ID", required = false) String requestId) {
        String rid = requestId == null ? UUID.randomUUID().toString() : requestId;
        return service.events(id, rid)
                .map(e -> ServerSentEvent.builder(e)
                        .event(e.eventType())
                        .id(e.deliveryId() + "-" + e.occurredAt().toEpochMilli())
                        .build());
    }
}
