package ru.asu.delivery.client;

import java.time.Duration;
import java.util.concurrent.TimeoutException;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;

import reactor.core.publisher.Mono;
import ru.asu.delivery.dto.OrderDetails;

@Component
public class OrderQueryClient {

    private final WebClient.Builder webClientBuilder;

    public OrderQueryClient(@Qualifier("loadBalancedWebClientBuilder") WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }

    public Mono<OrderDetails> getOrder(long orderId, String requestId) {
        return webClientBuilder.build()
                .get()
                .uri("http://order-service/api/orders/{id}", orderId)
                .header("X-Request-ID", requestId)
                .retrieve()
                .bodyToMono(OrderDetails.class)
                .timeout(Duration.ofSeconds(3))
                .onErrorMap(TimeoutException.class, ex -> new ResponseStatusException(
                        HttpStatus.GATEWAY_TIMEOUT,
                        "Order Service did not respond within 3 seconds",
                        ex));
    }
}
