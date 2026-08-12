package com.erp.erp_backend.chat.controller;

import com.erp.erp_backend.chat.dto.ChatRequest;
import com.erp.erp_backend.chat.dto.ChatResponse;
import com.erp.erp_backend.chat.service.ChatService;
import com.erp.erp_backend.common.util.ApiResponse;
import com.erp.erp_backend.security.CustomUserDetails;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ApiResponse<ChatResponse> send(@AuthenticationPrincipal CustomUserDetails currentUser,
                                           @Valid @RequestBody ChatRequest request) {
        return ApiResponse.success(chatService.sendMessage(currentUser.getId(), request));
    }

    @GetMapping("/with/{otherUserId}")
    public ApiResponse<List<ChatResponse>> conversation(@AuthenticationPrincipal CustomUserDetails currentUser,
                                                          @PathVariable Long otherUserId) {
        return ApiResponse.success(chatService.getConversation(currentUser.getId(), otherUserId));
    }
}
