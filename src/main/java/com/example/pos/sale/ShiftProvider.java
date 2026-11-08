package com.example.pos.sale;

import java.util.UUID;

public interface ShiftProvider {
    UUID requireOpenShiftId(UUID registerId);
}
