package com.example.claims.controller;

import com.example.claims.dto.ApiResponse;
import com.example.claims.dto.ClaimDto;
import com.example.claims.entity.Claim;
import com.example.claims.service.ClaimService;
import io.micrometer.tracing.Tracer;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/claims")
@RequiredArgsConstructor
public class ClaimController {

    private final ClaimService claimService;
    private final Tracer tracer;

    @GetMapping
    @PreAuthorize("hasAnyRole('USER','ADJUSTER','ADMIN')")
    public ResponseEntity<ApiResponse<Page<ClaimDto.Response>>> getAllClaims(
            @RequestParam(required = false) Claim.ClaimStatus status,
            @RequestParam(required = false) String claimantEmail,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy) {

        log.debug("GET /claims status={} page={}", status, page);
        Page<ClaimDto.Response> claims = claimService.getAllClaims(status, claimantEmail, page, size, sortBy);
        return ResponseEntity.ok(withTrace(ApiResponse.ok(claims)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER','ADJUSTER','ADMIN')")
    public ResponseEntity<ApiResponse<ClaimDto.Response>> getClaimById(@PathVariable Long id) {
        log.debug("GET /claims/{}", id);
        return ResponseEntity.ok(withTrace(ApiResponse.ok(claimService.getClaimById(id))));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('USER','ADJUSTER','ADMIN')")
    public ResponseEntity<ApiResponse<ClaimDto.Response>> createClaim(
            @Valid @RequestBody ClaimDto.CreateRequest request) {

        log.info("POST /claims - creating claim: {}", request.getTitle());
        ClaimDto.Response created = claimService.createClaim(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(withTrace(ApiResponse.ok("Claim created successfully", created)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADJUSTER','ADMIN')")
    public ResponseEntity<ApiResponse<ClaimDto.Response>> updateClaim(
            @PathVariable Long id,
            @Valid @RequestBody ClaimDto.UpdateRequest request) {

        log.info("PUT /claims/{}", id);
        return ResponseEntity.ok(withTrace(ApiResponse.ok("Claim updated", claimService.updateClaim(id, request))));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADJUSTER','ADMIN')")
    public ResponseEntity<ApiResponse<ClaimDto.Response>> updateStatus(
            @PathVariable Long id,
            @RequestParam Claim.ClaimStatus status) {

        log.info("PATCH /claims/{}/status -> {}", id, status);
        return ResponseEntity.ok(withTrace(ApiResponse.ok("Status updated", claimService.updateStatus(id, status))));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteClaim(@PathVariable Long id) {
        log.warn("DELETE /claims/{}", id);
        claimService.deleteClaim(id);
        return ResponseEntity.ok(withTrace(ApiResponse.ok("Claim deleted", null)));
    }

    private <T> ApiResponse<T> withTrace(ApiResponse<T> response) {
        if (tracer.currentSpan() != null) {
            response.setTraceId(tracer.currentSpan().context().traceId());
        }
        return response;
    }
}
