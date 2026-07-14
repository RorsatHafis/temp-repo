package com.juwaicambodia.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.juwaicambodia.dto.response.common.PageResponse;
import com.juwaicambodia.dto.response.notification.NotificationResponse;
import com.juwaicambodia.entity.Agent;
import com.juwaicambodia.entity.Notification;
import com.juwaicambodia.enums.NotificationType;
import com.juwaicambodia.enums.ReferenceType;
import com.juwaicambodia.exception.ResourceNotFoundException;
import com.juwaicambodia.repository.AgentRepository;
import com.juwaicambodia.repository.NotificationRepository;
import com.juwaicambodia.service.NotificationService;
import com.juwaicambodia.util.SecurityUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final AgentRepository agentRepository;

    @Override
    @Transactional
    public void send (Agent agent, NotificationType type, String title,
              String message, Long referenceId, ReferenceType referenceType
    ) {

        Notification notification = new Notification();

        notification.setAgent(agent);
        notification.setType(type);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setReferenceId(referenceId);
        notification.setReferenceType(referenceType);
        notification.setIsRead(false);

        notificationRepository.save(notification);

        log.debug("Notification sent to agent {}: {}", agent.getId(), title);

    }

    @Override
    public PageResponse<NotificationResponse> getMyNotifications (Pageable pageable) {

        Long userId = SecurityUtils.getCurrentUserId();
        Agent agent = getAgentByUserId(userId);
 
        Page<Notification> page = notificationRepository
                .findByAgentIdOrderByCreatedAtDesc(agent.getId(), pageable);
 
        return PageResponse.from(page.map(this::toResponse));

    }

    @Override
    public long getUnreadCount () {

        Long userId = SecurityUtils.getCurrentUserId();
        Agent agent = getAgentByUserId(userId);
        return notificationRepository.countByAgentIdAndIsReadFalse(agent.getId());

    }

    @Override
    @Transactional
    public NotificationResponse markAsRead (Long notificationId) {

        Long userId = SecurityUtils.getCurrentUserId();
        Agent agent = getAgentByUserId(userId);
 
        Notification notification = notificationRepository
                .findByIdAndAgentId(notificationId, agent.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Notification", "id", notificationId)
                );
 
        notification.setIsRead(true);
        return toResponse(notificationRepository.save(notification));

    }

    @Override
    @Transactional
    public void markAllAsRead () {

        Long userId = SecurityUtils.getCurrentUserId();
        Agent agent = getAgentByUserId(userId);
        int updated = notificationRepository.markAllAsReadByAgentId(agent.getId());
        log.debug("Marked {} notifications as read for agent {}", updated, agent.getId());

    }

    private Agent getAgentByUserId (Long userId) {

        return agentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent profile not found")
        );

    }

    private NotificationResponse toResponse (Notification n) {

        return NotificationResponse.builder()
                .id(n.getId())
                .notificationType(n.getType())
                .typeDisplay(n.getType().getDisplayName())
                .title(n.getTitle())
                .message(n.getMessage())
                .isRead(n.getIsRead())
                .referenceId(n.getReferenceId())
                .referenceType(n.getReferenceType())
                .createdAt(n.getCreatedAt())
                .build();

    }
    
}
