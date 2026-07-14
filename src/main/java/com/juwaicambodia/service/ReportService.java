package com.juwaicambodia.service;

import com.juwaicambodia.dto.response.report.AgentDashboardResponse;
import com.juwaicambodia.dto.response.report.ManagementReportResponse;

public interface ReportService {
    
    AgentDashboardResponse getAgentDashboard();

    /** Platform-wide statistics for ADMIN and BRANCH_MANAGER. */
    ManagementReportResponse getManagementReport();

}
