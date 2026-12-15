package com.eventflow.dto;

import jakarta.validation.constraints.NotBlank;

public record ShipRequest(@NotBlank String trackingNumber) { }
