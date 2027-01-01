package com.example.main.reposetry;

import com.example.main.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConversationRepository
        extends JpaRepository<Conversation, Long> {

    List<Conversation> findByUser_UsernameOrderByUpdatedAtDesc(
            String username);

    Optional<Conversation> findByIdAndUser_Username(
            Long id, String username);
}