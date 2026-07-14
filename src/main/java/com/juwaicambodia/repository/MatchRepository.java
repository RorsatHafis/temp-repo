package com.juwaicambodia.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.juwaicambodia.entity.Match;

public interface MatchRepository extends JpaRepository<Match, Long> {

    Page<Match> findByInquiryIdOrderByMatchScoreDesc(Long inquiryId, Pageable pageable);

    Page<Match> findByPropertyIdOrderByMatchScoreDesc(Long propertyId, Pageable pageable);

    boolean existsByInquiryIdAndPropertyId(Long inquiryId, Long propertyId);

    long countByInquiryId(Long inquiryId);

    long countByInquiryIdAndIsViewedFalse(Long inquiryId);

    @Query("SELECT COUNT(m) FROM Match m " +
            "WHERE m.inquiry.agent.id = :agentId " +
            "AND m.isViewed = false")
    long countUnreadMatchesByAgentId(@Param("agentId") Long agentId);

    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("UPDATE Match m SET m.isViewed = true WHERE m.inquiry.id = :inquiryId")
    int markAllViewedByInquiryId(@Param("inquiryId") Long inquiryId);
    
}
