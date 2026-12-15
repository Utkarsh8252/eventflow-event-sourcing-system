package com.eventflow.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CreateOrderRequest(
        @NotBlank @Size(max=100) String customerId,
        @NotBlank @Size(max=200) String productName,
        @Min(1) @Max(10000) int quantity,
        @NotNull @DecimalMin(value="0.01") BigDecimal totalAmount
) { }
