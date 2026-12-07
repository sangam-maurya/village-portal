
package com.example.main.service;

import com.example.main.entity.VillageMemory;
import com.example.main.entity.VillageUserSignup;
import com.example.main.reposetry.VillageMemoryRepository;
import com.example.main.reposetry.VillageUserSignupRepository;
import com.example.main.service.Interface.VillageMemoryService;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class VillageMemoryServiceImpl implements VillageMemoryService {

    private final VillageMemoryRepository memoryRepository;
    private final VillageUserSignupRepository userRepository;

    public VillageMemoryServiceImpl(
            VillageMemoryRepository memoryRepository,
            VillageUserSignupRepository userRepository) {

        this.memoryRepository = memoryRepository;
        this.userRepository = userRepository;
    }


    @Override
    @Transactional
    public String processMessageAndGetContext(String message) {

        System.out.println("\n========== VILLAGE MEMORY DEBUG START ==========");
        System.out.println("Incoming Message: " + message);

        if (message == null || message.isBlank()) {
            System.out.println("Message is blank.");
            return "";
        }

        Long userId = getCurrentUserId();

        System.out.println("Current User ID: " + userId);

        if (userId == null) {
            System.out.println("ERROR: User ID is NULL. Memory retrieval skipped.");
            System.out.println("========== VILLAGE MEMORY DEBUG END ==========\n");
            return "";
        }

        // Save only when user explicitly asks AI to remember.
        String memoryToSave = extractExplicitMemory(message);

        System.out.println("Extracted Memory: " + memoryToSave);

        if (memoryToSave != null && !containsSensitiveInformation(memoryToSave)) {
            savePersonalMemory(userId, memoryToSave);
            System.out.println("Memory saved successfully.");
        }

        List<VillageMemory> personalMemories =
                memoryRepository
                        .findTop30ByUserIdAndMemoryTypeOrderByCreatedAtDesc(
                                userId, "PERSONAL");

        List<VillageMemory> villageMemories =
                memoryRepository
                        .findTop30ByMemoryTypeAndUserIdIsNullOrderByCreatedAtDesc(
                                "VILLAGE");

        System.out.println("Personal Memories Count: " + personalMemories.size());
        System.out.println("Village Memories Count: " + villageMemories.size());

        List<VillageMemory> relevantMemories = new ArrayList<>();

        List<VillageMemory> relevantPersonal =
                findRelevant(personalMemories, message, 5);

        List<VillageMemory> relevantVillage =
                findRelevant(villageMemories, message, 5);

        relevantMemories.addAll(relevantPersonal);
        relevantMemories.addAll(relevantVillage);

        System.out.println("Relevant Personal Memories: "
                + relevantPersonal.stream()
                .map(VillageMemory::getMemoryContent)
                .toList());

        System.out.println("Relevant Village Memories: "
                + relevantVillage.stream()
                .map(VillageMemory::getMemoryContent)
                .toList());

        System.out.println("Total Relevant Memories: " + relevantMemories.size());

        if (relevantMemories.isEmpty()) {
            System.out.println("WARNING: No relevant memories found.");
            System.out.println("========== VILLAGE MEMORY DEBUG END ==========\n");
            return "";
        }

        StringBuilder context = new StringBuilder();

        context.append("\nRELEVANT SAVED MEMORIES:\n");

        for (VillageMemory memory : relevantMemories) {
            context.append("- ")
                    .append(memory.getMemoryContent())
                    .append("\n");
        }

        System.out.println("Final Memory Context: " + context);
        System.out.println("========== VILLAGE MEMORY DEBUG END ==========\n");

        return context.toString();
    }


    private Long getCurrentUserId() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return null;
        }

        String username = authentication.getName();

        VillageUserSignup user = userRepository
                .findByUsername(username)
                .orElse(null);

        return user == null ? null : user.getId();
    }

    private String extractExplicitMemory(String message) {

        String lower = message.toLowerCase(Locale.ROOT);

        String[] triggers = {
                "yaad rakhna",
                "yaad rakh lo",
                "ise yaad rakhna",
                "remember this",
                "please remember",
                "save this in memory"
        };

        for (String trigger : triggers) {

            int index = lower.indexOf(trigger);

            if (index >= 0) {

                String memory = message.substring(index + trigger.length())
                        .replaceFirst("^[\\s:,-]+", "")
                        .trim();

                if (!memory.isBlank()) {
                    return memory;
                }
            }
        }

        return null;
    }

    private boolean containsSensitiveInformation(String text) {

        String lower = text.toLowerCase(Locale.ROOT);

        return lower.contains("password")
                || lower.contains("otp")
                || lower.contains("one time password")
                || lower.contains("atm pin")
                || lower.contains("cvv")
                || lower.contains("card number");
    }

    private void savePersonalMemory(Long userId, String content) {

        VillageMemory memory = new VillageMemory();

        memory.setMemoryType("PERSONAL");
        memory.setUserId(userId);
        memory.setMemoryContent(content);
        memory.setCategory("GENERAL");

        memoryRepository.save(memory);
    }

    private List<VillageMemory> findRelevant(
            List<VillageMemory> memories,
            String message,
            int limit) {

        Set<String> keywords = Arrays.stream(
                        message.toLowerCase(Locale.ROOT)
                                .replaceAll("[^\\p{L}\\p{N}\\s]", " ")
                                .split("\\s+"))
                .filter(word -> word.length() >= 3)
                .collect(Collectors.toSet());

        if (keywords.isEmpty()) {
            return List.of();
        }

        return memories.stream()
                .filter(memory -> {
                    String content = memory.getMemoryContent()
                            .toLowerCase(Locale.ROOT);

                    return keywords.stream().anyMatch(content::contains);
                })
                .limit(limit)
                .toList();
    }
}
