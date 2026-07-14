package com.juwaicambodia.dto.response.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ManagementReportResponse {

    private long totalAgents;
    private long activeAgents;
    private long pendingAgents;
    private long suspendedAgents;
    private long expiredAgents;
 
    private long totalListings;
    private long activeListings;
    private long soldListings;
 
    private long totalInquiries;
    private long activeInquiries;
    
}
