
package com.example.main.controller;

import com.example.main.payload.ChatMessageResponse;
import com.example.main.payload.ConversationResponse;
import com.example.main.service.AiComplaintService;
import com.example.main.service.ConversationService;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class AiComplaintController {

    private final AiComplaintService aiComplaintService;
    private final ConversationService conversationService;

    public AiComplaintController(
            AiComplaintService aiComplaintService,
            ConversationService conversationService) {

        this.aiComplaintService = aiComplaintService;
        this.conversationService = conversationService;
    }

    // =========================================
    // OLD API - EXISTING FUNCTIONALITY
    // =========================================

    @PostMapping("/ask")
    public String askGemini(@RequestParam String prompt) {

        return aiComplaintService.chat(prompt);
    }

    // =========================================
    // CREATE NEW CONVERSATION
    // =========================================

    @PostMapping("/conversations")
    @ResponseStatus(HttpStatus.CREATED)
    public ConversationResponse createConversation(
            Authentication authentication) {

        return conversationService.createConversation(
                authentication.getName()
        );
    }

    // =========================================
    // GET ALL USER CONVERSATIONS
    // =========================================

    @GetMapping("/conversations")
    public List<ConversationResponse> getConversations(
            Authentication authentication) {

        return conversationService.getConversations(
                authentication.getName()
        );
    }

    // =========================================
    // SEND MESSAGE IN CONVERSATION
    // =========================================

    @PostMapping("/conversations/{conversationId}/messages")
    public ChatMessageResponse sendMessage(
            @PathVariable Long conversationId,
            @RequestParam String prompt,
            Authentication authentication) {

        return conversationService.sendMessage(
                conversationId,
                authentication.getName(),
                prompt
        );
    }

    // =========================================
    // GET CONVERSATION HISTORY
    // =========================================

    @GetMapping("/conversations/{conversationId}/messages")
    public List<ChatMessageResponse> getMessages(
            @PathVariable Long conversationId,
            Authentication authentication) {

        return conversationService.getMessages(
                conversationId,
                authentication.getName()
        );
    }

    // =========================================
    // DELETE CONVERSATION
    // =========================================

    @DeleteMapping("/conversations/{conversationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteConversation(
            @PathVariable Long conversationId,
            Authentication authentication) {

        conversationService.deleteConversation(
                conversationId,
                authentication.getName()
        );
    }
}
