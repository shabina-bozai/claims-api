package com.example.claims.config;

import com.example.claims.repository.ClaimRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.*;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ClaimsHealthIndicator implements HealthIndicator {

    private final ClaimRepository claimRepository;

    @Override
    public Health health() {
        try {
            long count = claimRepository.count();
            return Health.up()
                    .withDetail("claimsRepository", "available")
                    .withDetail("totalClaims", count)
                    .build();
        } catch (Exception e) {
            return Health.down()
                    .withDetail("claimsRepository", "unavailable")
                    .withException(e)
                    .build();
        }
    }
}
