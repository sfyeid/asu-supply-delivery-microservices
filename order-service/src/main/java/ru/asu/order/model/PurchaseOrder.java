package ru.asu.order.model;
import jakarta.persistence.*;import java.math.BigDecimal;import java.time.Instant;
@Entity @Table(name="purchase_orders")
public class PurchaseOrder {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private Long supplierProductId; private String customerName; private String deliveryAddress; private Integer quantity;
 @Column(precision=14,scale=2) private BigDecimal totalPrice; private String status; private Instant createdAt;
 protected PurchaseOrder(){}
 public PurchaseOrder(Long productId,String customer,String address,Integer quantity,BigDecimal total){this.supplierProductId=productId;this.customerName=customer;this.deliveryAddress=address;this.quantity=quantity;this.totalPrice=total;this.status="CREATED";this.createdAt=Instant.now();}
 public Long getId(){return id;}public Long getSupplierProductId(){return supplierProductId;}public String getCustomerName(){return customerName;}public String getDeliveryAddress(){return deliveryAddress;}public Integer getQuantity(){return quantity;}public BigDecimal getTotalPrice(){return totalPrice;}public String getStatus(){return status;}public Instant getCreatedAt(){return createdAt;}
}
