package com.example.pos.security;

import com.example.pos.common.InvalidCredentialsException;
import com.example.pos.user.AppUser;
import com.example.pos.user.AppUserRepository;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AppUserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthController(AppUserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest r) {
        AppUser u = users.findByUsername(r.username().trim().toLowerCase())
                .filter(AppUser::isActive)
                .filter(x -> encoder.matches(r.password(), x.getPasswordHash()))
                .orElseThrow(InvalidCredentialsException::new);
        return new LoginResponse(jwt.issue(u), "Bearer", jwt.ttlSeconds(), u.getRole().name());
    }
}