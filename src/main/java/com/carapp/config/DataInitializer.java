package com.carapp.config;

import com.carapp.auth.model.User;
import com.carapp.auth.repository.UserRepository;
import com.carapp.company.model.Company;
import com.carapp.company.repository.CompanyRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@Configuration
public class DataInitializer {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, CompanyRepository CompanyRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.companyRepository = CompanyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Bean
    public CommandLineRunner initializeData() {
        return args -> {
            if (userRepository.count() == 0) {
                createDefaultUser();
            }
        };
    }

    private void createDefaultUser() {
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setCreatedAt(LocalDateTime.now());

        userRepository.save(admin);

        System.out.println("═══════════════════════════════════════");
        System.out.println("  Default user created successfully!");
        System.out.println("  Username: admin");
        System.out.println("  Password: admin123");
        System.out.println("═══════════════════════════════════════");
    }

}
