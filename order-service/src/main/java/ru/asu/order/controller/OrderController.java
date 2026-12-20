package ru.asu.order.controller;
import jakarta.validation.Valid;import org.slf4j.MDC;import org.springframework.http.HttpStatus;import org.springframework.web.bind.annotation.*;import ru.asu.order.dto.CreateOrderRequest;import ru.asu.order.model.PurchaseOrder;import ru.asu.order.service.OrderService;import java.util.List;import java.util.UUID;
@RestController @RequestMapping("/api/orders")
public class OrderController {private final OrderService service;public OrderController(OrderService service){this.service=service;}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public PurchaseOrder create(@Valid @RequestBody CreateOrderRequest req,@RequestHeader(value="X-Request-ID",required=false) String requestId){return service.create(req,requestId==null?UUID.randomUUID().toString():requestId);}
 @GetMapping public List<PurchaseOrder> all(){return service.findAll();}@GetMapping("/{id}") public PurchaseOrder one(@PathVariable long id){return service.find(id);}
}
