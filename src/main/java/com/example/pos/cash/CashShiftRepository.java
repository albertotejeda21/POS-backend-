package com.example.pos.cash;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;
import java.util.List;


public interface CashShiftRepository extends JpaRepository<CashShift, UUID> {
    Optional<CashShift> findByRegisterIdAndStatus(UUID registerId, ShiftStatus status);
}