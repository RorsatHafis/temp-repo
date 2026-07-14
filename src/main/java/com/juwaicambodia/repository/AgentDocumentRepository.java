package com.juwaicambodia.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.juwaicambodia.entity.AgentDocument;
import com.juwaicambodia.enums.DocumentType;

public interface AgentDocumentRepository extends JpaRepository<AgentDocument, Long> {

    List<AgentDocument> findByAgentId(Long agentId);

    Optional<AgentDocument> findByAgentIdAndDocType(Long agentId, DocumentType docType);

    boolean existsByAgentIdAndDocType(Long agentId, DocumentType docType);

    void deleteByAgentId(Long agentId);
    
}
