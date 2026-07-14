package com.juwaicambodia.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.juwaicambodia.dto.response.report.AgentDashboardResponse;
import com.juwaicambodia.dto.response.report.ManagementReportResponse;
import com.juwaicambodia.entity.Agent;
import com.juwaicambodia.entity.Branch;
import com.juwaicambodia.entity.User;
import com.juwaicambodia.enums.AgentStatus;
import com.juwaicambodia.enums.InquiryStatus;
import com.juwaicambodia.enums.PropertyStatus;
import com.juwaicambodia.enums.Role;
import com.juwaicambodia.exception.BadRequestException;
import com.juwaicambodia.exception.ResourceNotFoundException;
import com.juwaicambodia.repository.AgentRepository;
import com.juwaicambodia.repository.InquiryRepository;
import com.juwaicambodia.repository.MatchRepository;
import com.juwaicambodia.repository.NotificationRepository;
import com.juwaicambodia.repository.PropertyRepository;
import com.juwaicambodia.repository.UserRepository;
import com.juwaicambodia.service.ReportService;
import com.juwaicambodia.util.SecurityUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {

    private final AgentRepository agentRepository;
    private final PropertyRepository propertyRepository;
    private final InquiryRepository inquiryRepository;
    private final MatchRepository matchRepository;
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
 
    @Override
    public AgentDashboardResponse getAgentDashboard () {

        Long userId = SecurityUtils.getCurrentUserId();
        Agent agent = agentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent profile not found"));
        Long agentId = agent.getId();
 
        return AgentDashboardResponse.builder()
                .totalListings(propertyRepository.countByAgentId(agentId))
                .activeListings(propertyRepository.countByAgentIdAndStatus(agentId, PropertyStatus.ACTIVE))
                .soldListings(propertyRepository.countByAgentIdAndStatus(agentId, PropertyStatus.SOLD))
                .rentedListings(propertyRepository.countByAgentIdAndStatus(agentId, PropertyStatus.RENTED))
                .totalInquiries(inquiryRepository.countByAgentIdAndStatus(agentId, InquiryStatus.NEW)
                        + inquiryRepository.countByAgentIdAndStatus(agentId, InquiryStatus.CONTACTED)
                        + inquiryRepository.countByAgentIdAndStatus(agentId, InquiryStatus.VIEWING)
                        + inquiryRepository.countByAgentIdAndStatus(agentId, InquiryStatus.NEGOTIATION))
                .newInquiries(inquiryRepository.countByAgentIdAndStatus(agentId, InquiryStatus.NEW))
                .unreadMatches(matchRepository.countUnreadMatchesByAgentId(agentId))
                .unreadNotifications(notificationRepository.countByAgentIdAndIsReadFalse(agentId))
                .build();

    }

    @Override
    public ManagementReportResponse getManagementReport () {

        Role role = SecurityUtils.getCurrentRole();
        if (role == Role.ADMIN) return buildPlatformReport();
        if (role == Role.BRANCH_MANAGER) return buildBranchReport(getManagedBranch().getId());
        throw new BadRequestException("Only management users may view this report.");
    }

    private ManagementReportResponse buildPlatformReport() {

        long closedInquiries = inquiryRepository.countByStatus(InquiryStatus.CLOSED)
                + inquiryRepository.countByStatus(InquiryStatus.LOST);
 
        return ManagementReportResponse.builder()
                .totalAgents(agentRepository.count())
                .activeAgents(agentRepository.countByStatus(AgentStatus.ACTIVE))
                .pendingAgents(agentRepository.countByStatus(AgentStatus.PENDING))
                .suspendedAgents(agentRepository.countByStatus(AgentStatus.SUSPENDED))
                .expiredAgents(agentRepository.countByStatus(AgentStatus.EXPIRED))
                .totalListings(propertyRepository.count())
                .activeListings(propertyRepository.countByStatus(PropertyStatus.ACTIVE))
                .soldListings(propertyRepository.countByStatus(PropertyStatus.SOLD))
                .totalInquiries(inquiryRepository.count())
                .activeInquiries(inquiryRepository.count() - closedInquiries)
                .build();

    }

    private ManagementReportResponse buildBranchReport (Long branchId) {

        long closedInquiries = inquiryRepository.countByAgentBranchIdAndStatus(branchId, InquiryStatus.CLOSED)
                + inquiryRepository.countByAgentBranchIdAndStatus(branchId, InquiryStatus.LOST);
        long totalInquiries = inquiryRepository.countByAgentBranchId(branchId);

        return ManagementReportResponse.builder()
                .totalAgents(agentRepository.countByBranchId(branchId))
                .activeAgents(agentRepository.countByBranchIdAndStatus(branchId, AgentStatus.ACTIVE))
                .pendingAgents(agentRepository.countByBranchIdAndStatus(branchId, AgentStatus.PENDING))
                .suspendedAgents(agentRepository.countByBranchIdAndStatus(branchId, AgentStatus.SUSPENDED))
                .expiredAgents(agentRepository.countByBranchIdAndStatus(branchId, AgentStatus.EXPIRED))
                .totalListings(propertyRepository.countByAgentBranchId(branchId))
                .activeListings(propertyRepository.countByAgentBranchIdAndStatus(branchId, PropertyStatus.ACTIVE))
                .soldListings(propertyRepository.countByAgentBranchIdAndStatus(branchId, PropertyStatus.SOLD))
                .totalInquiries(totalInquiries).activeInquiries(totalInquiries - closedInquiries).build();
                
    }

    private Branch getManagedBranch () {

        User user = userRepository.findById(SecurityUtils.getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", SecurityUtils.getCurrentUserId()));
        if (user.getManagedBranch() == null) throw new BadRequestException("No branch is assigned to this Branch Manager.");

        return user.getManagedBranch();

    }
    
}
