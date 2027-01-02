package com.nexus.user;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DemoUsers implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String password;

    public DemoUsers(UserRepository userRepository, PasswordEncoder passwordEncoder,
                     @Value("${NEXUS_DEMO_PASSWORD:}") String password) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (password.isBlank()) {
            return;
        }
        createIfMissing("operator", Role.OPERATOR);
        createIfMissing("viewer", Role.VIEWER);
    }

    private void createIfMissing(String username, Role role) {

        if (userRepository.findByUsername(username).isPresent()) {
            return;
        }

        String passwordHash = passwordEncoder.encode(password);
        User user = new User(username, passwordHash, role);
        userRepository.save(user);
    }
}