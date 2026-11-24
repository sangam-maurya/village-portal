
package com.example.main.service;

import com.example.main.entity.AIUsageLog;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class CloudflareAIService {

    private final RestClient restClient;
    private final String model;
    private final AIUsageLogService aiUsageLogService;

    public CloudflareAIService(
            @Value("${cloudflare.ai.account-id}") String accountId,
            @Value("${cloudflare.ai.api-token}") String apiToken,
            @Value("${cloudflare.ai.model}") String model,
            AIUsageLogService aiUsageLogService) {

        System.out.println("Cloudflare Account ID loaded: "
                + (accountId != null && !accountId.isBlank()));

        System.out.println("Cloudflare Token loaded: "
                + (apiToken != null && !apiToken.isBlank()));

        System.out.println("Cloudflare Model loaded: " + model);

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
    }

    public String generateResponse(
            String systemInstruction,
            String message) {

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

        JsonNode response = restClient.post()
                .uri("/chat/completions")
                .body(requestBody)
                .retrieve()
                .body(JsonNode.class);

        if (response == null
                || !response.has("choices")
                || response.path("choices").isEmpty()) {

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

        // Save successful usage
        saveCloudflareUsage(
                responseTime,
                inputTokens,
                outputTokens,
                totalTokens
        );

        System.out.println("CLOUDFLARE INPUT TOKENS: "
                + inputTokens);

        System.out.println("CLOUDFLARE OUTPUT TOKENS: "
                + outputTokens);

        System.out.println("CLOUDFLARE TOTAL TOKENS: "
                + totalTokens);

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
            AIUsageLog log = new AIUsageLog();

            log.setProvider("CLOUDFLARE");
            log.setModel(model);
            log.setResponseTimeMs(responseTime);
            log.setStatus("SUCCESS");

            log.setInputTokens(inputTokens);
            log.setOutputTokens(outputTokens);
            log.setTotalTokens(totalTokens);

            aiUsageLogService.saveUsage(log);

        } catch (Exception e) {
            System.err.println(
                    "CLOUDFLARE USAGE LOG FAILED: "
                            + e.getMessage()
            );
        }
    }

    public String testCloudflare() {

        return generateResponse(
                "You are a helpful AI assistant. Reply in simple Hindi.",
                "Namaste! Apna introduction do."
        );
    }
}
