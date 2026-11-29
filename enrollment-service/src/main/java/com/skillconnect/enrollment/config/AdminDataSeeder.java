package com.skillconnect.enrollment.config;

import com.skillconnect.enrollment.entity.Role;
import com.skillconnect.enrollment.entity.User;
import com.skillconnect.enrollment.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminDataSeeder {

    @Bean
    @ConditionalOnProperty(name = "skillconnect.seed.admin", havingValue = "true", matchIfMissing = true)
    CommandLineRunner seedDefaultAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${skillconnect.admin.name:SkillConnect Admin}") String adminName,
            @Value("${skillconnect.admin.email:admin@skillconnect.com}") String adminEmail,
            @Value("${skillconnect.admin.password}") String adminPassword
    ) {
        if (adminPassword == null || adminPassword.isBlank()) {
            throw new IllegalStateException(
                    "ADMIN_PASSWORD (skillconnect.admin.password) must be configured when skillconnect.seed.admin is enabled"
            );
        }
        return args -> {
            if (!userRepository.existsByRole(Role.ADMIN)) {
                User admin = new User(
                        adminName,
                        adminEmail.trim().toLowerCase(),
                        passwordEncoder.encode(adminPassword),
                        Role.ADMIN
                );
                userRepository.save(admin);
            }
        };
    }
}
