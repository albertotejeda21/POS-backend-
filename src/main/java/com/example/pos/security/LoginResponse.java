package com.example.pos.security;

public record LoginResponse(String token, String tokenType, long expiresInSeconds, String role) {}