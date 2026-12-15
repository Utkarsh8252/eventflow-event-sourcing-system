package com.eventflow.repository;

import com.eventflow.entity.OrderSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface OrderSnapshotRepository extends JpaRepository<OrderSnapshot, Long> {
    Optional<OrderSnapshot> findTopByAggregateIdOrderByAggregateVersionDesc(UUID aggregateId);
}
