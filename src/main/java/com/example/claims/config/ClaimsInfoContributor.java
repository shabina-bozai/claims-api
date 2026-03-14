package com.example.claims.config;

import com.example.claims.repository.ClaimRepository;
import com.example.claims.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class ClaimsInfoContributor implements InfoContributor {

    private final ClaimRepository claimRepository;
    private final UserRepository userRepository;

    @Override
    public void contribute(Info.Builder builder) {
        builder.withDetail("stats", Map.of(
                "totalClaims", claimRepository.count(),
                "totalUsers",  userRepository.count()
        ));
    }
}
