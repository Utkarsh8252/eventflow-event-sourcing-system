package com.eventflow.repository;

import com.eventflow.entity.OrderReadModel;
import com.eventflow.domain.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface OrderReadModelRepository extends JpaRepository<OrderReadModel, UUID> {
    List<OrderReadModel> findByCustomerIdOrderByCreatedAtDesc(String customerId);
    long countByStatus(OrderStatus status);
}
