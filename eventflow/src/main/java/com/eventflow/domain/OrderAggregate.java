package com.eventflow.domain;

import com.eventflow.event.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * In-memory domain state rebuilt exclusively by applying immutable events.
 * Commands are validated here; events describe facts that have happened.
 */
public class OrderAggregate {
    private UUID id;
    private String customerId;
    private String productName;
    private int quantity;
    private BigDecimal totalAmount;
    private OrderStatus status;
    private long version;
    private String transactionId;
    private String trackingNumber;
    private String cancellationReason;

    public static OrderAggregate rehydrate(List<DomainEvent> history) {
        OrderAggregate aggregate = new OrderAggregate();
        history.forEach(aggregate::apply);
        return aggregate;
    }

    public void apply(DomainEvent event) {
        if (event.version() != version + 1) {
            throw new IllegalStateException("Expected event version " + (version + 1)
                    + " but received " + event.version());
        }
        if (event instanceof OrderCreatedEvent e) {
            if (id != null) throw new IllegalStateException("Order already exists");
            id = e.orderId();
            customerId = e.customerId();
            productName = e.productName();
            quantity = e.quantity();
            totalAmount = e.totalAmount();
            status = OrderStatus.CREATED;
        } else if (event instanceof PaymentCompletedEvent e) {
            requireStatus(OrderStatus.CREATED, "Payment can only be completed for a newly created order");
            if (e.amount().compareTo(totalAmount) != 0) {
                throw new IllegalStateException("Payment amount must equal order total");
            }
            transactionId = e.transactionId();
            status = OrderStatus.PAID;
        } else if (event instanceof OrderShippedEvent e) {
            requireStatus(OrderStatus.PAID, "Only paid orders can be shipped");
            trackingNumber = e.trackingNumber();
            status = OrderStatus.SHIPPED;
        } else if (event instanceof OrderCancelledEvent e) {
            if (status == null || status == OrderStatus.SHIPPED || status == OrderStatus.CANCELLED) {
                throw new IllegalStateException("This order cannot be cancelled");
            }
            cancellationReason = e.reason();
            status = OrderStatus.CANCELLED;
        } else {
            throw new IllegalArgumentException("Unsupported event: " + event.getClass().getSimpleName());
        }
        version = event.version();
    }

    private void requireStatus(OrderStatus expected, String message) {
        if (status != expected) throw new IllegalStateException(message + ". Current status: " + status);
    }

    public UUID getId() { return id; }
    public String getCustomerId() { return customerId; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public OrderStatus getStatus() { return status; }
    public long getVersion() { return version; }
    public String getTransactionId() { return transactionId; }
    public String getTrackingNumber() { return trackingNumber; }
    public String getCancellationReason() { return cancellationReason; }
}
