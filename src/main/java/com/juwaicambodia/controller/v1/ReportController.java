package com.juwaicambodia.controller.v1;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.juwaicambodia.dto.response.common.ApiResponse;
import com.juwaicambodia.dto.response.report.AgentDashboardResponse;
import com.juwaicambodia.dto.response.report.ManagementReportResponse;
import com.juwaicambodia.service.ReportService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<AgentDashboardResponse>> getAgentDashboard() {

        return ResponseEntity.ok(ApiResponse.ok(reportService.getAgentDashboard()));

    }

    @GetMapping("/management")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER')")
    public ResponseEntity<ApiResponse<ManagementReportResponse>> getManagementReport() {

        return ResponseEntity.ok(ApiResponse.ok(reportService.getManagementReport()));
        
    }
    
}
