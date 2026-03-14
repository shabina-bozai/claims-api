package com.example.claims.config;

import com.example.claims.entity.AppUser;
import com.example.claims.entity.Claim;
import com.example.claims.repository.ClaimRepository;
import com.example.claims.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ClaimRepository claimRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedUsers();
        seedClaims();
    }

    private void seedUsers() {
        if (userRepository.count() > 0) return;

        userRepository.saveAll(java.util.List.of(
            AppUser.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .email("admin@claims.com")
                .roles(Set.of("ADMIN", "ADJUSTER", "USER"))
                .enabled(true)
                .build(),
            AppUser.builder()
                .username("adjuster")
                .password(passwordEncoder.encode("adjuster123"))
                .email("adjuster@claims.com")
                .roles(Set.of("ADJUSTER", "USER"))
                .enabled(true)
                .build(),
            AppUser.builder()
                .username("user")
                .password(passwordEncoder.encode("user123"))
                .email("user@claims.com")
                .roles(Set.of("USER"))
                .enabled(true)
                .build()
        ));
        log.info("Seeded 3 users: admin / adjuster / user");
    }

    private void seedClaims() {
        if (claimRepository.count() > 0) return;

        claimRepository.saveAll(java.util.List.of(
            Claim.builder()
                .title("Vehicle Damage Claim")
                .description("Front bumper damage after collision")
                .status(Claim.ClaimStatus.SUBMITTED)
                .amount(new BigDecimal("3500.00"))
                .claimantName("Alice Johnson")
                .claimantEmail("alice@example.com")
                .policyNumber("POL-001-2024")
                .createdBy("user")
                .build(),
            Claim.builder()
                .title("Home Water Damage")
                .description("Pipe burst causing floor damage")
                .status(Claim.ClaimStatus.UNDER_REVIEW)
                .amount(new BigDecimal("12000.00"))
                .claimantName("Bob Smith")
                .claimantEmail("bob@example.com")
                .policyNumber("POL-002-2024")
                .createdBy("user")
                .build(),
            Claim.builder()
                .title("Medical Expense Claim")
                .description("Emergency surgery reimbursement")
                .status(Claim.ClaimStatus.APPROVED)
                .amount(new BigDecimal("45000.00"))
                .claimantName("Carol White")
                .claimantEmail("carol@example.com")
                .policyNumber("POL-003-2024")
                .createdBy("adjuster")
                .build()
        ));
        log.info("Seeded 3 sample claims");
    }
}
