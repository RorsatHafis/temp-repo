package com.juwaicambodia.service.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.juwaicambodia.dto.request.inquiry.FollowUpRequest;
import com.juwaicambodia.dto.request.inquiry.InquiryRequest;
import com.juwaicambodia.dto.request.inquiry.InquiryStatusRequest;
import com.juwaicambodia.dto.response.common.PageResponse;
import com.juwaicambodia.dto.response.inquiry.FollowUpResponse;
import com.juwaicambodia.dto.response.inquiry.InquiryResponse;
import com.juwaicambodia.entity.Agent;
import com.juwaicambodia.entity.FollowUp;
import com.juwaicambodia.entity.Inquiry;
import com.juwaicambodia.entity.Province;
import com.juwaicambodia.entity.Property;
import com.juwaicambodia.enums.InquiryStatus;
import com.juwaicambodia.enums.NotificationType;
import com.juwaicambodia.enums.ReferenceType;
import com.juwaicambodia.exception.BadRequestException;
import com.juwaicambodia.exception.ResourceNotFoundException;
import com.juwaicambodia.repository.AgentRepository;
import com.juwaicambodia.repository.FollowUpRepository;
import com.juwaicambodia.repository.InquiryRepository;
import com.juwaicambodia.repository.MatchRepository;
import com.juwaicambodia.repository.ProvinceRepository;
import com.juwaicambodia.repository.PropertyRepository;
import com.juwaicambodia.service.InquiryService;
import com.juwaicambodia.service.MatchService;
import com.juwaicambodia.service.NotificationService;
import com.juwaicambodia.util.SecurityUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class InquiryServiceImpl implements InquiryService {

    private final InquiryRepository inquiryRepository;
    private final FollowUpRepository followUpRepository;
    private final AgentRepository agentRepository;
    private final ProvinceRepository provinceRepository;
    private final PropertyRepository propertyRepository;
    private final MatchRepository matchRepository;
    private final MatchService matchService;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public InquiryResponse createInquiry (InquiryRequest request) {

        Agent agent = getCurrentAgent();
        Province province = validateAndGetProvince(request);
 
        Inquiry inquiry = buildInquiry(request, agent, province);
        Inquiry saved = inquiryRepository.save(inquiry);

        matchService.calculateMatchesForInquiry(saved.getId());
 
        log.info("Inquiry created: inquiryId={}, agentId={}", saved.getId(), agent.getId());
        return toResponse(saved);

    }

    @Override
    @Transactional
    public InquiryResponse createPublicInquiry(Long propertyId, InquiryRequest request) {
        Property property = propertyRepository.findByIdWithDetails(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Property", "id", propertyId));
        if (property.getStatus() != com.juwaicambodia.enums.PropertyStatus.ACTIVE) {
            throw new BadRequestException("This listing is no longer available for inquiries.");
        }

        Inquiry saved = inquiryRepository.save(buildInquiry(
                request, property.getAgent(), validateAndGetProvince(request)));
        matchService.calculateMatchesForInquiry(saved.getId());
        notificationService.send(property.getAgent(), NotificationType.NEW_INQUIRY,
                "New property inquiry", request.getCustomerName() + " submitted an inquiry for " + property.getTitle() + ".",
                saved.getId(), ReferenceType.INQUIRY);
        log.info("Public inquiry created: inquiryId={}, propertyId={}", saved.getId(), propertyId);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public InquiryResponse updateInquiry (Long inquiryId, InquiryRequest request) {

        Agent agent = getCurrentAgent();
        Inquiry inquiry = getOwnedInquiry(inquiryId, agent.getId());
 
        Province province = validateAndGetProvince(request);

        inquiry.setCustomerName(request.getCustomerName());
        inquiry.setCustomerPhone(request.getCustomerPhone());
        inquiry.setCustomerEmail(request.getCustomerEmail());
        inquiry.setPropertyType(request.getPropertyType());
        inquiry.setListingType(request.getListingType());
        inquiry.setProvince(province);
        inquiry.setPreferredDistrict(request.getPreferredDistrict());
        inquiry.setMinBudget(request.getMinBudget());
        inquiry.setMaxBudget(request.getMaxBudget());
        inquiry.setMinSize(request.getMinSize());
        inquiry.setMinBedrooms(request.getMinBedrooms());
        inquiry.setNotes(request.getNotes());
 
        Inquiry saved = inquiryRepository.save(inquiry);
        log.info("Inquiry updated: inquiryId={}", inquiryId);

        return toResponse(saved);

    }

    @Override
    public InquiryResponse getInquiry (Long inquiryId) {

        Agent agent = getCurrentAgent();
        Inquiry inquiry = getOwnedInquiry(inquiryId, agent.getId());

        return toResponse(inquiry);

    }

    @Override
    public PageResponse<InquiryResponse> getMyInquiries (Pageable pageable) {

        Agent agent = getCurrentAgent();
        Page<Inquiry> page = inquiryRepository.findByAgentId(agent.getId(), pageable);

        return PageResponse.from(page.map(this::toResponse));

    }

    @Override
    @Transactional
    public InquiryResponse updateStatus (Long inquiryId, InquiryStatusRequest request) {

        Agent agent = getCurrentAgent();
        Inquiry inquiry = getOwnedInquiry(inquiryId, agent.getId());
        inquiry.setStatus(request.getStatus());
        Inquiry saved = inquiryRepository.save(inquiry);
        log.info("Inquiry status updated: inquiryId={}, status={}", inquiryId, request.getStatus());

        return toResponse(saved);

    }

    @Override
    @Transactional
    public void deleteInquiry(Long inquiryId) {

        Agent agent = getCurrentAgent();
        Inquiry inquiry = getOwnedInquiry(inquiryId, agent.getId());
        inquiry.softDelete();
        inquiryRepository.save(inquiry);

        log.info("Inquiry soft-deleted: inquiryId={}", inquiryId);

    }

    @Override
    @Transactional
    public FollowUpResponse addFollowUp (Long inquiryId, FollowUpRequest request) {

        Agent agent = getCurrentAgent();
        Inquiry inquiry = getOwnedInquiry(inquiryId, agent.getId());
 
        FollowUp followUp = new FollowUp();

        followUp.setInquiry(inquiry);
        followUp.setNotes(request.getNotes());
        followUp.setContactDate(request.getContactDate() != null
                ? request.getContactDate() : LocalDate.now());
        followUp.setNextFollowUpDate(request.getNextFollowUpDate());
 
        FollowUp saved = followUpRepository.save(followUp);
        log.info("Follow-up added: inquiryId={}, followUpId={}", inquiryId, saved.getId());

        return toFollowUpResponse(saved);

    }

    @Override
    public List<FollowUpResponse> getFollowUps (Long inquiryId) {

        Agent agent = getCurrentAgent();
        getOwnedInquiry(inquiryId, agent.getId());

        return followUpRepository.findByInquiryIdOrderByCreatedAtDesc(inquiryId)
                .stream().map(this::toFollowUpResponse).toList();

    }
    
    private Agent getCurrentAgent () {

        Long userId = SecurityUtils.getCurrentUserId();

        return agentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent profile not found"));

    }

    private Inquiry getOwnedInquiry (Long inquiryId, Long agentId) {
       
        return inquiryRepository.findByIdAndAgentId(inquiryId, agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Inquiry", "id", inquiryId));

    }

    private Province validateAndGetProvince(InquiryRequest request) {
        if (request.getMinBudget() != null && request.getMaxBudget() != null
                && request.getMaxBudget().compareTo(request.getMinBudget()) < 0) {
            throw new BadRequestException("Maximum budget must be greater than or equal to minimum budget.");
        }
        if (request.getProvinceId() == null) return null;
        return provinceRepository.findById(request.getProvinceId())
                .orElseThrow(() -> new ResourceNotFoundException("Province", "id", request.getProvinceId()));
    }

    private Inquiry buildInquiry (InquiryRequest req, Agent agent, Province province) {

        Inquiry i = new Inquiry();

        i.setAgent(agent);
        i.setCustomerName(req.getCustomerName());
        i.setCustomerPhone(req.getCustomerPhone());
        i.setCustomerEmail(req.getCustomerEmail());
        i.setPropertyType(req.getPropertyType());
        i.setListingType(req.getListingType());
        i.setProvince(province);
        i.setPreferredDistrict(req.getPreferredDistrict());
        i.setMinBudget(req.getMinBudget());
        i.setMaxBudget(req.getMaxBudget());
        i.setMinSize(req.getMinSize());
        i.setMinBedrooms(req.getMinBedrooms());
        i.setNotes(req.getNotes());
        i.setStatus(InquiryStatus.NEW);

        return i;

    }

    private InquiryResponse toResponse(Inquiry i) {
        
        return InquiryResponse.builder()
                .id(i.getId())
                .customerName(i.getCustomerName())
                .customerPhone(i.getCustomerPhone())
                .customerEmail(i.getCustomerEmail())
                .propertyType(i.getPropertyType())
                .propertyTypeDisplay(i.getPropertyType() != null ? i.getPropertyType().getDisplayName() : null)
                .listingType(i.getListingType())
                .listingTypeDisplay(i.getListingType() != null ? i.getListingType().getDisplayName() : null)
                .provinceId(i.getProvince() != null ? i.getProvince().getId() : null)
                .provinceName(i.getProvince() != null ? i.getProvince().getName() : null)
                .preferredDistrict(i.getPreferredDistrict())
                .minBudget(i.getMinBudget())
                .maxBudget(i.getMaxBudget())
                .minSize(i.getMinSize())
                .minBedrooms(i.getMinBedrooms())
                .notes(i.getNotes())
                .status(i.getStatus())
                .statusDisplay(i.getStatus().getDisplayName())
                .followUpCount(followUpRepository.countByInquiryId(i.getId()))
                .matchCount(matchRepository.countByInquiryId(i.getId()))
                .unreadMatchCount(matchRepository.countByInquiryIdAndIsViewedFalse(i.getId()))
                .createdAt(i.getCreatedAt())
                .updatedAt(i.getUpdatedAt())
                .build();

    }

    private FollowUpResponse toFollowUpResponse(FollowUp f) {

        return FollowUpResponse.builder()
                .id(f.getId())
                .notes(f.getNotes())
                .contactDate(f.getContactDate())
                .nextFollowUpDate(f.getNextFollowUpDate())
                .createdAt(f.getCreatedAt())
                .build();

    }
    
}
