package com.juwaicambodia.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AgentStatus {

    PENDING("Pending Approval"),
    ACTIVE("Active"),
    SUSPENDED("Suspended"),
    EXPIRED("Expired");
 
    private final String displayName;
    
}
