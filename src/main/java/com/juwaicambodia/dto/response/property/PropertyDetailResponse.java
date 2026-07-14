package com.juwaicambodia.dto.response.property;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.juwaicambodia.dto.response.agent.AgentSummaryResponse;
import com.juwaicambodia.enums.ListingType;
import com.juwaicambodia.enums.PropertyStatus;
import com.juwaicambodia.enums.PropertyType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PropertyDetailResponse {

    private Long id;
    private String title;
    private String description;
    private PropertyType propertyType;
    private String propertyTypeDisplay;
    private ListingType listingType;
    private String listingTypeDisplay;
    private String provinceName;
    private String district;
    private String commune;
    private String village;
    private String street;
    private String googleMapUrl;
    private BigDecimal landSize;
    private BigDecimal floorSize;
    private Integer bedrooms;
    private Integer bathrooms;
    private Integer floors;
    private Integer parkingSpaces;
    private BigDecimal price;
    private String currency;
    private BigDecimal commissionRate;
    private PropertyStatus status;
    private String statusDisplay;
    private Integer viewsCount;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
 
    /** Agent who manages this listing. */
    private AgentSummaryResponse agent;
 
    /** All media files ordered by displayOrder. */
    private List<PropertyMediaResponse> media;
    
}
