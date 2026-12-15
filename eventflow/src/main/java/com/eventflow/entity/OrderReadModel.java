package com.eventflow.entity;

import com.eventflow.domain.OrderAggregate;
import com.eventflow.domain.OrderStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="order_read_model")
public class OrderReadModel {
    @Id @Column(name="order_id") private UUID orderId;
    @Column(name="customer_id", nullable=false) private String customerId;
    @Column(name="product_name", nullable=false) private String productName;
    @Column(nullable=false) private Integer quantity;
    @Column(name="total_amount", nullable=false) private BigDecimal totalAmount;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private OrderStatus status;
    @Column(nullable=false) private Long version;
    @Column(name="created_at", nullable=false) private Instant createdAt;
    @Column(name="updated_at", nullable=false) private Instant updatedAt;

    protected OrderReadModel() { }
    public static OrderReadModel from(OrderAggregate a, Instant now) {
        OrderReadModel m = new OrderReadModel();
        m.orderId=a.getId(); m.customerId=a.getCustomerId(); m.productName=a.getProductName();
        m.quantity=a.getQuantity(); m.totalAmount=a.getTotalAmount(); m.status=a.getStatus();
        m.version=a.getVersion(); m.createdAt=now; m.updatedAt=now;
        return m;
    }
    public void updateFrom(OrderAggregate a, Instant now) {
        customerId=a.getCustomerId(); productName=a.getProductName(); quantity=a.getQuantity();
        totalAmount=a.getTotalAmount(); status=a.getStatus(); version=a.getVersion(); updatedAt=now;
    }
    public UUID getOrderId(){return orderId;}
    public String getCustomerId(){return customerId;}
    public String getProductName(){return productName;}
    public Integer getQuantity(){return quantity;}
    public BigDecimal getTotalAmount(){return totalAmount;}
    public OrderStatus getStatus(){return status;}
    public Long getVersion(){return version;}
    public Instant getCreatedAt(){return createdAt;}
    public Instant getUpdatedAt(){return updatedAt;}
}
