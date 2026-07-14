package com.juwaicambodia.controller.v1;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.juwaicambodia.dto.request.property.PropertyFilterRequest;
import com.juwaicambodia.dto.request.property.PropertyRequest;
import com.juwaicambodia.dto.request.property.PropertyStatusRequest;
import com.juwaicambodia.dto.request.inquiry.InquiryRequest;
import com.juwaicambodia.dto.response.common.ApiResponse;
import com.juwaicambodia.dto.response.common.PageResponse;
import com.juwaicambodia.dto.response.property.PropertyDetailResponse;
import com.juwaicambodia.dto.response.property.PropertyMediaResponse;
import com.juwaicambodia.dto.response.property.PropertyOwnerResponse;
import com.juwaicambodia.dto.response.property.PropertySummaryResponse;
import com.juwaicambodia.enums.MediaType;
import com.juwaicambodia.service.PropertyService;
import com.juwaicambodia.service.InquiryService;
import com.juwaicambodia.dto.response.inquiry.InquiryResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/properties")
@RequiredArgsConstructor
public class PropertyController {

    private final PropertyService propertyService;
    private final InquiryService inquiryService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<PropertySummaryResponse>>> searchProperties(
            @Valid @ModelAttribute PropertyFilterRequest filter) {

        return ResponseEntity.ok(ApiResponse.ok(propertyService.searchProperties(filter)));

    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PropertyDetailResponse>> getProperty(@PathVariable Long id) {

        return ResponseEntity.ok(ApiResponse.ok(propertyService.getProperty(id)));

    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<PageResponse<PropertySummaryResponse>>> getMyProperties(
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {

        return ResponseEntity.ok(ApiResponse.ok(propertyService.getMyProperties(pageable)));

    }
 
    @PostMapping
    public ResponseEntity<ApiResponse<PropertyDetailResponse>> createProperty(
            @Valid @RequestBody PropertyRequest request) {

        PropertyDetailResponse response = propertyService.createProperty(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Property listed successfully.", response));

    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PropertyDetailResponse>> updateProperty(
            @PathVariable Long id,
            @Valid @RequestBody PropertyRequest request) {

        return ResponseEntity.ok(ApiResponse.ok(
                propertyService.updateProperty(id, request), "Property updated successfully."));

    }

    @PostMapping("/{id}/inquiries")
    public ResponseEntity<ApiResponse<InquiryResponse>> createPublicInquiry(
            @PathVariable Long id, @Valid @RequestBody InquiryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(
                "Inquiry sent to the listing agent.", inquiryService.createPublicInquiry(id, request)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<PropertyDetailResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody PropertyStatusRequest request) {

        return ResponseEntity.ok(ApiResponse.ok(
                propertyService.updateStatus(id, request), "Listing status updated."));
    }
 
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProperty(@PathVariable Long id) {

        propertyService.deleteProperty(id);

        return ResponseEntity.ok(ApiResponse.message("Property removed successfully."));

    }

    @GetMapping("/{id}/owner")
    public ResponseEntity<ApiResponse<PropertyOwnerResponse>> getPropertyOwner(@PathVariable Long id) {

        return ResponseEntity.ok(ApiResponse.ok(propertyService.getPropertyOwner(id)));

    }

    @PostMapping("/{id}/media")
    public ResponseEntity<ApiResponse<PropertyMediaResponse>> uploadMedia(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @RequestParam("mediaType") MediaType mediaType) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Media uploaded successfully.",
                        propertyService.uploadMedia(id, file, mediaType)));
                        
    }
 
    @PatchMapping("/{id}/media/{mediaId}/cover")
    public ResponseEntity<ApiResponse<Void>> setCoverPhoto(
            @PathVariable Long id,
            @PathVariable Long mediaId) {

        propertyService.setCoverPhoto(id, mediaId);

        return ResponseEntity.ok(ApiResponse.message("Cover photo updated."));

    }
 
    @DeleteMapping("/{id}/media/{mediaId}")
    public ResponseEntity<ApiResponse<Void>> deleteMedia(
            @PathVariable Long id,
            @PathVariable Long mediaId) {

        propertyService.deleteMedia(id, mediaId);

        return ResponseEntity.ok(ApiResponse.message("Media deleted successfully."));
        
    }
    
}
