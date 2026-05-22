package com.company.adminapi.config;

import com.company.adminapi.domain.entity.User;
import com.company.adminapi.domain.enums.Role;
import com.company.adminapi.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AdminProperties adminProperties;

    public DataInitializer(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           AdminProperties adminProperties) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminProperties = adminProperties;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.existsByEmail(adminProperties.getEmail())) {
            log.info("Default admin already exists — skipping initialization");
            return;
        }

        User admin = new User();
        admin.setEmail(adminProperties.getEmail());
        admin.setPasswordHash(passwordEncoder.encode(adminProperties.getPassword()));
        admin.setFullName(adminProperties.getFullName());
        admin.setRole(Role.ADMIN);

        userRepository.save(admin);
        log.info("Default admin created: {}", adminProperties.getEmail());
    }
}