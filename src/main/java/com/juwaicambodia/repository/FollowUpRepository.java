package com.juwaicambodia.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.juwaicambodia.entity.FollowUp;

public interface FollowUpRepository extends JpaRepository<FollowUp, Long> {

    List<FollowUp> findByInquiryIdOrderByCreatedAtDesc(Long inquiryId);

    long countByInquiryId(Long inquiryId);
    
}
