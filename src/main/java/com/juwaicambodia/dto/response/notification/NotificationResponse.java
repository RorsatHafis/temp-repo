package com.juwaicambodia.dto.response.notification;

import java.time.LocalDateTime;

import com.juwaicambodia.enums.NotificationType;
import com.juwaicambodia.enums.ReferenceType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationResponse {

    private Long id;
    private NotificationType notificationType;
    private String typeDisplay;
    private String title;
    private String message;
    private boolean isRead;
    private Long referenceId;
    private ReferenceType referenceType;
    private LocalDateTime createdAt;

    
}
