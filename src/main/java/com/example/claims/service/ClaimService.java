package com.example.claims.service;

import com.example.claims.dto.ClaimDto;
import com.example.claims.entity.Claim;
import com.example.claims.exception.ResourceNotFoundException;
import com.example.claims.repository.ClaimRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClaimService {

    private final ClaimRepository claimRepository;

    @Transactional(readOnly = true)
    public Page<ClaimDto.Response> getAllClaims(Claim.ClaimStatus status,
                                                String claimantEmail,
                                                int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).descending());
        return claimRepository.findWithFilters(status, claimantEmail, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ClaimDto.Response getClaimById(Long id) {
        return toResponse(findById(id));
    }

    @Transactional
    public ClaimDto.Response createClaim(ClaimDto.CreateRequest request) {
        Claim claim = Claim.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(Claim.ClaimStatus.SUBMITTED)
                .amount(request.getAmount())
                .claimantName(request.getClaimantName())
                .claimantEmail(request.getClaimantEmail())
                .policyNumber(request.getPolicyNumber())
                .createdBy(currentUser())
                .build();

        Claim saved = claimRepository.save(claim);
        log.info("Created claim id={} by {}", saved.getId(), saved.getCreatedBy());
        return toResponse(saved);
    }

    @Transactional
    public ClaimDto.Response updateClaim(Long id, ClaimDto.UpdateRequest request) {
        Claim claim = findById(id);

        if (request.getTitle() != null)       claim.setTitle(request.getTitle());
        if (request.getDescription() != null)  claim.setDescription(request.getDescription());
        if (request.getAmount() != null)       claim.setAmount(request.getAmount());
        if (request.getStatus() != null)       claim.setStatus(request.getStatus());

        Claim saved = claimRepository.save(claim);
        log.info("Updated claim id={}", saved.getId());
        return toResponse(saved);
    }

    @Transactional
    public void deleteClaim(Long id) {
        Claim claim = findById(id);
        claimRepository.delete(claim);
        log.warn("Deleted claim id={} by {}", id, currentUser());
    }

    @Transactional
    public ClaimDto.Response updateStatus(Long id, Claim.ClaimStatus newStatus) {
        Claim claim = findById(id);
        claim.setStatus(newStatus);
        Claim saved = claimRepository.save(claim);
        log.info("Status of claim id={} changed to {}", id, newStatus);
        return toResponse(saved);
    }

    private Claim findById(Long id) {
        return claimRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found with id: " + id));
    }

    private String currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : "system";
    }

    private ClaimDto.Response toResponse(Claim c) {
        return ClaimDto.Response.builder()
                .id(c.getId())
                .title(c.getTitle())
                .description(c.getDescription())
                .status(c.getStatus())
                .amount(c.getAmount())
                .claimantName(c.getClaimantName())
                .claimantEmail(c.getClaimantEmail())
                .policyNumber(c.getPolicyNumber())
                .createdBy(c.getCreatedBy())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }
}
