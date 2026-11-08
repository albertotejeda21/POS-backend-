package com.example.pos.cash;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/shifts")
public class ShiftController {

    private final ShiftService service;

    public ShiftController(ShiftService service) { this.service = service; }

    @PostMapping("/open")
    @ResponseStatus(HttpStatus.CREATED)
    public ShiftResponse open(@Valid @RequestBody OpenShiftRequest r) { return service.open(r); }

    @PostMapping("/close")
    public ShiftResponse close(@Valid @RequestBody CloseShiftRequest r) { return service.close(r); }

    @GetMapping("/current")
    public ShiftResponse current(@RequestParam UUID registerId) { return service.current(registerId); }

    @GetMapping("/{id}")
    public ShiftResponse get(@PathVariable UUID id) { return service.get(id); }
}