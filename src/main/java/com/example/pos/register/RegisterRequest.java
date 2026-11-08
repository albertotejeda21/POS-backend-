package com.example.pos.register;

import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank @Size(max = 20) String code,
        @NotBlank @Size(max = 100) String name
) {}