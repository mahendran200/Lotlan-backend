package com.erp.erp_backend.notification.controller;

import com.erp.erp_backend.common.enums.NotificationType;
import com.erp.erp_backend.common.util.ApiResponse;
import com.erp.erp_backend.notification.dto.BroadcastRequest;
import com.erp.erp_backend.notification.dto.NotificationResponse;
import com.erp.erp_backend.notification.service.NotificationService;
import com.erp.erp_backend.security.CustomUserDetails;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ApiResponse<List<NotificationResponse>> myNotifications(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.success(notificationService.getMyNotifications(currentUser.getId()));
    }

    @PatchMapping("/{id}/read")
    public ApiResponse<Void> markAsRead(@AuthenticationPrincipal CustomUserDetails currentUser, @PathVariable Long id) {
        notificationService.markAsRead(id, currentUser.getId());
        return ApiResponse.success("Marked as read", null);
    }

    /** Company-wide message - goes out to every active user (except the sender). */
    @PostMapping("/broadcast")
    @PreAuthorize("hasAnyRole('MANAGER', 'MD')")
    public ApiResponse<Void> broadcast(@AuthenticationPrincipal CustomUserDetails currentUser,
                                        @Valid @RequestBody BroadcastRequest request) {
        notificationService.notifyAll(
                request.getTitle(),
                request.getMessage(),
                NotificationType.GENERAL,
                null,
                currentUser.getId()
        );
        return ApiResponse.success("Notification sent to everyone", null);
    }
}
