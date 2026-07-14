package com.juwaicambodia.dto.request.inquiry;

import java.math.BigDecimal;

import com.juwaicambodia.enums.ListingType;
import com.juwaicambodia.enums.PropertyType;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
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
public class InquiryRequest {

    @NotBlank(message = "Customer name is required")
    @Size(max = 255, message = "Customer name must not exceed 255 characters")
    private String customerName;
 
    @NotBlank(message = "Customer phone is required")
    @Pattern(
            regexp = "^(\\+855|0)[0-9\\s\\-]{7,12}$",
            message = "Customer phone must be a valid Cambodian mobile number"
    )
    private String customerPhone;
 
    @Email(message = "Customer email must be a valid email address")
    @Size(max = 255, message = "Customer email must not exceed 255 characters")
    private String customerEmail;

    /** What type of property the buyer wants. Null = any type. */
    private PropertyType propertyType;
 
    /** Sale or rent. Null = either. */
    private ListingType listingType;

    @Positive(message = "Province ID must be a positive number")
    private Long provinceId;
 
    @Size(max = 100, message = "Preferred district must not exceed 100 characters")
    private String preferredDistrict;
 
    @DecimalMin(value = "0", message = "Minimum budget cannot be negative")
    @Digits(integer = 13, fraction = 2, message = "Minimum budget format is invalid")
    private BigDecimal minBudget;
 
    @DecimalMin(value = "0", message = "Maximum budget cannot be negative")
    @Digits(integer = 13, fraction = 2, message = "Maximum budget format is invalid")
    private BigDecimal maxBudget;
 
    @DecimalMin(value = "0.01", message = "Minimum size must be greater than 0")
    @Digits(integer = 8, fraction = 2, message = "Minimum size format is invalid")
    private BigDecimal minSize;
 
    @Min(value = 0, message = "Minimum bedrooms cannot be negative")
    @Max(value = 50, message = "Minimum bedrooms value is unrealistic")
    private Integer minBedrooms;
 
    @Size(max = 2000, message = "Notes must not exceed 2000 characters")
    private String notes;
    
}
