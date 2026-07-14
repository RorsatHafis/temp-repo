package com.juwaicambodia.service;

import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import com.juwaicambodia.dto.request.agent.AgentProfileUpdateRequest;
import com.juwaicambodia.dto.request.agent.AgentStatusRequest;
import com.juwaicambodia.dto.request.agent.AgentBranchRequest;
import com.juwaicambodia.dto.response.agent.AgentDocumentResponse;
import com.juwaicambodia.dto.response.agent.AgentResponse;
import com.juwaicambodia.dto.response.common.PageResponse;
import com.juwaicambodia.enums.AgentStatus;
import com.juwaicambodia.enums.DocumentType;

public interface AgentService {
    
    AgentResponse getMyProfile ();

    AgentResponse updateMyProfile (AgentProfileUpdateRequest request);

    PageResponse<AgentResponse> getAllAgents (AgentStatus status, Pageable pageable);

    AgentResponse getAgent(Long agentId);

    AgentResponse updateAgentStatus(Long agentId, AgentStatusRequest request);

    AgentResponse assignBranch(Long agentId, AgentBranchRequest request);

    AgentDocumentResponse uploadDocument(MultipartFile file, DocumentType docType);

}
