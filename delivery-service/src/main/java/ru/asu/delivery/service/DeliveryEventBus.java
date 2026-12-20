package ru.asu.delivery.service;
import org.springframework.stereotype.Component;import reactor.core.publisher.Flux;import reactor.core.publisher.Sinks;import java.util.concurrent.ConcurrentHashMap;import ru.asu.delivery.dto.DeliveryEvent;
@Component public class DeliveryEventBus {
 private final ConcurrentHashMap<Long,Sinks.Many<DeliveryEvent>> sinks=new ConcurrentHashMap<>();
 public void publish(DeliveryEvent event){sinks.computeIfAbsent(event.deliveryId(),id->Sinks.many().multicast().onBackpressureBuffer()).tryEmitNext(event);}
 public Flux<DeliveryEvent> stream(Long id){return sinks.computeIfAbsent(id,key->Sinks.many().multicast().onBackpressureBuffer()).asFlux();}
}
