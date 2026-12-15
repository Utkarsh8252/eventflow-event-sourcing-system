package com.eventflow.dto;

import jakarta.validation.constraints.NotBlank;

public record CancelRequest(@NotBlank String reason) { }
