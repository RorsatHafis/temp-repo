package com.juwaicambodia.service;

import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import com.juwaicambodia.dto.request.property.PropertyFilterRequest;
import com.juwaicambodia.dto.request.property.PropertyRequest;
import com.juwaicambodia.dto.request.property.PropertyStatusRequest;
import com.juwaicambodia.dto.response.common.PageResponse;
import com.juwaicambodia.dto.response.property.PropertyDetailResponse;
import com.juwaicambodia.dto.response.property.PropertyMediaResponse;
import com.juwaicambodia.dto.response.property.PropertyOwnerResponse;
import com.juwaicambodia.dto.response.property.PropertySummaryResponse;
import com.juwaicambodia.enums.MediaType;

public interface PropertyService {

    PageResponse<PropertySummaryResponse> searchProperties(PropertyFilterRequest filter);

    PropertyDetailResponse getProperty(Long propertyId);

    PropertyDetailResponse createProperty(PropertyRequest request);

    PropertyDetailResponse updateProperty(Long propertyId, PropertyRequest request);

    PropertyDetailResponse updateStatus(Long propertyId, PropertyStatusRequest request);

    void deleteProperty(Long propertyId);

    PageResponse<PropertySummaryResponse> getMyProperties(Pageable pageable);

    PropertyOwnerResponse getPropertyOwner(Long propertyId);

    PropertyMediaResponse uploadMedia(Long propertyId, MultipartFile file, MediaType mediaType);

    void setCoverPhoto(Long propertyId, Long mediaId);

    void deleteMedia(Long propertyId, Long mediaId);
    
}
