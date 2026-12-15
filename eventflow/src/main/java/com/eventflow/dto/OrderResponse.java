package com.eventflow.dto;

import com.eventflow.domain.OrderAggregate;
import com.eventflow.domain.OrderStatus;
import java.math.BigDecimal;
import java.util.UUID;

public record OrderResponse(UUID orderId, String customerId, String productName,
        int quantity, BigDecimal totalAmount, OrderStatus status, long version,
        String transactionId, String trackingNumber, String cancellationReason) {
    public static OrderResponse from(OrderAggregate a) {
        return new OrderResponse(a.getId(), a.getCustomerId(), a.getProductName(),
                a.getQuantity(), a.getTotalAmount(), a.getStatus(), a.getVersion(),
                a.getTransactionId(), a.getTrackingNumber(), a.getCancellationReason());
    }
}
