package com.example.pos.register;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "register")
public class Register {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(name = "last_folio", nullable = false)
    private long lastFolio;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected Register() {}

    public Register(String code, String name) {
        this.id = UUID.randomUUID();
        this.code = code;
        this.name = name;
    }

    public long nextFolio() { return ++lastFolio; }

    public UUID getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public long getLastFolio() { return lastFolio; }
    public boolean isActive() { return active; }
}