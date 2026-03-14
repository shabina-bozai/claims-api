package com.example.claims.dto;

import com.example.claims.entity.Claim;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ClaimDto {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateRequest {

        @NotBlank(message = "Title is required")
        @Size(max = 100)
        private String title;

        @Size(max = 1000)
        private String description;

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be positive")
        private BigDecimal amount;

        @NotBlank(message = "Claimant name is required")
        @Size(max = 150)
        private String claimantName;

        @NotBlank(message = "Claimant email is required")
        @Email(message = "Invalid email format")
        private String claimantEmail;

        @NotBlank(message = "Policy number is required")
        @Size(max = 50)
        private String policyNumber;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UpdateRequest {

        @Size(max = 100)
        private String title;

        @Size(max = 1000)
        private String description;

        private Claim.ClaimStatus status;

        @DecimalMin(value = "0.01", message = "Amount must be positive")
        private BigDecimal amount;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private Long id;
        private String title;
        private String description;
        private Claim.ClaimStatus status;
        private BigDecimal amount;
        private String claimantName;
        private String claimantEmail;
        private String policyNumber;
        private String createdBy;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}
