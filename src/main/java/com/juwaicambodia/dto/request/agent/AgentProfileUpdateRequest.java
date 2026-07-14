package com.juwaicambodia.dto.request.agent;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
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
public class AgentProfileUpdateRequest {

    @NotBlank(message = "Full name is required")
    @Size(max = 255, message = "Full name must not exceed 255 characters")
    private String fullName;
 
    @Size(max = 10, message = "Gender must not exceed 10 characters")
    private String gender;
 
    @Past(message = "Date of birth must be a past date")
    private LocalDate dateOfBirth;
 
    @NotBlank(message = "Phone number is required")
    @Pattern(
            regexp = "^(\\+855|0)[0-9\\s\\-]{7,12}$",
            message = "Phone number must be a valid Cambodian mobile number"
    )
    private String phone;
 
    @Positive(message = "Province ID must be a positive number")
    private Long provinceId;
 
    @Size(max = 100, message = "District must not exceed 100 characters")
    private String district;
 
    @Size(max = 2000, message = "Bio must not exceed 2000 characters")
    private String bio;
    
}
