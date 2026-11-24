
package com.example.main.service;

import com.example.main.entity.AIUsageLog;
import com.example.main.reposetry.AIUsageLogRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AIUsageLogService {

    private final AIUsageLogRepository repository;

    public AIUsageLogService(AIUsageLogRepository repository) {
        this.repository = repository;
    }

    // Save AI usage
    public AIUsageLog saveUsage(AIUsageLog usageLog) {
        return repository.save(usageLog);
    }

    // Get all usage logs
    public List<AIUsageLog> getAllUsage() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    // Get provider-wise usage logs
    public List<AIUsageLog> getUsageByProvider(String provider) {
        return repository
                .findByProviderIgnoreCaseOrderByCreatedAtDesc(provider);
    }

    // Get provider-wise token summary
    public Map<String, Object> getUsageSummary() {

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

        return summary;
    }

    private long valueOrZero(Long value) {
        return value == null ? 0L : value;
    }
}
