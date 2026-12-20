package ru.asu.delivery.service;
import org.slf4j.Logger;import org.slf4j.LoggerFactory;import org.springframework.dao.DataIntegrityViolationException;import org.springframework.http.HttpStatus;import org.springframework.stereotype.Service;import org.springframework.web.server.ResponseStatusException;import reactor.core.publisher.Flux;import reactor.core.publisher.Mono;
import ru.asu.delivery.dto.*;import ru.asu.delivery.model.Delivery;import ru.asu.delivery.repo.DeliveryRepository;import java.time.Instant;
@Service public class DeliveryService {
 private static final Logger log=LoggerFactory.getLogger(DeliveryService.class);private final DeliveryRepository repo;private final DeliveryEventBus bus;
 public DeliveryService(DeliveryRepository repo,DeliveryEventBus bus){this.repo=repo;this.bus=bus;}
 public Flux<Delivery> all(){return repo.findAll().filter(d->d.getStatus()!=null).map(d->d);}
 public Mono<Delivery> one(long id){return repo.findById(id).switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND,"Delivery not found: "+id)));}
 public Mono<Delivery> createFromEvent(OrderCreatedEvent e){
  return repo.findByEventId(e.eventId())
      .map(existing -> new CreationResult(existing, false))
      .switchIfEmpty(Mono.defer(() -> repo.findByOrderId(e.orderId()).map(existing -> new CreationResult(existing, false))))
      .switchIfEmpty(Mono.defer(() -> {
        Instant now = Instant.now();
        Delivery delivery = new Delivery(null, e.orderId(), e.eventId(), e.customerName(),
            e.productName(), e.deliveryAddress(), e.totalPrice(), "CREATED", now, now);
        return repo.save(delivery).map(saved -> new CreationResult(saved, true));
      }))
      .onErrorResume(DataIntegrityViolationException.class, ex ->
          repo.findByOrderId(e.orderId()).map(existing -> new CreationResult(existing, false)))
      .doOnNext(result -> {
        Delivery delivery = result.delivery();
        if (result.created()) {
          bus.publish(new DeliveryEvent(delivery.getId(), "ORDER_CREATED", delivery.getStatus(),
              "Delivery created from OrderCreated", Instant.now(), e.requestId()));
        }
        log.info("[KAFKA] OrderCreated processed orderId={} deliveryId={} eventId={} duplicate={} requestId={}",
            e.orderId(), delivery.getId(), e.eventId(), !result.created(), e.requestId());
      })
      .map(CreationResult::delivery);
 }
 private record CreationResult(Delivery delivery, boolean created) {}
 public Mono<Delivery> updateStatus(long id,String status,String requestId){
  return one(id).flatMap(d->{String current=d.getStatus();if(!allowed(current,status))return Mono.error(new ResponseStatusException(HttpStatus.CONFLICT,"Invalid status transition: "+current+" -> "+status));d.setStatus(status);d.setUpdatedAt(Instant.now());return repo.save(d).doOnNext(saved->{bus.publish(new DeliveryEvent(saved.getId(),"STATUS_CHANGED",saved.getStatus(),"Status changed to "+status,Instant.now(),requestId));log.info("[SSE] deliveryId={} status={} requestId={}",id,status,requestId);});});
 }
 public boolean allowed(String from,String to){return ("CREATED".equals(from)&&("CONFIRMED".equals(to)||"CANCELLED".equals(to)))||("CONFIRMED".equals(from)&&("IN_TRANSIT".equals(to)||"CANCELLED".equals(to)))||("IN_TRANSIT".equals(from)&&"DELIVERED".equals(to));}
 public Flux<DeliveryEvent> events(long id,String requestId){return one(id).flatMapMany(d->{DeliveryEvent snapshot=new DeliveryEvent(id,"SNAPSHOT",d.getStatus(),"Current delivery state",Instant.now(),requestId);return Flux.concat(Mono.just(snapshot),bus.stream(id));});}
}
