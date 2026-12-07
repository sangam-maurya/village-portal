package com.example.main.service;

import com.example.main.entity.AIUsageLog;
import com.example.main.reposetry.AIUsageLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AIUsageLogService {

    private static final Logger logger = LoggerFactory.getLogger(AIUsageLogService.class);

    private final AIUsageLogRepository repository;

    public AIUsageLogService(AIUsageLogRepository repository) {
        this.repository = repository;
    }

    // Save AI usage
    public AIUsageLog saveUsage(AIUsageLog usageLog) {
        logger.info("Saving AI usage log");

        AIUsageLog savedLog = repository.save(usageLog);

        logger.info("AI usage log saved successfully");
        return savedLog;
    }

    // Get all usage logs
    public List<AIUsageLog> getAllUsage() {
        logger.info("Fetching all AI usage logs");

        List<AIUsageLog> logs = repository.findAllByOrderByCreatedAtDesc();

        logger.info("Fetched {} AI usage logs", logs.size());
        return logs;
    }

    // Get provider-wise usage logs
    public List<AIUsageLog> getUsageByProvider(String provider) {
        logger.info("Fetching AI usage logs for provider: {}", provider);

        List<AIUsageLog> logs = repository
                .findByProviderIgnoreCaseOrderByCreatedAtDesc(provider);

        logger.info("Fetched {} usage logs for provider: {}", logs.size(), provider);
        return logs;
    }

    // Get provider-wise token summary
    public Map<String, Object> getUsageSummary() {
        logger.info("Generating provider-wise AI usage summary");

        List<AIUsageLog> logs = repository.findAll();

        Map<String, List<AIUsageLog>> groupedLogs =
                logs.stream().collect(
                        Collectors.groupingBy(
                                log -> log.getProvider() == null
                                        ? "UNKNOWN"
                                        : log.getProvider().toUpperCase()
                        )
                );

        Map<String, Object> summary = new LinkedHashMap<>();

        for (Map.Entry<String, List<AIUsageLog>> entry
                : groupedLogs.entrySet()) {

            List<AIUsageLog> providerLogs = entry.getValue();

            long totalRequests = providerLogs.size();

            long successfulRequests = providerLogs.stream()
                    .filter(log -> "SUCCESS".equalsIgnoreCase(log.getStatus()))
                    .count();

            long failedRequests = providerLogs.stream()
                    .filter(log -> "FAILED".equalsIgnoreCase(log.getStatus()))
                    .count();

            long inputTokens = providerLogs.stream()
                    .mapToLong(log -> valueOrZero(log.getInputTokens()))
                    .sum();

            long outputTokens = providerLogs.stream()
                    .mapToLong(log -> valueOrZero(log.getOutputTokens()))
                    .sum();

            long totalTokens = providerLogs.stream()
                    .mapToLong(log -> valueOrZero(log.getTotalTokens()))
                    .sum();

            long neuronsUsed = providerLogs.stream()
                    .mapToLong(log -> valueOrZero(log.getNeuronsUsed()))
                    .sum();

            long totalResponseTime = providerLogs.stream()
                    .mapToLong(log -> valueOrZero(log.getResponseTimeMs()))
                    .sum();

            Map<String, Object> providerSummary = new LinkedHashMap<>();

            providerSummary.put("totalRequests", totalRequests);
            providerSummary.put("successfulRequests", successfulRequests);
            providerSummary.put("failedRequests", failedRequests);
            providerSummary.put("inputTokens", inputTokens);
            providerSummary.put("outputTokens", outputTokens);
            providerSummary.put("totalTokens", totalTokens);
            providerSummary.put("neuronsUsed", neuronsUsed);

            providerSummary.put(
                    "averageResponseTimeMs",
                    totalRequests == 0 ? 0 : totalResponseTime / totalRequests
            );

            summary.put(entry.getKey(), providerSummary);
        }

        logger.info("AI usage summary generated for {} providers", summary.size());

        return summary;
    }

    private long valueOrZero(Long value) {
        return value == null ? 0L : value;
    }
}