package com.juwaicambodia.dto.response.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentDashboardResponse {

    private long totalListings;
    private long activeListings;
    private long soldListings;
    private long rentedListings;
    private long totalInquiries;
    private long newInquiries;
    private long unreadMatches;
    private long unreadNotifications;
    
}
