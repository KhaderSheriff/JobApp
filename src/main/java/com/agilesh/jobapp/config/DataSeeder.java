package com.agilesh.jobapp.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.agilesh.jobapp.model.AppUser;
import com.agilesh.jobapp.repository.AppUserRepo;

@Configuration
public class DataSeeder {

    @Bean
    public CommandLineRunner seedAdmin(
            AppUserRepo userRepo,
            PasswordEncoder passwordEncoder,
            @Value("${app.security.seed-username}") String username,
            @Value("${app.security.seed-password}") String password,
            @Value("${app.security.seed-role}") String role) {
        return args -> {
            if (!userRepo.existsByUsername(username)) {
                userRepo.save(new AppUser(null, username, passwordEncoder.encode(password), role, true));
            }
        };
    }
}
