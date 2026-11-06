package com.example.pos.user;

import jakarta.validation.constraints.*;

public record UserRequest(
        @NotBlank @Size(min = 3, max = 50) String username,
        @NotBlank @Size(min = 8, max = 72) String password,
        @NotNull Role role
) {}