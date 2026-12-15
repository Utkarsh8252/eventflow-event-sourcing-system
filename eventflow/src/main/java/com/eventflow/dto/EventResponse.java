package com.eventflow.dto;

import java.time.Instant;
import java.util.UUID;

public record EventResponse(UUID eventId, UUID aggregateId, String eventType,
        int eventSchemaVersion, long aggregateVersion, String eventData, Instant occurredAt) { }
