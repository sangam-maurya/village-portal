package com.example.main.service;

import com.example.main.entity.ChatMessage;
import com.example.main.entity.Conversation;
import com.example.main.entity.VillageUserSignup;
import com.example.main.payload.ChatMessageResponse;
import com.example.main.payload.ConversationResponse;
import com.example.main.reposetry.ChatMessageRepository;
import com.example.main.reposetry.ConversationRepository;
import com.example.main.reposetry.VillageUserSignupRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.List;

@Service
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final VillageUserSignupRepository userRepository;
    private final AiComplaintService aiComplaintService;

    public ConversationService(
            ConversationRepository conversationRepository,
            ChatMessageRepository chatMessageRepository,
            VillageUserSignupRepository userRepository,
            AiComplaintService aiComplaintService) {

        this.conversationRepository = conversationRepository;
        this.chatMessageRepository = chatMessageRepository;
        this.userRepository = userRepository;
        this.aiComplaintService = aiComplaintService;
    }

    // Create new conversation
    public ConversationResponse createConversation(String username) {

        VillageUserSignup user = userRepository
                .findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        Conversation conversation = new Conversation();
        conversation.setUser(user);
        conversation.setTitle("New Chat");

        Conversation saved = conversationRepository.save(conversation);

        return toConversationResponse(saved);
    }

    // Get all conversations of logged-in user
    public List<ConversationResponse> getConversations(String username) {

        return conversationRepository
                .findByUser_UsernameOrderByUpdatedAtDesc(username)
                .stream()
                .map(this::toConversationResponse)
                .toList();
    }

    // Send message in an existing conversation
    public ChatMessageResponse sendMessage(
            Long conversationId,
            String username,
            String message) {

        if (message == null || message.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Message cannot be empty");
        }

        Conversation conversation = getOwnedConversation(
                conversationId, username);

        // Get previous 20 messages before saving current message
        List<ChatMessage> previousMessages =
                chatMessageRepository
                        .findTop20ByConversation_IdOrderByCreatedAtDesc(
                                conversationId);

        Collections.reverse(previousMessages);

        // Save user message
        ChatMessage userMessage = new ChatMessage();
        userMessage.setConversation(conversation);
        userMessage.setRole("USER");
        userMessage.setContent(message);

        chatMessageRepository.save(userMessage);

        // Set title from first message
        if ("New Chat".equals(conversation.getTitle())) {
            String title = message.trim();

            if (title.length() > 50) {
                title = title.substring(0, 50);
            }

            conversation.setTitle(title);
            conversationRepository.save(conversation);
        }

        // Send previous messages as AI context
        String answer = aiComplaintService.chat(
                message, previousMessages);

        // Save assistant response
        ChatMessage assistantMessage = new ChatMessage();
        assistantMessage.setConversation(conversation);
        assistantMessage.setRole("ASSISTANT");
        assistantMessage.setContent(answer);

        ChatMessage savedMessage =
                chatMessageRepository.save(assistantMessage);

        return toMessageResponse(savedMessage);
    }

    // Get complete message history
    public List<ChatMessageResponse> getMessages(
            Long conversationId, String username) {

        getOwnedConversation(conversationId, username);

        return chatMessageRepository
                .findByConversation_IdOrderByCreatedAtAsc(conversationId)
                .stream()
                .map(this::toMessageResponse)
                .toList();
    }

    // Delete conversation and its messages
    @Transactional
    public void deleteConversation(Long conversationId, String username) {

        Conversation conversation = getOwnedConversation(
                conversationId, username);

        chatMessageRepository.deleteAll(
                chatMessageRepository
                        .findByConversation_IdOrderByCreatedAtAsc(
                                conversationId));

        conversationRepository.delete(conversation);
    }

    // Verify ownership
    private Conversation getOwnedConversation(
            Long conversationId, String username) {

        return conversationRepository
                .findByIdAndUser_Username(conversationId, username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Conversation not found"));
    }

    private ConversationResponse toConversationResponse(
            Conversation conversation) {

        return new ConversationResponse(
                conversation.getId(),
                conversation.getTitle(),
                conversation.getCreatedAt(),
                conversation.getUpdatedAt()
        );
    }

    private ChatMessageResponse toMessageResponse(
            ChatMessage message) {

        return new ChatMessageResponse(
                message.getId(),
                message.getRole(),
                message.getContent(),
                message.getCreatedAt()
        );
    }
}