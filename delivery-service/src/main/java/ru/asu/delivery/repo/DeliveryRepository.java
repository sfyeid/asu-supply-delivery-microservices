package ru.asu.delivery.repo;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;import reactor.core.publisher.Mono;import ru.asu.delivery.model.Delivery;
public interface DeliveryRepository extends ReactiveCrudRepository<Delivery,Long>{Mono<Delivery> findByOrderId(Long orderId);Mono<Delivery> findByEventId(String eventId);}
