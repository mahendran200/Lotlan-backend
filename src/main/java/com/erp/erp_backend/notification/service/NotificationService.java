package com.erp.erp_backend.notification.service;

import com.erp.erp_backend.common.enums.NotificationType;
import com.erp.erp_backend.notification.dto.NotificationResponse;
import com.erp.erp_backend.user.entity.User;

import java.util.List;

public interface NotificationService {

    /** Internal helper used by other services (task assignment, status change, etc.) */
    void notify(User recipient, String title, String message, NotificationType type, Long referenceId);

    /**
     * Sends the same notification to every active user (used for company-wide
     * announcements / general messages that everyone should see, as opposed to
     * a targeted notification like a leave approval).
     */
    void notifyAll(String title, String message, NotificationType type, Long referenceId, Long excludeUserId);

    List<NotificationResponse> getMyNotifications(Long userId);

    void markAsRead(Long notificationId, Long userId);
}
