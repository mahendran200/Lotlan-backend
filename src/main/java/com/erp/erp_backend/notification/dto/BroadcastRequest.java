package com.erp.erp_backend.notification.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BroadcastRequest {

    @NotBlank
    private String title;

    @NotBlank
    private String message;
}
