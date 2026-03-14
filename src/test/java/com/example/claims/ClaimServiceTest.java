package com.example.claims;

import com.example.claims.dto.ClaimDto;
import com.example.claims.entity.Claim;
import com.example.claims.exception.ResourceNotFoundException;
import com.example.claims.repository.ClaimRepository;
import com.example.claims.service.ClaimService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClaimServiceTest {

    @Mock ClaimRepository claimRepository;
    @InjectMocks ClaimService claimService;

    private Claim sampleClaim;

    @BeforeEach
    void setUp() {
        sampleClaim = Claim.builder()
                .id(1L)
                .title("Test Claim")
                .status(Claim.ClaimStatus.SUBMITTED)
                .amount(new BigDecimal("1000.00"))
                .claimantName("John Doe")
                .claimantEmail("john@example.com")
                .policyNumber("POL-001")
                .createdBy("user")
                .build();

        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("user");
        SecurityContext ctx = mock(SecurityContext.class);
        when(ctx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(ctx);
    }

    @Test
    void getClaimById_returnsClaim() {
        when(claimRepository.findById(1L)).thenReturn(Optional.of(sampleClaim));
        ClaimDto.Response response = claimService.getClaimById(1L);
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getTitle()).isEqualTo("Test Claim");
    }

    @Test
    void getClaimById_throwsWhenNotFound() {
        when(claimRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> claimService.getClaimById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createClaim_savesAndReturns() {
        ClaimDto.CreateRequest req = ClaimDto.CreateRequest.builder()
                .title("New Claim")
                .amount(new BigDecimal("500.00"))
                .claimantName("Jane")
                .claimantEmail("jane@example.com")
                .policyNumber("POL-002")
                .build();

        when(claimRepository.save(any(Claim.class))).thenReturn(sampleClaim);
        ClaimDto.Response response = claimService.createClaim(req);
        assertThat(response).isNotNull();
        verify(claimRepository).save(any(Claim.class));
    }

    @Test
    void deleteClaim_callsDelete() {
        when(claimRepository.findById(1L)).thenReturn(Optional.of(sampleClaim));
        claimService.deleteClaim(1L);
        verify(claimRepository).delete(sampleClaim);
    }

    @Test
    void getAllClaims_returnsPaged() {
        Page<Claim> page = new PageImpl<>(List.of(sampleClaim));
        when(claimRepository.findWithFilters(any(), any(), any())).thenReturn(page);
        Page<ClaimDto.Response> result = claimService.getAllClaims(null, null, 0, 10, "createdAt");
        assertThat(result.getTotalElements()).isEqualTo(1);
    }
}
