package com.example.pos.cash;


import jakarta.validation.constraints.*;
import java.util.UUID;
import jakarta.validation.constraints.PositiveOrZero;



public record CloseShiftRequest(@NotNull UUID registerId, @PositiveOrZero long countedCents) {}