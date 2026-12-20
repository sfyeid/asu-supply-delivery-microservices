package ru.asu.supplier.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="supplier_products")
public class SupplierProduct {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @Column(nullable=false) private String supplierName;
  @Column(nullable=false) private String productName;
  @Column(nullable=false, precision=14, scale=2) private BigDecimal price;
  @Column(nullable=false) private Integer availableQuantity;
  protected SupplierProduct() {}
  public SupplierProduct(String supplierName,String productName,BigDecimal price,Integer quantity){this.supplierName=supplierName;this.productName=productName;this.price=price;this.availableQuantity=quantity;}
  public Long getId(){return id;} public String getSupplierName(){return supplierName;} public String getProductName(){return productName;}
  public BigDecimal getPrice(){return price;} public Integer getAvailableQuantity(){return availableQuantity;}
  public boolean isAvailable(int quantity){return quantity>0 && availableQuantity>=quantity;}
}
