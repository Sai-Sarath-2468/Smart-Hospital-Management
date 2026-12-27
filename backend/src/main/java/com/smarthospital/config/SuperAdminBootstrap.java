package com.smarthospital.config;

import com.smarthospital.common.enums.Role;
import com.smarthospital.user.entity.User;
import com.smarthospital.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SuperAdminBootstrap implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap-admin.email:}")
    private String adminEmail;

    @Value("${app.bootstrap-admin.password:}")
    private String adminPassword;

    @Override
    public void run(ApplicationArguments args) {

        if (adminEmail.isBlank() || adminPassword.isBlank()) {
            System.out.println(
                    "Super Admin bootstrap skipped: credentials not configured."
            );
            return;
        }

        String email = adminEmail.trim().toLowerCase();

        boolean adminExists = userRepository.existsByRole(Role.SUPER_ADMIN);

        if (adminExists) {
            System.out.println("Super Admin account already exists.");
            return;
        }

        if (userRepository.existsByEmail(email)) {
            throw new IllegalStateException(
                    "Bootstrap email already belongs to another account."
            );
        }

        User admin = User.builder()
                .fullName("System Administrator")
                .email(email)
                .password(passwordEncoder.encode(adminPassword))
                .role(Role.SUPER_ADMIN)
                .enabled(true)
                .build();

        userRepository.save(admin);

        System.out.println("Initial Super Admin account created.");
    }
}