package com.example.claims.repository;

import com.example.claims.entity.Claim;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClaimRepository extends JpaRepository<Claim, Long> {

    Page<Claim> findByStatus(Claim.ClaimStatus status, Pageable pageable);

    List<Claim> findByClaimantEmail(String email);

    @Query("SELECT c FROM Claim c WHERE c.policyNumber = :policyNumber")
    List<Claim> findByPolicyNumber(@Param("policyNumber") String policyNumber);

    @Query("SELECT c FROM Claim c WHERE " +
           "(:status IS NULL OR c.status = :status) AND " +
           "(:claimantEmail IS NULL OR c.claimantEmail = :claimantEmail)")
    Page<Claim> findWithFilters(
            @Param("status") Claim.ClaimStatus status,
            @Param("claimantEmail") String claimantEmail,
            Pageable pageable);
}
