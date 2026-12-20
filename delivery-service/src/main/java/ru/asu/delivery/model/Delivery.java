package ru.asu.delivery.model;
import org.springframework.data.annotation.Id;import org.springframework.data.relational.core.mapping.Table;import java.math.BigDecimal;import java.time.Instant;
@Table("deliveries")
public class Delivery {
 @Id private Long id;private Long orderId;private String eventId;private String customerName;private String productName;private String address;private BigDecimal totalPrice;private String status;private Instant createdAt;private Instant updatedAt;
 public Delivery(){}
 public Delivery(Long id,Long orderId,String eventId,String customerName,String productName,String address,BigDecimal totalPrice,String status,Instant createdAt,Instant updatedAt){this.id=id;this.orderId=orderId;this.eventId=eventId;this.customerName=customerName;this.productName=productName;this.address=address;this.totalPrice=totalPrice;this.status=status;this.createdAt=createdAt;this.updatedAt=updatedAt;}
 public Long getId(){return id;}public Long getOrderId(){return orderId;}public String getEventId(){return eventId;}public String getCustomerName(){return customerName;}public String getProductName(){return productName;}public String getAddress(){return address;}public BigDecimal getTotalPrice(){return totalPrice;}public String getStatus(){return status;}public Instant getCreatedAt(){return createdAt;}public Instant getUpdatedAt(){return updatedAt;}
 public void setId(Long id){this.id=id;}public void setOrderId(Long v){orderId=v;}public void setEventId(String v){eventId=v;}public void setCustomerName(String v){customerName=v;}public void setProductName(String v){productName=v;}public void setAddress(String v){address=v;}public void setTotalPrice(BigDecimal v){totalPrice=v;}public void setStatus(String v){status=v;}public void setCreatedAt(Instant v){createdAt=v;}public void setUpdatedAt(Instant v){updatedAt=v;}
}
