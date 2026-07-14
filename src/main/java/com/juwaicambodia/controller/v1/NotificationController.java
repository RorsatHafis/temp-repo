package com.juwaicambodia.controller.v1;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.juwaicambodia.dto.response.common.ApiResponse;
import com.juwaicambodia.dto.response.common.PageResponse;
import com.juwaicambodia.dto.response.notification.NotificationResponse;
import com.juwaicambodia.service.NotificationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<NotificationResponse>>> getMyNotifications(
            @PageableDefault(size = 20) Pageable pageable) {

        return ResponseEntity.ok(ApiResponse.ok(
                notificationService.getMyNotifications(pageable)));

    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount() {

        return ResponseEntity.ok(ApiResponse.ok(notificationService.getUnreadCount()));

    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<ApiResponse<NotificationResponse>> markAsRead(@PathVariable Long id) {

        return ResponseEntity.ok(ApiResponse.ok(
                notificationService.markAsRead(id), "Notification marked as read."));

    }

    @PatchMapping("/read-all")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead() {

        notificationService.markAllAsRead();
        
        return ResponseEntity.ok(ApiResponse.message("All notifications marked as read."));

    }
    
}
