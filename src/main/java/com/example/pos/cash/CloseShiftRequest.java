package com.example.pos.cash;

import jakarta.validation.constraints.PositiveOrZero;

public record CloseShiftRequest(@PositiveOrZero long countedCents) {}