package com.juwaicambodia.dto.response.property;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PropertyOwnerResponse {

    private Long id;
    private String ownerName;
    private String phone;
    private String email;
    private String notes;
    
}
