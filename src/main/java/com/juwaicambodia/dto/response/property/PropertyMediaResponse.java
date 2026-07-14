package com.juwaicambodia.dto.response.property;

import com.juwaicambodia.enums.MediaType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PropertyMediaResponse {

    private Long id;
    private MediaType mediaType;
    private String mediaTypeDisplay;
    private String fileUrl;
    private Integer displayOrder;
    private Boolean isCover;
    
}
