package com.eventflow.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record PaymentRequest(@NotBlank String transactionId,
        @NotNull @DecimalMin(value="0.01") BigDecimal amount) { }
