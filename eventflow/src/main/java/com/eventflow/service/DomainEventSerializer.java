package com.eventflow.service;

import com.eventflow.event.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public class DomainEventSerializer {
    private final ObjectMapper mapper;
    public DomainEventSerializer(ObjectMapper mapper) { this.mapper = mapper; }

    public String serialize(DomainEvent event) {
        try { return mapper.writeValueAsString(event); }
        catch (Exception e) { throw new IllegalStateException("Could not serialize event", e); }
    }

    public DomainEvent deserialize(String type, String data) {
        try {
            return switch (type) {
                case "OrderCreatedEvent" -> mapper.readValue(data, OrderCreatedEvent.class);
                case "PaymentCompletedEvent" -> mapper.readValue(data, PaymentCompletedEvent.class);
                case "OrderShippedEvent" -> mapper.readValue(data, OrderShippedEvent.class);
                case "OrderCancelledEvent" -> mapper.readValue(data, OrderCancelledEvent.class);
                default -> throw new IllegalArgumentException("Unknown event type: " + type);
            };
        } catch (Exception e) {
            if (e instanceof IllegalArgumentException iae) throw iae;
            throw new IllegalStateException("Could not deserialize event " + type, e);
        }
    }
}
