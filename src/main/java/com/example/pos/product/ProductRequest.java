package com.example.pos.product;

import jakarta.validation.constraints.*;

public record ProductRequest(
        @NotBlank @Size(max = 50) String barcode,
        @NotBlank @Size(max = 200) String name,
        @PositiveOrZero long priceCents,
        @NotNull TaxType taxType
) {}

  