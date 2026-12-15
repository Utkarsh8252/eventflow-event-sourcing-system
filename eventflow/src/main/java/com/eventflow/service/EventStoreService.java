package com.eventflow.service;

import com.eventflow.entity.EventStoreEntry;
import com.eventflow.event.DomainEvent;
import com.eventflow.repository.EventStoreRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
public class EventStoreService {
    private final EventStoreRepository repository;
    private final DomainEventSerializer serializer;
    public EventStoreService(EventStoreRepository repository, DomainEventSerializer serializer) {
        this.repository = repository; this.serializer = serializer;
    }

    public void append(DomainEvent event) {
        if (repository.existsByEventId(event.eventId())) return;
        repository.save(new EventStoreEntry(event.eventId(), event.orderId(), "Order",
                event.getClass().getSimpleName(), 1, event.version(),
                serializer.serialize(event), event.occurredAt()));
    }

    public List<DomainEvent> load(UUID orderId) {
        return repository.findByAggregateIdOrderByAggregateVersionAsc(orderId).stream()
                .map(row -> serializer.deserialize(row.getEventType(), row.getEventData()))
                .toList();
    }

    public List<EventStoreEntry> loadEntries(UUID orderId) {
        return repository.findByAggregateIdOrderByAggregateVersionAsc(orderId);
    }
}
