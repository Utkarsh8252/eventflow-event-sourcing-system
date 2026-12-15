package com.eventflow.service;

import com.eventflow.domain.OrderStatus;
import com.eventflow.repository.OrderReadModelRepository;
import org.springframework.stereotype.Service;
import java.util.EnumMap;
import java.util.Map;

@Service
public class AnalyticsService {
    private final OrderReadModelRepository repository;
    public AnalyticsService(OrderReadModelRepository repository) { this.repository=repository; }
    public Map<String, Long> countsByStatus() {
        Map<String, Long> result = new java.util.LinkedHashMap<>();
        for (OrderStatus status : OrderStatus.values()) result.put(status.name(), repository.countByStatus(status));
        return result;
    }
}
