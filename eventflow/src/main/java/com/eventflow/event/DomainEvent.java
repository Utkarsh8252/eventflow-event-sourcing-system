package com.eventflow.event;

import java.time.Instant;
import java.util.UUID;

public interface DomainEvent {
    UUID eventId();
    UUID orderId();
    Instant occurredAt();
    long version();
}
