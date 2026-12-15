package com.eventflow.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderCreatedEvent(UUID eventId, UUID orderId, String customerId,
        String productName, int quantity, BigDecimal totalAmount,
        Instant occurredAt, long version) implements DomainEvent { }
