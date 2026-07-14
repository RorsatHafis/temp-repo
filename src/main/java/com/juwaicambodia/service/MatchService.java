package com.juwaicambodia.service;

import org.springframework.data.domain.Pageable;

import com.juwaicambodia.dto.response.common.PageResponse;
import com.juwaicambodia.dto.response.match.MatchResponse;

public interface MatchService {

    void calculateMatchesForInquiry (Long inquiryId);

    void calculateMatchesForProperty (Long propertyId);

    PageResponse<MatchResponse> getMatchesForInquiry(Long inquiryId, Pageable pageable);

    PageResponse<MatchResponse> getMatchesForProperty(Long propertyId, Pageable pageable);
    
}
