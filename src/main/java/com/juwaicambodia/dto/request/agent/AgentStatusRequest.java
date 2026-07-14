package com.juwaicambodia.dto.request.agent;

import com.juwaicambodia.enums.AgentStatus;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentStatusRequest {

    @NotNull(message = "Status is required")
    private AgentStatus status;
 
    @Size(max = 500, message = "Reason must not exceed 500 characters")
    private String reason;
    
}
