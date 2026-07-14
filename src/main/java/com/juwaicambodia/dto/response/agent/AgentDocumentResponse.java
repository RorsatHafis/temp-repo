package com.juwaicambodia.dto.response.agent;

import java.time.LocalDateTime;

import com.juwaicambodia.enums.DocumentType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentDocumentResponse {

    private Long id;
    private DocumentType docType;
    private String docTypeDisplay;
    private String fileUrl;
    private LocalDateTime uploadedAt;
    
}
