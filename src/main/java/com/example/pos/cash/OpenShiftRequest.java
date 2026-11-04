package com.example.pos.cash;

import jakarta.validation.constraints.PositiveOrZero;

public record OpenShiftRequest(@PositiveOrZero long openingCents) {}