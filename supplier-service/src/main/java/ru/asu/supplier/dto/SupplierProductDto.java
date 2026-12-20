package ru.asu.supplier.dto;
import java.math.BigDecimal;
public record SupplierProductDto(Long id,String supplierName,String productName,BigDecimal price,Integer availableQuantity,boolean available) {}
