package com.juwaicambodia.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.juwaicambodia.entity.Inquiry;
import com.juwaicambodia.enums.InquiryStatus;
import com.juwaicambodia.enums.ListingType;
import com.juwaicambodia.enums.PropertyType;

public interface InquiryRepository extends JpaRepository <Inquiry, Long> {

    Page<Inquiry> findByAgentId(Long agentId, Pageable pageable);

    Page<Inquiry> findByAgentIdAndStatus(Long agentId, InquiryStatus status, Pageable pageable);

    Optional<Inquiry> findByIdAndAgentId(Long id, Long agentId);

    long countByStatus(InquiryStatus status);

    long countByAgentIdAndStatus(Long agentId, InquiryStatus status);

    long countByAgentBranchId(Long branchId);

    long countByAgentBranchIdAndStatus(Long branchId, InquiryStatus status);

    @Query("SELECT i FROM Inquiry i " +
            "WHERE i.province.id = :provinceId " +
            "AND (i.propertyType IS NULL OR i.propertyType = :propertyType) " +
            "AND (i.listingType IS NULL OR i.listingType = :listingType) " +
            "AND i.status NOT IN ('CLOSED', 'LOST')")
    List<Inquiry> findActiveInquiriesForMatching(
            @Param("provinceId") Long provinceId,
            @Param("propertyType") PropertyType propertyType,
            @Param("listingType") ListingType listingType
    );
    
}
