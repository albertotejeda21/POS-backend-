package com.example.pos.register;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/registers")
public class RegisterController {

    private final RegisterService service;

    public RegisterController(RegisterService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse create(@Valid @RequestBody RegisterRequest r) { return service.create(r); }

    @GetMapping
    public List<RegisterResponse> list() { return service.list(); }
}