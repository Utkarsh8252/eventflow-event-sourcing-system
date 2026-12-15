package com.eventflow.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentCompletedEvent(UUID eventId, UUID orderId, String transactionId,
        BigDecimal amount, Instant occurredAt, long version) implements DomainEvent { }
