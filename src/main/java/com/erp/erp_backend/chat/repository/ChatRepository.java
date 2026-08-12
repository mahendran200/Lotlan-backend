package com.erp.erp_backend.chat.repository;

import com.erp.erp_backend.chat.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ChatRepository extends JpaRepository<ChatMessage, Long> {

    @Query("SELECT c FROM ChatMessage c WHERE " +
           "(c.sender.id = :userA AND c.receiver.id = :userB) OR " +
           "(c.sender.id = :userB AND c.receiver.id = :userA) " +
           "ORDER BY c.createdAt ASC")
    List<ChatMessage> findConversation(@Param("userA") Long userA, @Param("userB") Long userB);
}
