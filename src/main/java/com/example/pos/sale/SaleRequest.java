package com.example.pos.sale;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import java.util.UUID;

public record SaleRequest(
        @NotNull UUID id,
        @NotNull UUID registerId,
        @NotEmpty @Valid List<SaleItemRequest> items
) {}