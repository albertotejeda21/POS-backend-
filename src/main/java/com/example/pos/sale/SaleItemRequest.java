package com.example.pos.sale;

import jakarta.validation.constraints.*;
import java.util.UUID;

public record SaleItemRequest(
        @NotNull UUID productId,
        @Positive @Max(100000) int quantity
) {}