package com.example.pos.register;

import java.util.UUID;

public record RegisterResponse(UUID id, String code, String name, long lastFolio, boolean active) {
    static RegisterResponse from(Register r) {
        return new RegisterResponse(r.getId(), r.getCode(), r.getName(), r.getLastFolio(), r.isActive());
    }
}