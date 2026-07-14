package com.juwaicambodia.dto.response.property;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.juwaicambodia.dto.response.agent.AgentSummaryResponse;
import com.juwaicambodia.enums.ListingType;
import com.juwaicambodia.enums.PropertyStatus;
import com.juwaicambodia.enums.PropertyType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertySummaryResponse {

    private Long id;
    private String title;
    private PropertyType propertyType;
    private String propertyTypeDisplay;
    private ListingType listingType;
    private String listingTypeDisplay;
    private String provinceName;
    private String district;
    private Integer bedrooms;
    private BigDecimal price;
    private String currency;
    private PropertyStatus status;
    private String statusDisplay;
    private String coverPhotoUrl;
    private Integer viewsCount;
    private LocalDateTime createdAt;
 
    /** The agent who listed this property — for contact display. */
    private AgentSummaryResponse agent;
    
}
