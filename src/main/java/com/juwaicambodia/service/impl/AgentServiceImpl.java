package com.juwaicambodia.service.impl;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.juwaicambodia.dto.request.agent.AgentProfileUpdateRequest;
import com.juwaicambodia.dto.request.agent.AgentStatusRequest;
import com.juwaicambodia.dto.request.agent.AgentBranchRequest;
import com.juwaicambodia.dto.response.agent.AgentDocumentResponse;
import com.juwaicambodia.dto.response.agent.AgentResponse;
import com.juwaicambodia.dto.response.common.PageResponse;
import com.juwaicambodia.entity.Agent;
import com.juwaicambodia.entity.AgentDocument;
import com.juwaicambodia.entity.Branch;
import com.juwaicambodia.entity.Province;
import com.juwaicambodia.entity.User;
import com.juwaicambodia.enums.AgentStatus;
import com.juwaicambodia.enums.DocumentType;
import com.juwaicambodia.enums.NotificationType;
import com.juwaicambodia.enums.Role;
import com.juwaicambodia.enums.ReferenceType;
import com.juwaicambodia.exception.BadRequestException;
import com.juwaicambodia.exception.ResourceNotFoundException;
import com.juwaicambodia.exception.UnauthorizedException;
import com.juwaicambodia.repository.AgentDocumentRepository;
import com.juwaicambodia.repository.AgentRepository;
import com.juwaicambodia.repository.BranchRepository;
import com.juwaicambodia.repository.ProvinceRepository;
import com.juwaicambodia.repository.UserRepository;
import com.juwaicambodia.service.AgentService;
import com.juwaicambodia.service.FileStorageService;
import com.juwaicambodia.service.NotificationService;
import com.juwaicambodia.util.SecurityUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AgentServiceImpl implements AgentService {

    private final AgentRepository agentRepository;
    private final AgentDocumentRepository documentRepository;
    private final ProvinceRepository provinceRepository;
    private final FileStorageService fileStorageService;
    private final NotificationService notificationService;
    private final BranchRepository branchRepository;
    private final UserRepository userRepository;

    @Override
    public AgentResponse getMyProfile() {

        Agent agent = getCurrentAgent();
        List<AgentDocument> documents = documentRepository.findByAgentId(agent.getId());

        return toResponse(agent, documents);

    }

    @Override
    @Transactional
    public AgentResponse updateMyProfile (AgentProfileUpdateRequest request) {

        Agent agent = getCurrentAgent();

        agent.setFullName(request.getFullName());
        agent.setGender(request.getGender());
        agent.setDateOfBirth(request.getDateOfBirth());
        agent.setPhone(request.getPhone());
        agent.setDistrict(request.getDistrict());
        agent.setBio(request.getBio());

        if (request.getProvinceId() != null) {

            Province province = provinceRepository.findById(request.getProvinceId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                            "Province", "id", request.getProvinceId()
                        ));

            agent.setProvince(province);

        }

        Agent saved = agentRepository.save(agent);

        List<AgentDocument> documents = documentRepository.findByAgentId(saved.getId());
        log.info("Agent profile updated: agentId={}", saved.getId());

        return toResponse(agent, documents);

    }

    @Override
    public PageResponse<AgentResponse> getAllAgents (AgentStatus status, Pageable pageable) {

        Role role = SecurityUtils.getCurrentRole();
        Page<Agent> page;
        if (role == Role.ADMIN) {
            page = status == null ? agentRepository.findAll(pageable) : agentRepository.findByStatus(status, pageable);
        } else if (role == Role.BRANCH_MANAGER) {
            Long branchId = getManagedBranch().getId();
            page = status == null ? agentRepository.findByBranchId(branchId, pageable)
                    : agentRepository.findByBranchIdAndStatus(branchId, status, pageable);
        } else {
            throw new UnauthorizedException("Only management users may view agents.");
        }

        return PageResponse.from(page.map(agent -> {
            List<AgentDocument> docs = documentRepository.findByAgentId(agent.getId());
            return toResponse(agent, docs);
        }));

    }

    @Override
    public AgentResponse getAgent (Long agentId) {

        Agent agent = agentRepository.findByIdWithDetails(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent", "id", agentId));

        ensureCanManage(agent);
        List<AgentDocument> documents = documentRepository.findByAgentId(agent.getId());

        return toResponse(agent, documents);

    }

    @Override
    @Transactional
    public AgentResponse updateAgentStatus(Long agentId, AgentStatusRequest request) {

        Agent agent = agentRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent", "id", agentId)
                );
        ensureCanManage(agent);

        if (request.getStatus() == AgentStatus.ACTIVE) {
            verifyRequiredDocuments(agentId);
        }

        AgentStatus previousStatus = agent.getStatus();
        agent.setStatus(request.getStatus());
        Agent saved = agentRepository.save(agent);

        String title = "Account Status Updated";
        String message = buildStatusMessage(request);

        notificationService.send(saved, NotificationType.APPROVAL_STATUS,
                title, message, saved.getId(), ReferenceType.PROPERTY);

        log.info("Agent status changed: agentId={}, {} → {}",
                agentId, previousStatus, request.getStatus()
            );
        
        List<AgentDocument> documents = documentRepository.findByAgentId(saved.getId());

        return toResponse(saved, documents);

    }

    @Override
    @Transactional
    public AgentResponse assignBranch(Long agentId, AgentBranchRequest request) {
        Agent agent = agentRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent", "id", agentId));
        Branch branch = branchRepository.findById(request.getBranchId())
                .orElseThrow(() -> new ResourceNotFoundException("Branch", "id", request.getBranchId()));
        if (!branch.isActive()) throw new BadRequestException("Cannot assign an agent to an inactive branch.");
        agent.setBranch(branch);
        Agent saved = agentRepository.save(agent);
        return toResponse(saved, documentRepository.findByAgentId(saved.getId()));
    }

    @Override
    @Transactional
    public AgentDocumentResponse uploadDocument(MultipartFile file, DocumentType docType) {

        Agent agent = getCurrentAgent();

        documentRepository.findByAgentIdAndDocType(agent.getId(), docType)
                .ifPresent(existing -> {
                    fileStorageService.delete(existing.getFileUrl());
                    documentRepository.delete(existing);
                });

        String fileUrl = fileStorageService.storeAgentDocument(file, agent.getId());

        AgentDocument document = new AgentDocument();

        document.setAgent(agent);
        document.setDocType(docType);
        document.setFileUrl(fileUrl);

        AgentDocument saved = documentRepository.save(document);

        log.info("Document uploaded: agentId={}, type={}", agent.getId(), docType);
        return toDocumentResponse(saved);

    }

    // ── Private helpers ───────────────────────────────────────────

    private Agent getCurrentAgent () {

        Long userId = SecurityUtils.getCurrentUserId();

        return agentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent profile not found")
        );

    }

    private String buildStatusMessage (AgentStatusRequest request) {

        String base = "Your account status has been updated to: "
                + request.getStatus().getDisplayName() + ".";

        if (request.getReason() != null && !request.getReason().isBlank()) {

            base += " Reason: " + request.getReason();

        }

        return base;
    }

    private void verifyRequiredDocuments(Long agentId) {
        List<DocumentType> required = List.of(
                DocumentType.NATIONAL_ID,
                DocumentType.APPOINTMENT_LETTER,
                DocumentType.PHOTO,
                DocumentType.EDUCATION_CERTIFICATE);
        List<String> missing = required.stream()
                .filter(type -> !documentRepository.existsByAgentIdAndDocType(agentId, type))
                .map(DocumentType::getDisplayName)
                .toList();
        if (!missing.isEmpty()) {
            throw new BadRequestException("Cannot approve agent until required documents are uploaded: "
                    + String.join(", ", missing));
        }
    }

    private void ensureCanManage(Agent agent) {
        Role role = SecurityUtils.getCurrentRole();
        if (role == Role.ADMIN) return;
        if (role == Role.BRANCH_MANAGER && agent.getBranch() != null
                && agent.getBranch().getId().equals(getManagedBranch().getId())) return;
        throw new UnauthorizedException("You may manage only agents in your branch.");
    }

    private Branch getManagedBranch() {
        User user = userRepository.findById(SecurityUtils.getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", SecurityUtils.getCurrentUserId()));
        if (user.getManagedBranch() == null) throw new BadRequestException("No branch is assigned to this Branch Manager.");
        return user.getManagedBranch();
    }

    private AgentResponse toResponse (Agent agent, List<AgentDocument> documents) {

        return AgentResponse.builder()
                .id(agent.getId())
                .email(agent.getUser() != null ? agent.getUser().getEmail() : null)
                .fullName(agent.getFullName())
                .gender(agent.getGender())
                .dateOfBirth(agent.getDateOfBirth())
                .phone(agent.getPhone())
                .provinceId(agent.getProvince() != null ? agent.getProvince().getId() : null)
                .provinceName(agent.getProvince() != null ? agent.getProvince().getName() : null)
                .district(agent.getDistrict())
                .branchId(agent.getBranch() != null ? agent.getBranch().getId() : null)
                .branchName(agent.getBranch() != null ? agent.getBranch().getName() : null)
                .bio(agent.getBio())
                .profilePhotoUrl(agent.getProfilePhotoUrl())
                .joiningDate(agent.getJoiningDate())
                .expiryDate(agent.getExpiryDate())
                .status(agent.getStatus())
                .statusDisplay(agent.getStatus().getDisplayName())
                .createdAt(agent.getCreatedAt())
                .updatedAt(agent.getUpdatedAt())
                .documents(documents.stream().map(this::toDocumentResponse).toList())
                .build();
                
    }

    private AgentDocumentResponse toDocumentResponse (AgentDocument doc) {

        return AgentDocumentResponse.builder()
                .id(doc.getId())
                .docType(doc.getDocType())
                .docTypeDisplay(doc.getDocType().getDisplayName())
                .fileUrl(doc.getFileUrl())
                .uploadedAt(doc.getCreatedAt())
                .build();

    }
    
}
