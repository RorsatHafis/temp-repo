package com.juwaicambodia.controller.v1;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.juwaicambodia.dto.request.agent.AgentProfileUpdateRequest;
import com.juwaicambodia.dto.request.agent.AgentStatusRequest;
import com.juwaicambodia.dto.request.agent.AgentBranchRequest;
import com.juwaicambodia.dto.response.agent.AgentDocumentResponse;
import com.juwaicambodia.dto.response.agent.AgentResponse;
import com.juwaicambodia.dto.response.common.ApiResponse;
import com.juwaicambodia.dto.response.common.PageResponse;
import com.juwaicambodia.enums.AgentStatus;
import com.juwaicambodia.enums.DocumentType;
import com.juwaicambodia.service.AgentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/agents")
@RequiredArgsConstructor
public class Agentcontroller {

    private final AgentService agentService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<AgentResponse>> getMyProfile() {

        return ResponseEntity.ok(ApiResponse.ok(agentService.getMyProfile()));

    }
 
    @PutMapping("/me")
    public ResponseEntity<ApiResponse<AgentResponse>> updateMyProfile(
            @Valid @RequestBody AgentProfileUpdateRequest request) {

        return ResponseEntity.ok(ApiResponse.ok(agentService.updateMyProfile(request),
                "Profile updated successfully."));

    }

    @PostMapping("/me/documents")
    public ResponseEntity<ApiResponse<AgentDocumentResponse>> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam("docType") DocumentType docType) {

        return ResponseEntity.ok(ApiResponse.ok(
                agentService.uploadDocument(file, docType),
                "Document uploaded successfully."));

    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER')")
    public ResponseEntity<ApiResponse<PageResponse<AgentResponse>>> getAllAgents(
            @RequestParam(required = false) AgentStatus status,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {

        return ResponseEntity.ok(ApiResponse.ok(agentService.getAllAgents(status, pageable)));

    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER')")
    public ResponseEntity<ApiResponse<AgentResponse>> getAgent(@PathVariable Long id) {

        return ResponseEntity.ok(ApiResponse.ok(agentService.getAgent(id)));

    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER')")
    public ResponseEntity<ApiResponse<AgentResponse>> updateAgentStatus(
            @PathVariable Long id,
            @Valid @RequestBody AgentStatusRequest request) {

        return ResponseEntity.ok(ApiResponse.ok(
                agentService.updateAgentStatus(id, request),
                "Agent status updated to " + request.getStatus().getDisplayName()));
                
    }

    @PatchMapping("/{id}/branch")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AgentResponse>> assignBranch(
            @PathVariable Long id, @Valid @RequestBody AgentBranchRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(agentService.assignBranch(id, request), "Agent branch assigned."));
    }
    
}
