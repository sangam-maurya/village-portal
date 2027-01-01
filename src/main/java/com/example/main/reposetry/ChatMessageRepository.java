package com.example.main.reposetry;

import com.example.main.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatMessageRepository
        extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findByConversation_IdOrderByCreatedAtAsc(
            Long conversationId);

    List<ChatMessage> findTop20ByConversation_IdOrderByCreatedAtDesc(
            Long conversationId);
}