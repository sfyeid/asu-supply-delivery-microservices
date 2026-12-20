package ru.asu.order.client;
import org.springframework.cloud.openfeign.FeignClient;import org.springframework.web.bind.annotation.GetMapping;import org.springframework.web.bind.annotation.PathVariable;import ru.asu.order.dto.SupplierAvailability;
@FeignClient(name="supplier-service",path="/internal/suppliers")
public interface SupplierClient {@GetMapping("/products/{id}") SupplierAvailability getProduct(@PathVariable("id") Long id);}
