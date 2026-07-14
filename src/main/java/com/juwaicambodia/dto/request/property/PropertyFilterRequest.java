package com.juwaicambodia.dto.request.property;

import java.math.BigDecimal;

import com.juwaicambodia.enums.ListingType;
import com.juwaicambodia.enums.PropertyType;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PropertyFilterRequest {

    @Positive(message = "Province ID must be a positive number")
    private Long provinceId;
 
    private PropertyType propertyType;
 
    private ListingType listingType;

    private String district;
 
    @DecimalMin(value = "0", message = "Minimum price cannot be negative")
    private BigDecimal minPrice;
 
    @DecimalMin(value = "0", message = "Maximum price cannot be negative")
    private BigDecimal maxPrice;
 
    @Min(value = 0, message = "Minimum bedrooms cannot be negative")
    @Max(value = 50, message = "Minimum bedrooms filter is unrealistic")
    private Integer minBedrooms;

    @DecimalMin(value = "0", message = "Minimum land size cannot be negative")
    private BigDecimal minLandSize;

    @Min(value = 0, message = "Page number cannot be negative")
    private int page = 0;
 
    @Min(value = 1, message = "Page size must be at least 1")
    @Max(value = 100, message = "Page size cannot exceed 100")
    private int size = 20;

    private String sortBy = "createdAt";

    private String sortDirection = "desc";
    
}
