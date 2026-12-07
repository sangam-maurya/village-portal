package com.example.main.service;

import com.example.main.entity.AIUsageLog;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

@Service
public class CloudflareAIService {

    private static final Logger logger =
            LoggerFactory.getLogger(CloudflareAIService.class);

    private final RestClient restClient;
    private final String model;
    private final AIUsageLogService aiUsageLogService;

    public CloudflareAIService(
            @Value("${cloudflare.ai.account-id}") String accountId,
            @Value("${cloudflare.ai.api-token}") String apiToken,
            @Value("${cloudflare.ai.model}") String model,
            AIUsageLogService aiUsageLogService) {

        logger.info("Initializing Cloudflare AI service");

        logger.info("Cloudflare Account ID loaded: {}",
                accountId != null && !accountId.isBlank());

        logger.info("Cloudflare Token loaded: {}",
                apiToken != null && !apiToken.isBlank());

        logger.info("Cloudflare Model loaded: {}", model);

        this.model = model;
        this.aiUsageLogService = aiUsageLogService;

        this.restClient = RestClient.builder()
                .baseUrl(
                        "https://api.cloudflare.com/client/v4/accounts/"
                                + accountId + "/ai/v1"
                )
                .defaultHeader(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + apiToken
                )
                .defaultHeader(
                        HttpHeaders.CONTENT_TYPE,
                        MediaType.APPLICATION_JSON_VALUE
                )
                .build();

        logger.info("Cloudflare AI service initialized successfully");
    }

    public String generateResponse(
            String systemInstruction,
            String message) {

        logger.info("Cloudflare AI response generation started");

        long startTime = System.currentTimeMillis();

        Map<String, Object> requestBody = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of(
                                "role", "system",
                                "content", systemInstruction
                        ),
                        Map.of(
                                "role", "user",
                                "content", message
                        )
                )
        );

        logger.debug("Sending request to Cloudflare AI. Model: {}", model);

        JsonNode response = restClient.post()
                .uri("/chat/completions")
                .body(requestBody)
                .retrieve()
                .body(JsonNode.class);

        if (response == null
                || !response.has("choices")
                || response.path("choices").isEmpty()) {

            logger.error("Cloudflare returned an empty response");

            throw new RuntimeException(
                    "Cloudflare returned an empty response"
            );
        }

        String answer = response
                .path("choices")
                .get(0)
                .path("message")
                .path("content")
                .asText();

        if (answer == null || answer.isBlank()) {

            logger.error("Cloudflare returned an empty answer");

            throw new RuntimeException(
                    "Cloudflare returned an empty answer"
            );
        }

        // Extract actual token usage if returned
        JsonNode usage = response.path("usage");

        Long inputTokens = getTokenValue(
                usage, "prompt_tokens"
        );

        Long outputTokens = getTokenValue(
                usage, "completion_tokens"
        );

        Long totalTokens = getTokenValue(
                usage, "total_tokens"
        );

        long responseTime =
                System.currentTimeMillis() - startTime;

        logger.info("Cloudflare AI response generated successfully in {} ms",
                responseTime);

        // Save successful usage
        saveCloudflareUsage(
                responseTime,
                inputTokens,
                outputTokens,
                totalTokens
        );

        logger.info("CLOUDFLARE INPUT TOKENS: {}", inputTokens);
        logger.info("CLOUDFLARE OUTPUT TOKENS: {}", outputTokens);
        logger.info("CLOUDFLARE TOTAL TOKENS: {}", totalTokens);

        return answer;
    }

    private Long getTokenValue(
            JsonNode usage,
            String fieldName) {

        JsonNode value = usage.path(fieldName);

        if (value.isNumber()) {
            return value.asLong();
        }

        return null;
    }

    private void saveCloudflareUsage(
            long responseTime,
            Long inputTokens,
            Long outputTokens,
            Long totalTokens) {

        try {
            logger.debug("Saving Cloudflare AI usage details");

            AIUsageLog log = new AIUsageLog();

            log.setProvider("CLOUDFLARE");
            log.setModel(model);
            log.setResponseTimeMs(responseTime);
            log.setStatus("SUCCESS");

            log.setInputTokens(inputTokens);
            log.setOutputTokens(outputTokens);
            log.setTotalTokens(totalTokens);

            aiUsageLogService.saveUsage(log);

            logger.info("Cloudflare AI usage saved successfully");

        } catch (Exception e) {
            logger.error("CLOUDFLARE USAGE LOG FAILED: {}",
                    e.getMessage(), e);
        }
    }

    public String testCloudflare() {

        logger.info("Cloudflare AI connection test started");

        return generateResponse(
                "You are a helpful AI assistant. Reply in simple Hindi.",
                "Namaste! Apna introduction do."
        );
    }
}