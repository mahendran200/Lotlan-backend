package com.erp.erp_backend.notification.dto;

import com.erp.erp_backend.common.enums.NotificationType;
import lombok.Data;

@Data
public class NotificationRequest {
    private Long recipientId;
    private String title;
    private String message;
    private NotificationType type;
    private Long referenceId;
}
