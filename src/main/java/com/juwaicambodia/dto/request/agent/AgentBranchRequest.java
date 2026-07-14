package com.juwaicambodia.dto.request.agent;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class AgentBranchRequest {
    @NotNull @Positive private Long branchId;
}
