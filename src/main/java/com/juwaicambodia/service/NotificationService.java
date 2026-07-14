package com.juwaicambodia.service;

import org.springframework.data.domain.Pageable;

import com.juwaicambodia.dto.response.common.PageResponse;
import com.juwaicambodia.dto.response.notification.NotificationResponse;
import com.juwaicambodia.entity.Agent;
import com.juwaicambodia.enums.NotificationType;
import com.juwaicambodia.enums.ReferenceType;

public interface NotificationService {

    void send(Agent agent, NotificationType type, String title,
              String message, Long referenceId, ReferenceType referenceType
    );

    PageResponse<NotificationResponse> getMyNotifications(Pageable pageable);

    long getUnreadCount();

    NotificationResponse markAsRead(Long notificationId);

    void markAllAsRead();
    
}
