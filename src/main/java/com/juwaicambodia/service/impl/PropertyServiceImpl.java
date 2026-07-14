package com.juwaicambodia.service.impl;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.juwaicambodia.dto.request.property.PropertyFilterRequest;
import com.juwaicambodia.dto.request.property.PropertyRequest;
import com.juwaicambodia.dto.request.property.PropertyStatusRequest;
import com.juwaicambodia.dto.response.agent.AgentSummaryResponse;
import com.juwaicambodia.dto.response.common.PageResponse;
import com.juwaicambodia.dto.response.property.PropertyDetailResponse;
import com.juwaicambodia.dto.response.property.PropertyMediaResponse;
import com.juwaicambodia.dto.response.property.PropertyOwnerResponse;
import com.juwaicambodia.dto.response.property.PropertySummaryResponse;
import com.juwaicambodia.entity.Agent;
import com.juwaicambodia.entity.Property;
import com.juwaicambodia.entity.PropertyMedia;
import com.juwaicambodia.entity.PropertyOwner;
import com.juwaicambodia.entity.Province;
import com.juwaicambodia.enums.AgentStatus;
import com.juwaicambodia.enums.MediaType;
import com.juwaicambodia.enums.PropertyStatus;
import com.juwaicambodia.exception.BadRequestException;
import com.juwaicambodia.exception.ResourceNotFoundException;
import com.juwaicambodia.repository.AgentRepository;
import com.juwaicambodia.repository.PropertyMediaRepository;
import com.juwaicambodia.repository.PropertyOwnerRepository;
import com.juwaicambodia.repository.PropertyRepository;
import com.juwaicambodia.repository.PropertySpecification;
import com.juwaicambodia.repository.ProvinceRepository;
import com.juwaicambodia.service.FileStorageService;
import com.juwaicambodia.service.MatchService;
import com.juwaicambodia.service.PropertyService;
//import com.juwaicambodia.service.NotificationService;
import com.juwaicambodia.util.SecurityUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class PropertyServiceImpl implements PropertyService {

    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of("createdAt", "updatedAt", "price", "viewsCount", "bedrooms");
 
    private final PropertyRepository propertyRepository;
    private final PropertyOwnerRepository ownerRepository;
    private final PropertyMediaRepository mediaRepository;
    private final AgentRepository agentRepository;
    private final ProvinceRepository provinceRepository;
    private final FileStorageService fileStorageService;
    private final MatchService matchService;
    //private final NotificationService notificationService;

    @Override
    public PageResponse<PropertySummaryResponse> searchProperties (PropertyFilterRequest filter) {

        Pageable pageable = buildPageable(filter.getPage(), filter.getSize(),
                    filter.getSortBy(), filter.getSortDirection()
                );

        Specification<Property> spec = PropertySpecification
                .withFilters(filter.getProvinceId(), filter.getPropertyType(),
                        filter.getListingType(), filter.getDistrict(), filter.getMinPrice(),
                        filter.getMaxPrice(), filter.getMinBedrooms(), filter.getMinLandSize());

        Page<Property> page = propertyRepository.findAll(spec, pageable);

        Map<Long, String> coverPhotos = fetchCoverPhotos(
                page.getContent().stream().map(Property::getId).toList()
            );

        return PageResponse.from(page.map(p -> toSummaryResponse(p, coverPhotos.get(p.getId()))));

    }

    @Override
    public PropertyDetailResponse getProperty (Long propertyId) {

        Property property = propertyRepository.findByIdWithDetails(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Property", "id", propertyId)
            );

        property.setViewsCount(property.getViewsCount() + 1);
        propertyRepository.save(property);

        List<PropertyMedia> media = mediaRepository
                .findByPropertyIdOrderByDisplayOrderAsc(propertyId);

        return toDetailResponse(property, media);

    }

    @Override
    @Transactional
    public PropertyDetailResponse createProperty (PropertyRequest request) {

        Agent agent = getCurrentAgent();
        verifyAgentIsActive(agent);

        Province province = provinceRepository.findById(request.getProvinceId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Province", "id", request.getProvinceId()));
 
        Property property = buildPropertyFromRequest(request, agent, province);
        Property saved = propertyRepository.save(property);

        if (request.getOwner() != null) {

            PropertyOwner owner = new PropertyOwner();

            owner.setProperty(saved);
            owner.setOwnerName(request.getOwner().getOwnerName());
            owner.setPhone(request.getOwner().getPhone());
            owner.setEmail(request.getOwner().getEmail());
            owner.setNotes(request.getOwner().getNotes());

            ownerRepository.save(owner);

        }

        matchService.calculateMatchesForProperty(saved.getId());
 
        log.info("Property created: propertyId={}, agentId={}", saved.getId(), agent.getId());
        return toDetailResponse(saved, List.of());

    }

    @Override
    @Transactional
    public PropertyDetailResponse updateProperty (Long propertyId, PropertyRequest request) {

        Agent agent = getCurrentAgent();
        Property property = getOwnedProperty(propertyId, agent.getId());
 
        Province province = provinceRepository.findById(request.getProvinceId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Province", "id", request.getProvinceId())
                );

        property.setTitle(request.getTitle());
        property.setDescription(request.getDescription());
        property.setPropertyType(request.getPropertyType());
        property.setListingType(request.getListingType());
        property.setProvince(province);
        property.setDistrict(request.getDistrict());
        property.setCommune(request.getCommune());
        property.setVillage(request.getVillage());
        property.setStreet(request.getStreet());
        property.setGoogleMapUrl(request.getGoogleMapUrl());
        property.setLandSize(request.getLandSize());
        property.setFloorSize(request.getFloorSize());
        property.setBedrooms(request.getBedrooms());
        property.setBathrooms(request.getBathrooms());
        property.setFloors(request.getFloors());
        property.setParkingSpaces(request.getParkingSpaces());
        property.setPrice(request.getPrice());
        property.setCurrency(request.getCurrency() != null ? request.getCurrency() : "USD");
        property.setCommissionRate(request.getCommissionRate());
        property.setExpiresAt(request.getExpiresAt());

        if (request.getOwner() != null) {

            PropertyOwner owner = ownerRepository.findByPropertyId(propertyId)
                    .orElse(new PropertyOwner());

            owner.setProperty(property);
            owner.setOwnerName(request.getOwner().getOwnerName());
            owner.setPhone(request.getOwner().getPhone());
            owner.setEmail(request.getOwner().getEmail());
            owner.setNotes(request.getOwner().getNotes());

            ownerRepository.save(owner);

        }

        Property saved = propertyRepository.save(property);
        List<PropertyMedia> media = mediaRepository
                .findByPropertyIdOrderByDisplayOrderAsc(saved.getId());
 
        log.info("Property updated: propertyId={}", saved.getId());
        return toDetailResponse(saved, media);

    }

    @Override
    @Transactional
    public PropertyDetailResponse updateStatus(Long propertyId, PropertyStatusRequest request) {
        Agent agent = getCurrentAgent();
        Property property = getOwnedProperty(propertyId, agent.getId());
        property.setStatus(request.getStatus());
        Property saved = propertyRepository.save(property);
        return toDetailResponse(saved, mediaRepository.findByPropertyIdOrderByDisplayOrderAsc(propertyId));
    }

    @Override
    @Transactional
    public void deleteProperty(Long propertyId) {

        Agent agent = getCurrentAgent();
        Property property = getOwnedProperty(propertyId, agent.getId());

        property.softDelete();
        propertyRepository.save(property);

        log.info("Property soft-deleted: propertyId={}, agentId={}", propertyId, agent.getId());

    }

    @Override
    public PageResponse<PropertySummaryResponse> getMyProperties(Pageable pageable) {

        Agent agent = getCurrentAgent();
        Page<Property> page = propertyRepository.findByAgentId(agent.getId(), pageable);
        Map<Long, String> coverPhotos = fetchCoverPhotos(
                page.getContent().stream().map(Property::getId).toList());

        return PageResponse.from(page.map(p -> toSummaryResponse(p, coverPhotos.get(p.getId()))));

    }

    @Override
    public PropertyOwnerResponse getPropertyOwner(Long propertyId) {

        Agent agent = getCurrentAgent();
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Property", "id", propertyId)
                );

        if (!property.getAgent().getId().equals(agent.getId())) {

            throw new ResourceNotFoundException("Property", "id", propertyId);
          
        }

        return ownerRepository.findByPropertyId(propertyId)
                .map(o -> PropertyOwnerResponse.builder()
                        .id(o.getId())
                        .ownerName(o.getOwnerName())
                        .phone(o.getPhone())
                        .email(o.getEmail())
                        .notes(o.getNotes())
                        .build())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Owner information not found for this property")
                );

    }

    @Override
    @Transactional
    public PropertyMediaResponse uploadMedia(Long propertyId, MultipartFile file, MediaType mediaType) {

        Agent agent = getCurrentAgent();
        Property property = getOwnedProperty(propertyId, agent.getId());
 
        String fileUrl = fileStorageService.storePropertyMedia(file, mediaType);
        long existingCount = mediaRepository.countByPropertyId(propertyId);

        PropertyMedia media = new PropertyMedia();

        media.setProperty(property);
        media.setMediaType(mediaType);
        media.setFileUrl(fileUrl);
        media.setDisplayOrder((int) existingCount);
        media.setIsCover(existingCount == 0 && mediaType == MediaType.PHOTO);

        PropertyMedia saved = mediaRepository.save(media);
        log.info("Media uploaded: propertyId={}, mediaId={}", propertyId, saved.getId());

        return toMediaResponse(saved);

    }

    @Override
    @Transactional
    public void setCoverPhoto (Long propertyId, Long mediaId) {

        Agent agent = getCurrentAgent();
        getOwnedProperty(propertyId, agent.getId());
 
        PropertyMedia media = mediaRepository.findById(mediaId)
                .orElseThrow(() -> new ResourceNotFoundException("Media", "id", mediaId));
 
        if (!media.getProperty().getId().equals(propertyId)) {

            throw new ResourceNotFoundException("Media", "id", mediaId);

        }

        if (media.getMediaType() != MediaType.PHOTO) {

            throw new BadRequestException("Only photos can be set as the cover image.");

        }

        mediaRepository.clearCoverPhotoByPropertyId(propertyId);
        media.setIsCover(true);
        mediaRepository.save(media);

    }

    @Override
    @Transactional
    public void deleteMedia (Long propertyId, Long mediaId) {

        Agent agent = getCurrentAgent();
        getOwnedProperty(propertyId, agent.getId());
 
        PropertyMedia media = mediaRepository.findById(mediaId)
                .orElseThrow(() -> new ResourceNotFoundException("Media", "id", mediaId));
 
        if (!media.getProperty().getId().equals(propertyId)) {

            throw new ResourceNotFoundException("Media", "id", mediaId);

        }
 
        fileStorageService.delete(media.getFileUrl());
        mediaRepository.delete(media);
        log.info("Media deleted: propertyId={}, mediaId={}", propertyId, mediaId);

    }

    private Agent getCurrentAgent () {

        Long userId = SecurityUtils.getCurrentUserId();

        return agentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent profile not found"));

    }

    private void verifyAgentIsActive (Agent agent) {

        if (agent.getStatus() != AgentStatus.ACTIVE) {

            throw new BadRequestException(
                    "Only ACTIVE agents can manage property listings. " +
                    "Your account status is: " + agent.getStatus().getDisplayName());

        }

    }

    private Property getOwnedProperty (Long propertyId, Long agentId) {
        
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Property", "id", propertyId));
 
        if (!property.getAgent().getId().equals(agentId)) {

            throw new ResourceNotFoundException("Property", "id", propertyId);

        }

        return property;

    }

    private Property buildPropertyFromRequest (PropertyRequest req, Agent agent, Province province) {

        Property p = new Property();

        p.setAgent(agent);
        p.setProvince(province);
        p.setTitle(req.getTitle());
        p.setDescription(req.getDescription());
        p.setPropertyType(req.getPropertyType());
        p.setListingType(req.getListingType());
        p.setDistrict(req.getDistrict());
        p.setCommune(req.getCommune());
        p.setVillage(req.getVillage());
        p.setStreet(req.getStreet());
        p.setGoogleMapUrl(req.getGoogleMapUrl());
        p.setLandSize(req.getLandSize());
        p.setFloorSize(req.getFloorSize());
        p.setBedrooms(req.getBedrooms());
        p.setBathrooms(req.getBathrooms());
        p.setFloors(req.getFloors());
        p.setParkingSpaces(req.getParkingSpaces());
        p.setPrice(req.getPrice());
        p.setCurrency(req.getCurrency() != null ? req.getCurrency() : "USD");
        p.setCommissionRate(req.getCommissionRate());
        p.setStatus(PropertyStatus.ACTIVE);
        p.setViewsCount(0);
        p.setExpiresAt(req.getExpiresAt());

        return p;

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

    private Pageable buildPageable (int page, int size, String sortBy, String sortDir) {

        String safeSortBy = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "createdAt";
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir)
                ? Sort.Direction.ASC : Sort.Direction.DESC;

        return PageRequest.of(page, size, Sort.by(direction, safeSortBy));
    }
    
    private PropertySummaryResponse toSummaryResponse (Property p, String coverPhotoUrl) {

        return PropertySummaryResponse.builder()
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
                .agent(toAgentSummary(p.getAgent()))
                .build();

    }

    private PropertyDetailResponse toDetailResponse (Property p, List<PropertyMedia> media) {

        return PropertyDetailResponse.builder()
                .id(p.getId())
                .title(p.getTitle())
                .description(p.getDescription())
                .propertyType(p.getPropertyType())
                .propertyTypeDisplay(p.getPropertyType().getDisplayName())
                .listingType(p.getListingType())
                .listingTypeDisplay(p.getListingType().getDisplayName())
                .provinceName(p.getProvince() != null ? p.getProvince().getName() : null)
                .district(p.getDistrict())
                .commune(p.getCommune())
                .village(p.getVillage())
                .street(p.getStreet())
                .googleMapUrl(p.getGoogleMapUrl())
                .landSize(p.getLandSize())
                .floorSize(p.getFloorSize())
                .bedrooms(p.getBedrooms())
                .bathrooms(p.getBathrooms())
                .floors(p.getFloors())
                .parkingSpaces(p.getParkingSpaces())
                .price(p.getPrice())
                .currency(p.getCurrency())
                .commissionRate(p.getCommissionRate())
                .status(p.getStatus())
                .statusDisplay(p.getStatus().getDisplayName())
                .viewsCount(p.getViewsCount())
                .expiresAt(p.getExpiresAt())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .agent(toAgentSummary(p.getAgent()))
                .media(media.stream().map(this::toMediaResponse).toList())
                .build();

    }

    private AgentSummaryResponse toAgentSummary (Agent a) {

        if (a == null) return null;

        return AgentSummaryResponse.builder()
                .id(a.getId())
                .fullName(a.getFullName())
                .phone(a.getPhone())
                .profilePhotoUrl(a.getProfilePhotoUrl())
                .status(a.getStatus())
                .provinceName(a.getProvince() != null ? a.getProvince().getName() : null)
                .build();

    }

    private PropertyMediaResponse toMediaResponse (PropertyMedia m) {

        return PropertyMediaResponse.builder()
                .id(m.getId())
                .mediaType(m.getMediaType())
                .mediaTypeDisplay(m.getMediaType().getDisplayName())
                .fileUrl(m.getFileUrl())
                .displayOrder(m.getDisplayOrder())
                .isCover(m.getIsCover())
                .build();

    }

}
