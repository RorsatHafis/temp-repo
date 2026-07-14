package com.juwaicambodia.dto.request.property;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.juwaicambodia.enums.ListingType;
import com.juwaicambodia.enums.PropertyType;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PropertyRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;
 
    private String description;
 
    @NotNull(message = "Property type is required")
    private PropertyType propertyType;
 
    @NotNull(message = "Listing type is required")
    private ListingType listingType;
 
    @NotNull(message = "Province is required")
    @Positive(message = "Province ID must be a positive number")
    private Long provinceId;
 
    @Size(max = 100, message = "District must not exceed 100 characters")
    private String district;
 
    @Size(max = 100, message = "Commune must not exceed 100 characters")
    private String commune;

    @Size(max = 100, message = "Village must not exceed 100 characters")
    private String village;
 
    @Size(max = 255, message = "Street must not exceed 255 characters")
    private String street;

    @Size(max = 500, message = "Google map URL must not exceed 500 characters")
    private String googleMapUrl;
 
    @DecimalMin(value = "0.01", message = "Land size must be greater than 0")
    @Digits(integer = 8, fraction = 2, message = "Land size format is invalid")
    private BigDecimal landSize;
 
    @DecimalMin(value = "0.01", message = "Floor size must be greater than 0")
    @Digits(integer = 8, fraction = 2, message = "Floor size format is invalid")
    private BigDecimal floorSize;
 
    @Min(value = 0, message = "Bedrooms cannot be negative")
    @Max(value = 100, message = "Bedrooms value is unrealistic")
    private Integer bedrooms;
 
    @Min(value = 0, message = "Bathrooms cannot be negative")
    @Max(value = 100, message = "Bathrooms value is unrealistic")
    private Integer bathrooms;
 
    @Min(value = 1, message = "Floors must be at least 1")
    @Max(value = 200, message = "Floors value is unrealistic")
    private Integer floors;

    @Min(value = 0, message = "Parking spaces cannot be negative")
    @Max(value = 1000, message = "Parking spaces value is unrealistic")
    private Integer parkingSpaces;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    @Digits(integer = 13, fraction = 2, message = "Price format is invalid (max 13 digits, 2 decimal places)")
    private BigDecimal price;

    @DecimalMin(value = "0", message = "Commission rate cannot be negative")
    @Digits(integer = 3, fraction = 2, message = "Commission rate format is invalid")
    private BigDecimal commissionRate;

    @Size(max = 5, message = "Currency code must not exceed 5 characters")
    private String currency = "USD";

    @FutureOrPresent(message = "Expiry date must be today or in the future")
    private LocalDateTime expiresAt;

    @Valid
    private PropertyOwnerRequest owner;
    
}
