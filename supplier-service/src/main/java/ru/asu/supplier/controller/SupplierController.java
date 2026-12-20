package ru.asu.supplier.controller;
import org.springframework.web.bind.annotation.*;
import ru.asu.supplier.dto.SupplierProductDto;
import ru.asu.supplier.service.SupplierProductService;
import java.util.List;import java.util.Map;
@RestController
public class SupplierController {
 private final SupplierProductService service;
 public SupplierController(SupplierProductService service){this.service=service;}
 @GetMapping("/api/suppliers/products") public List<SupplierProductDto> products(){return service.findAll();}
 @GetMapping("/api/suppliers/products/{id}") public SupplierProductDto product(@PathVariable long id){return service.findById(id);}
 @GetMapping("/internal/suppliers/products/{id}") public SupplierProductDto internalProduct(@PathVariable long id){return service.findById(id);}
 @GetMapping("/api/suppliers/instance") public Map<String,String> instance(){return Map.of("service","supplier-service","instanceId",System.getenv().getOrDefault("HOSTNAME","local"));}
}
