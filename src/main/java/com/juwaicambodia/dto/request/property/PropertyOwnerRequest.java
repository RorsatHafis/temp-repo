package com.juwaicambodia.dto.request.property;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PropertyOwnerRequest {

    @NotBlank(message = "Owner name is required")
    @Size(max = 255, message = "Owner name must not exceed 255 characters")
    private String ownerName;
 
    @Size(max = 20, message = "Phone must not exceed 20 characters")
    private String phone;
 
    @Email(message = "Owner email must be a valid email address")
    @Size(max = 255, message = "Owner email must not exceed 255 characters")
    private String email;
 
    @Size(max = 1000, message = "Notes must not exceed 1000 characters")
    private String notes;
    
}
