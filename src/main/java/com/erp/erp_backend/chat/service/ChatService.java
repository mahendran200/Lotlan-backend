package com.erp.erp_backend.chat.service;

import com.erp.erp_backend.chat.dto.ChatRequest;
import com.erp.erp_backend.chat.dto.ChatResponse;

import java.util.List;

public interface ChatService {
    ChatResponse sendMessage(Long senderId, ChatRequest request);
    List<ChatResponse> getConversation(Long userA, Long userB);
}
