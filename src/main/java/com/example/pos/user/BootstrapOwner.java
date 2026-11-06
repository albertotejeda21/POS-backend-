package com.example.pos.user;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class BootstrapOwner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(BootstrapOwner.class);

    private final AppUserRepository repo;
    private final UserService userService;
    private final String username;
    private final String password;

    public BootstrapOwner(AppUserRepository repo, UserService userService,
                        @Value("${app.bootstrap.owner-username}") String username,
                        @Value("${app.bootstrap.owner-password}") String password) {
        this.repo = repo;
        this.userService = userService;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (repo.count() == 0) {
            userService.create(new UserRequest(username, password, Role.OWNER));
            log.info("Usuario dueño inicial creado: {}", username);
        }
    }
}