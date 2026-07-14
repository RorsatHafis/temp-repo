package com.juwaicambodia.controller.v1;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.juwaicambodia.dto.response.common.ApiResponse;
import com.juwaicambodia.dto.response.common.PageResponse;
import com.juwaicambodia.dto.response.match.MatchResponse;
import com.juwaicambodia.repository.MatchRepository;
import com.juwaicambodia.service.MatchService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class MatchController {

    private final MatchService matchService;
    private final MatchRepository matchRepository;

    @GetMapping("/api/v1/inquiries/{inquiryId}/matches")
    public ResponseEntity<ApiResponse<PageResponse<MatchResponse>>> getMatchesForInquiry(
            @PathVariable Long inquiryId,
            @PageableDefault(size = 20) Pageable pageable) {
 
        PageResponse<MatchResponse> matches = matchService.getMatchesForInquiry(inquiryId, pageable);
 
        matchRepository.markAllViewedByInquiryId(inquiryId);
 
        return ResponseEntity.ok(ApiResponse.ok(matches));

    }

    @GetMapping("/api/v1/properties/{propertyId}/matches")
    public ResponseEntity<ApiResponse<PageResponse<MatchResponse>>> getMatchesForProperty(
            @PathVariable Long propertyId,
            @PageableDefault(size = 20) Pageable pageable) {

        return ResponseEntity.ok(ApiResponse.ok(
                matchService.getMatchesForProperty(propertyId, pageable)));
                
    }
    
}
