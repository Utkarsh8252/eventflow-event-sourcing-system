package com.eventflow.domain;

import com.eventflow.event.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class OrderAggregateTest {
    @Test
    void replaysEventsToRebuildShippedOrder() {
        UUID id = UUID.randomUUID();
        List<DomainEvent> events = List.of(
                new OrderCreatedEvent(UUID.randomUUID(), id, "CUS1", "Laptop", 1,
                        new BigDecimal("50000.00"), Instant.now(), 1),
                new PaymentCompletedEvent(UUID.randomUUID(), id, "TXN1",
                        new BigDecimal("50000.00"), Instant.now(), 2),
                new OrderShippedEvent(UUID.randomUUID(), id, "TRACK1", Instant.now(), 3)
        );
        OrderAggregate aggregate = OrderAggregate.rehydrate(events);
        assertEquals(OrderStatus.SHIPPED, aggregate.getStatus());
        assertEquals(3, aggregate.getVersion());
        assertEquals("TRACK1", aggregate.getTrackingNumber());
    }

    @Test
    void cannotShipBeforePayment() {
        UUID id = UUID.randomUUID();
        DomainEvent created = new OrderCreatedEvent(UUID.randomUUID(), id, "CUS1", "Laptop", 1,
                new BigDecimal("50000.00"), Instant.now(), 1);
        OrderAggregate aggregate = OrderAggregate.rehydrate(List.of(created));
        assertThrows(IllegalStateException.class, () -> aggregate.apply(
                new OrderShippedEvent(UUID.randomUUID(), id, "TRACK1", Instant.now(), 2)));
    }

    @Test
    void rejectsOutOfSequenceEventVersion() {
        UUID id = UUID.randomUUID();
        OrderAggregate aggregate = new OrderAggregate();
        assertThrows(IllegalStateException.class, () -> aggregate.apply(
                new OrderCreatedEvent(UUID.randomUUID(), id, "CUS1", "Laptop", 1,
                        new BigDecimal("100.00"), Instant.now(), 2)));
    }
}
