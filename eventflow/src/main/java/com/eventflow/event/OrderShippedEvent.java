package com.eventflow.event;

import java.time.Instant;
import java.util.UUID;

public record OrderShippedEvent(UUID eventId, UUID orderId, String trackingNumber,
        Instant occurredAt, long version) implements DomainEvent { }
