package com.juwaicambodia.service.impl;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.juwaicambodia.dto.response.agent.AgentSummaryResponse;
import com.juwaicambodia.dto.response.common.PageResponse;
import com.juwaicambodia.dto.response.match.MatchResponse;
import com.juwaicambodia.dto.response.property.PropertySummaryResponse;
import com.juwaicambodia.entity.Agent;
import com.juwaicambodia.entity.Inquiry;
import com.juwaicambodia.entity.Match;
import com.juwaicambodia.entity.Property;
import com.juwaicambodia.entity.PropertyMedia;
import com.juwaicambodia.enums.NotificationType;
import com.juwaicambodia.enums.ReferenceType;
import com.juwaicambodia.exception.ResourceNotFoundException;
import com.juwaicambodia.repository.AgentRepository;
import com.juwaicambodia.repository.InquiryRepository;
import com.juwaicambodia.repository.MatchRepository;
import com.juwaicambodia.repository.PropertyMediaRepository;
import com.juwaicambodia.repository.PropertyRepository;
import com.juwaicambodia.service.MatchService;
import com.juwaicambodia.service.NotificationService;
import com.juwaicambodia.util.MatchCalculator;
import com.juwaicambodia.util.SecurityUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class MatchServiceImpl implements MatchService {

    private static final int MINIMUM_MATCH_SCORE = 30;
 
    private final InquiryRepository inquiryRepository;
    private final PropertyRepository propertyRepository;
    private final MatchRepository matchRepository;
    private final AgentRepository agentRepository;
    private final PropertyMediaRepository mediaRepository;
    private final MatchCalculator matchCalculator;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public void calculateMatchesForInquiry (Long inquiryId) {

        Inquiry inquiry = inquiryRepository.findById(inquiryId)
                .orElseThrow(() -> new ResourceNotFoundException("Inquiry", "id", inquiryId));

        Specification<Property> candidateSpec = buildCandidateSpec(inquiry);
        List<Property> candidates = propertyRepository.findAll(candidateSpec);
 
        int newMatchCount = scoreAndSave(inquiry, candidates);

        if (newMatchCount > 0) {

            notificationService.send(
                    inquiry.getAgent(),
                    NotificationType.NEW_MATCH,
                    newMatchCount + " new " + (newMatchCount == 1 ? "match" : "matches") + " found",
                    newMatchCount + " " + (newMatchCount == 1 ? "property matches" : "properties match")
                            + " the requirements for " + inquiry.getCustomerName(),
                    inquiryId,
                    ReferenceType.INQUIRY
            );

            log.info("Matching for inquiry {}: {} new matches created", inquiryId, newMatchCount);

        }

    }

    @Override
    @Transactional
    public void calculateMatchesForProperty (Long propertyId) {

        Property property = propertyRepository.findByIdWithDetails(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Property", "id", propertyId));
 
        if (property.getProvince() == null) {

            log.warn("Property {} has no province — skipping matching", propertyId);
            return;

        }

        List<Inquiry> candidates = inquiryRepository.findActiveInquiriesForMatching(
                property.getProvince().getId(),
                property.getPropertyType(),
                property.getListingType()
        );

        int newMatchCount = 0;

        for (Inquiry inquiry : candidates) {

            int score = matchCalculator.score(inquiry, property);

            if (score >= MINIMUM_MATCH_SCORE
                    && !matchRepository.existsByInquiryIdAndPropertyId(inquiryId(inquiry), propertyId)) {

                Match match = createMatch(inquiry, property, score);
                matchRepository.save(match);
                newMatchCount++;
 
                notificationService.send(
                        inquiry.getAgent(),
                        NotificationType.NEW_MATCH,
                        "New matching property found",
                        "A new property matches the requirements for " + inquiry.getCustomerName()
                                + " (" + score + "% match).",
                        inquiry.getId(),
                        ReferenceType.INQUIRY
                );

            }

        }
 
        log.info("Matching for property {}: {} new matches created", propertyId, newMatchCount);

    }

    @Override
    public PageResponse<MatchResponse> getMatchesForInquiry (Long inquiryId, Pageable pageable) {

        Agent agent = getCurrentAgent();
        inquiryRepository.findByIdAndAgentId(inquiryId, agent.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Inquiry", "id", inquiryId));
 
        Page<Match> page = matchRepository.findByInquiryIdOrderByMatchScoreDesc(inquiryId, pageable);

        List<Long> propertyIds = page.getContent().stream()
                .map(m -> m.getProperty().getId())
                .toList();
        Map<Long, String> coverPhotos = fetchCoverPhotos(propertyIds);
 
        return PageResponse.from(page.map(m ->
                toMatchResponse(m, coverPhotos.get(m.getProperty().getId()))));

    }

    @Override
    public PageResponse<MatchResponse> getMatchesForProperty (Long propertyId, Pageable pageable) {

        Agent agent = getCurrentAgent();
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Property", "id", propertyId));

        if (!property.getAgent().getId().equals(agent.getId())) {

            throw new ResourceNotFoundException("Property", "id", propertyId);

        }
 
        Page<Match> page = matchRepository.findByPropertyIdOrderByMatchScoreDesc(propertyId, pageable);
        String coverPhotoUrl = mediaRepository.findByPropertyIdAndIsCoverTrue(propertyId)
                .map(PropertyMedia::getFileUrl).orElse(null);
 
        return PageResponse.from(page.map(m -> toMatchResponse(m, coverPhotoUrl)));

    }

    private Specification<Property> buildCandidateSpec (Inquiry inquiry) {

        Long provinceId = inquiry.getProvince() != null ? inquiry.getProvince().getId() : null;

        return com.juwaicambodia.repository.PropertySpecification.withFilters(
                provinceId,
                inquiry.getPropertyType(),   // null = any type
                inquiry.getListingType(),    // null = sale or rent
                inquiry.getPreferredDistrict(),
                null,                        // no price pre-filter — scoring handles budget
                null,
                null,
                null                         // no size pre-filter — scoring handles size
        );

    }

    private int scoreAndSave(Inquiry inquiry, List<Property> candidates) {

        int count = 0;

        for (Property property : candidates) {

            int score = matchCalculator.score(inquiry, property);

            if (score >= MINIMUM_MATCH_SCORE
                    && !matchRepository.existsByInquiryIdAndPropertyId(
                            inquiry.getId(), property.getId())) {

                matchRepository.save(createMatch(inquiry, property, score));
                count++;

            }

        }

        return count;

    }

    private Match createMatch(Inquiry inquiry, Property property, int score) {

        Match match = new Match();

        match.setInquiry(inquiry);
        match.setProperty(property);
        match.setMatchScore(score);
        match.setIsViewed(false);

        return match;
        
    }

    private Long inquiryId (Inquiry inquiry) {

        return inquiry.getId();
        
    }
 
    private Agent getCurrentAgent () {

        Long userId = SecurityUtils.getCurrentUserId();

        return agentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent profile not found"));

    }
 
    private Map<Long, String> fetchCoverPhotos (List<Long> propertyIds) {

        if (propertyIds.isEmpty()) return Map.of();

        return mediaRepository.findCoverPhotosByPropertyIds(propertyIds).stream()
                .collect(Collectors.toMap(
                        m -> m.getProperty().getId(),
                        PropertyMedia::getFileUrl,
                        (first, second) -> first
                ));

    }

    private MatchResponse toMatchResponse (Match match, String coverPhotoUrl) {

        Property p = match.getProperty();

        return MatchResponse.builder()
                .id(match.getId())
                .matchScore(match.getMatchScore())
                .isViewed(match.getIsViewed())
                .createdAt(match.getCreatedAt())
                .property(PropertySummaryResponse.builder()
                        .id(p.getId())
                        .title(p.getTitle())
                        .propertyType(p.getPropertyType())
                        .propertyTypeDisplay(p.getPropertyType().getDisplayName())
                        .listingType(p.getListingType())
                        .listingTypeDisplay(p.getListingType().getDisplayName())
                        .provinceName(p.getProvince() != null ? p.getProvince().getName() : null)
                        .district(p.getDistrict())
                        .bedrooms(p.getBedrooms())
                        .price(p.getPrice())
                        .currency(p.getCurrency())
                        .status(p.getStatus())
                        .statusDisplay(p.getStatus().getDisplayName())
                        .coverPhotoUrl(coverPhotoUrl)
                        .viewsCount(p.getViewsCount())
                        .createdAt(p.getCreatedAt())
                        .agent(p.getAgent() != null ? AgentSummaryResponse.builder()
                                .id(p.getAgent().getId())
                                .fullName(p.getAgent().getFullName())
                                .phone(p.getAgent().getPhone())
                                .build() : null)
                        .build())
                .build();

    }
    
}
