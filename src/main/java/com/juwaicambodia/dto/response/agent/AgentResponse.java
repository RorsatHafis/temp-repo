package com.juwaicambodia.dto.response.agent;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.juwaicambodia.enums.AgentStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentResponse {

    private Long id;
    private String email;         // from the linked User entity
    private String fullName;
    private String gender;
    private LocalDate dateOfBirth;
    private String phone;
    private Long provinceId;
    private String provinceName;  // from linked Province entity
    private String district;
    private Long branchId;
    private String branchName;
    private String bio;
    private String profilePhotoUrl;
    private LocalDate joiningDate;
    private LocalDate expiryDate;
    private AgentStatus status;
    private String statusDisplay; // from AgentStatus.getDisplayName()
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
 
    /** All documents submitted by this agent. */
    private List<AgentDocumentResponse> documents;
    
}
