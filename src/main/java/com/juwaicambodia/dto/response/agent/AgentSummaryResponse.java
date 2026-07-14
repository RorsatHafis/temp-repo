package com.juwaicambodia.dto.response.agent;

import com.juwaicambodia.enums.AgentStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentSummaryResponse {

    private Long id;
    private String fullName;
    private String phone;
    private String profilePhotoUrl;
    private AgentStatus status;
    private String provinceName;
    
}
