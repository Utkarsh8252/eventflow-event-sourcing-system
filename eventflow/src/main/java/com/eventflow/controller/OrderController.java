package com.eventflow.controller;

import com.eventflow.dto.*;
import com.eventflow.service.OrderApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderApplicationService service;
    public OrderController(OrderApplicationService service) { this.service=service; }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@Valid @RequestBody CreateOrderRequest request) { return service.create(request); }

    @PostMapping("/{id}/pay")
    public OrderResponse pay(@PathVariable UUID id, @Valid @RequestBody PaymentRequest request) { return service.pay(id, request); }

    @PostMapping("/{id}/ship")
    public OrderResponse ship(@PathVariable UUID id, @Valid @RequestBody ShipRequest request) { return service.ship(id, request); }

    @PostMapping("/{id}/cancel")
    public OrderResponse cancel(@PathVariable UUID id, @Valid @RequestBody CancelRequest request) { return service.cancel(id, request); }

    @GetMapping("/{id}") public OrderResponse get(@PathVariable UUID id) { return service.get(id); }
    @GetMapping("/{id}/events") public List<EventResponse> history(@PathVariable UUID id) { return service.history(id); }
    @GetMapping("/{id}/replay") public OrderResponse replay(@PathVariable UUID id) { return service.replay(id); }
    @PostMapping("/{id}/snapshots") public OrderApplicationService.OrderSnapshotResponse snapshot(@PathVariable UUID id) { return service.createSnapshot(id); }
    @GetMapping("/{id}/snapshots/latest") public OrderApplicationService.OrderSnapshotResponse latestSnapshot(@PathVariable UUID id) { return service.getSnapshot(id); }
}
