package com.eventflow.service;

import com.eventflow.domain.OrderAggregate;
import com.eventflow.dto.*;
import com.eventflow.entity.OrderReadModel;
import com.eventflow.entity.OrderSnapshot;
import com.eventflow.event.*;
import com.eventflow.repository.OrderReadModelRepository;
import com.eventflow.repository.OrderSnapshotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class OrderApplicationService {
    private final EventStoreService eventStore;
    private final OrderReadModelRepository readRepository;
    private final OrderSnapshotRepository snapshotRepository;

    public OrderApplicationService(EventStoreService eventStore,
            OrderReadModelRepository readRepository, OrderSnapshotRepository snapshotRepository) {
        this.eventStore=eventStore; this.readRepository=readRepository; this.snapshotRepository=snapshotRepository;
    }

    @Transactional
    public OrderResponse create(CreateOrderRequest request) {
        UUID id = UUID.randomUUID();
        DomainEvent event = new OrderCreatedEvent(UUID.randomUUID(), id, request.customerId(),
                request.productName(), request.quantity(), request.totalAmount(), Instant.now(), 1);
        OrderAggregate aggregate = new OrderAggregate();
        aggregate.apply(event);
        eventStore.append(event);
        readRepository.save(OrderReadModel.from(aggregate, Instant.now()));
        return OrderResponse.from(aggregate);
    }

    @Transactional
    public OrderResponse pay(UUID id, PaymentRequest request) {
        OrderAggregate aggregate = loadAggregate(id);
        DomainEvent event = new PaymentCompletedEvent(UUID.randomUUID(), id, request.transactionId(),
                request.amount(), Instant.now(), aggregate.getVersion()+1);
        return appendAndProject(aggregate, event);
    }

    @Transactional
    public OrderResponse ship(UUID id, ShipRequest request) {
        OrderAggregate aggregate = loadAggregate(id);
        DomainEvent event = new OrderShippedEvent(UUID.randomUUID(), id, request.trackingNumber(),
                Instant.now(), aggregate.getVersion()+1);
        return appendAndProject(aggregate, event);
    }

    @Transactional
    public OrderResponse cancel(UUID id, CancelRequest request) {
        OrderAggregate aggregate = loadAggregate(id);
        DomainEvent event = new OrderCancelledEvent(UUID.randomUUID(), id, request.reason(),
                Instant.now(), aggregate.getVersion()+1);
        return appendAndProject(aggregate, event);
    }

    private OrderResponse appendAndProject(OrderAggregate aggregate, DomainEvent event) {
        aggregate.apply(event); // Validate business rules before persisting the fact.
        eventStore.append(event);
        OrderReadModel model = readRepository.findById(aggregate.getId())
                .orElseThrow(() -> new IllegalStateException("Read model missing for " + aggregate.getId()));
        model.updateFrom(aggregate, Instant.now());
        readRepository.save(model);
        return OrderResponse.from(aggregate);
    }

    @Transactional(readOnly=true)
    public OrderResponse get(UUID id) { return OrderResponse.from(loadAggregate(id)); }

    @Transactional(readOnly=true)
    public List<EventResponse> history(UUID id) {
        return eventStore.loadEntries(id).stream()
                .map(e -> new EventResponse(e.getEventId(), e.getAggregateId(), e.getEventType(),
                        e.getEventVersion(), e.getAggregateVersion(), e.getEventData(), e.getOccurredAt()))
                .toList();
    }

    @Transactional(readOnly=true)
    public OrderResponse replay(UUID id) { return OrderResponse.from(loadAggregate(id)); }

    @Transactional
    public OrderSnapshotResponse createSnapshot(UUID id) {
        OrderAggregate aggregate = loadAggregate(id);
        try {
            String data = new com.fasterxml.jackson.databind.ObjectMapper().findAndRegisterModules()
                    .writeValueAsString(OrderResponse.from(aggregate));
            OrderSnapshot snapshot = snapshotRepository.save(new OrderSnapshot(id, aggregate.getVersion(), data, Instant.now()));
            return new OrderSnapshotResponse(id, snapshot.getAggregateVersion(), snapshot.getCreatedAt(), snapshot.getSnapshotData());
        } catch (Exception e) { throw new IllegalStateException("Could not create snapshot", e); }
    }

    @Transactional(readOnly=true)
    public OrderSnapshotResponse getSnapshot(UUID id) {
        OrderSnapshot s = snapshotRepository.findTopByAggregateIdOrderByAggregateVersionDesc(id)
                .orElseThrow(() -> new com.eventflow.exception.ResourceNotFoundException("Snapshot not found for order " + id));
        return new OrderSnapshotResponse(id, s.getAggregateVersion(), s.getCreatedAt(), s.getSnapshotData());
    }

    private OrderAggregate loadAggregate(UUID id) {
        List<DomainEvent> events = eventStore.load(id);
        if (events.isEmpty()) throw new com.eventflow.exception.ResourceNotFoundException("Order not found: " + id);
        return OrderAggregate.rehydrate(events);
    }

    public record OrderSnapshotResponse(UUID orderId, long version, Instant createdAt, String state) { }
}
