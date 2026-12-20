package ru.asu.order.dto;
import java.math.BigDecimal;
public record SupplierAvailability(Long id,String supplierName,String productName,BigDecimal price,Integer availableQuantity,boolean available){}
