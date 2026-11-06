package com.example.pos.user;


import com.example.pos.common.ConflictException;

import org.springframework.boot.context.config.ConfigDataLocationResolverContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service 
public class UserService{

    private final AppUserRepository repo;
    private final PasswordEncoder encoder;

    public UserService(AppUserRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }
@Transactional
    public UserResponse create(UserRequest r) {
        String username = r.username().trim().toLowerCase();
        if (repo.existsByUsername(username)) {
            throw new ConflictException("Ya existe el usuario " + username);
        }
        AppUser u = new AppUser(username, encoder.encode(r.password()), r.role());
        return UserResponse.from(repo.save(u));
    }

@Transactional(readOnly = true)
    public Page<UserResponse> list(Pageable pageable) {
        return repo.findAll(pageable).map(UserResponse::from);
    }
}