package com.juwaicambodia.dto.response.inquiry;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.juwaicambodia.enums.InquiryStatus;
import com.juwaicambodia.enums.ListingType;
import com.juwaicambodia.enums.PropertyType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InquiryResponse {

    private Long id;
    private String customerName;
    private String customerPhone;
    private String customerEmail;
    private PropertyType propertyType;
    private String propertyTypeDisplay;
    private ListingType listingType;
    private String listingTypeDisplay;
    private Long provinceId;
    private String provinceName;
    private String preferredDistrict;
    private BigDecimal minBudget;
    private BigDecimal maxBudget;
    private BigDecimal minSize;
    private Integer minBedrooms;
    private String notes;
    private InquiryStatus status;
    private String statusDisplay;
 
    /** How many follow-up notes exist for this inquiry. */
    private long followUpCount;
 
    /** Total matches found by the algorithm. */
    private long matchCount;
 
    /** Matches not yet viewed by the agent. */
    private long unreadMatchCount;
 
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
}
