package com.juwaicambodia.dto.response.match;

import java.time.LocalDateTime;

import com.juwaicambodia.dto.response.property.PropertySummaryResponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchResponse {

    private Long id;
    private Integer matchScore;
    private Boolean isViewed;
    private LocalDateTime createdAt;
    private PropertySummaryResponse property;
    
}
