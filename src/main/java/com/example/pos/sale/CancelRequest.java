package com.example.pos.sale;

import jakarta.validation.constraints.*;

public record CancelRequest(@NotBlank @Size(max = 200) String reason) {}