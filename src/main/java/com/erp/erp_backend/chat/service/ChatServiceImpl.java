package com.erp.erp_backend.chat.service;

import com.erp.erp_backend.chat.dto.ChatRequest;
import com.erp.erp_backend.chat.dto.ChatResponse;
import com.erp.erp_backend.chat.entity.ChatMessage;
import com.erp.erp_backend.chat.repository.ChatRepository;
import com.erp.erp_backend.common.enums.NotificationType;
import com.erp.erp_backend.common.exception.ResourceNotFoundException;
import com.erp.erp_backend.notification.service.NotificationService;
import com.erp.erp_backend.user.entity.User;
import com.erp.erp_backend.user.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChatServiceImpl implements ChatService {

    private final ChatRepository chatRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public ChatServiceImpl(ChatRepository chatRepository, UserRepository userRepository,
                            NotificationService notificationService) {
        this.chatRepository = chatRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Override
    public ChatResponse sendMessage(Long senderId, ChatRequest request) {
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", senderId));
        User receiver = userRepository.findById(request.getReceiverId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getReceiverId()));

        ChatMessage message = ChatMessage.builder()
                .sender(sender)
                .receiver(receiver)
                .content(request.getContent())
                .build();

        ChatMessage saved = chatRepository.save(message);

        notificationService.notify(
                receiver,
                "New message from " + sender.getFullName(),
                message.getContent(),
                NotificationType.GENERAL,
                saved.getId()
        );

        return toResponse(saved);
    }

    @Override
    public List<ChatResponse> getConversation(Long userA, Long userB) {
        return chatRepository.findConversation(userA, userB).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private ChatResponse toResponse(ChatMessage m) {
        return ChatResponse.builder()
                .id(m.getId())
                .senderId(m.getSender().getId())
                .senderName(m.getSender().getFullName())
                .receiverId(m.getReceiver().getId())
                .content(m.getContent())
                .isRead(m.isRead())
                .createdAt(m.getCreatedAt())
                .build();
    }
}
