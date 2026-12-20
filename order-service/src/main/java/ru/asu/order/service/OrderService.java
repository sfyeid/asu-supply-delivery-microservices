package ru.asu.order.service;
import com.fasterxml.jackson.databind.ObjectMapper;import feign.FeignException;import org.apache.kafka.clients.producer.ProducerRecord;import org.apache.kafka.common.header.internals.RecordHeader;
import org.slf4j.*;import org.springframework.beans.factory.annotation.Value;import org.springframework.http.HttpStatus;import org.springframework.kafka.core.KafkaTemplate;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;import org.springframework.web.server.ResponseStatusException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;import io.github.resilience4j.retry.annotation.Retry;
import ru.asu.order.client.SupplierClient;import ru.asu.order.dto.*;import ru.asu.order.model.PurchaseOrder;import ru.asu.order.repo.OrderRepository;
import java.nio.charset.StandardCharsets;import java.math.BigDecimal;import java.util.UUID;
@Service public class OrderService {
 private static final Logger log=LoggerFactory.getLogger(OrderService.class);
 private final OrderRepository orders;private final SupplierClient suppliers;private final KafkaTemplate<String,String> kafka;private final ObjectMapper mapper;private final OrderEventFactory eventFactory=new OrderEventFactory();
 @Value("${app.kafka.order-created-topic:order-created}") private String topic;
 public OrderService(OrderRepository orders,SupplierClient suppliers,KafkaTemplate<String,String> kafka,ObjectMapper mapper){this.orders=orders;this.suppliers=suppliers;this.kafka=kafka;this.mapper=mapper;}
 @Transactional @Retry(name="supplierService") @CircuitBreaker(name="supplierService",fallbackMethod="supplierFallback")
 public PurchaseOrder create(CreateOrderRequest req,String requestId){
  SupplierAvailability product=suppliers.getProduct(req.supplierProductId());
  if(product==null||!product.available()||product.availableQuantity()<req.quantity())throw new ResponseStatusException(HttpStatus.CONFLICT,"Supplier has insufficient stock");
  BigDecimal total=product.price().multiply(BigDecimal.valueOf(req.quantity()));
  PurchaseOrder saved=orders.save(new PurchaseOrder(product.id(),req.customerName(),req.deliveryAddress(),req.quantity(),total));
  OrderCreatedEvent event=eventFactory.create(saved,product.productName(),requestId);
  try {String payload=mapper.writeValueAsString(event);ProducerRecord<String,String> record=new ProducerRecord<>(topic,String.valueOf(saved.getId()),payload);record.headers().add(new RecordHeader("X-Request-ID",requestId.getBytes(StandardCharsets.UTF_8)));kafka.send(record).whenComplete((result,error)->{if(error!=null)log.error("Failed to publish OrderCreated orderId={} requestId={}",saved.getId(),requestId,error);else log.info("Published OrderCreated orderId={} eventId={} requestId={}",saved.getId(),event.eventId(),requestId);});}
  catch(Exception e){log.error("Cannot serialize OrderCreated event orderId={}",saved.getId(),e);throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Event publication failed");}
  return saved;
 }
 public PurchaseOrder supplierFallback(CreateOrderRequest req,String requestId,Throwable ex){log.error("Supplier unavailable; requestId={}",requestId,ex);throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Supplier service temporarily unavailable");}
 public java.util.List<PurchaseOrder> findAll(){return orders.findAll();}
 public PurchaseOrder find(long id){return orders.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Order not found"));}
}
