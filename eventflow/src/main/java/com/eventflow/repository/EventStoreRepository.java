package com.eventflow.repository;

import com.eventflow.entity.EventStoreEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface EventStoreRepository extends JpaRepository<EventStoreEntry, Long> {
    List<EventStoreEntry> findByAggregateIdOrderByAggregateVersionAsc(UUID aggregateId);
    boolean existsByEventId(UUID eventId);
    long countByAggregateId(UUID aggregateId);
}
