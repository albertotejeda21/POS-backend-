package com.example.pos.inventory;

import jakarta.validation.constraints.*;
import java.util.UUID;

public record MovementRequest(
        @NotNull UUID productId,
        @NotNull MovementType type,
        int quantity,
        @Size(max = 200) String reason
) {}

