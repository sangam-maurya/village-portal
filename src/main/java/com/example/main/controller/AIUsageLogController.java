package com.example.main.controller;

import com.example.main.entity.AIUsageLog;
import com.example.main.service.AIUsageLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v2/village/ai-usage")
public class AIUsageLogController {

    private static final Logger logger = LoggerFactory.getLogger(AIUsageLogController.class);

    private final AIUsageLogService service;

    public AIUsageLogController(AIUsageLogService service) {
        this.service = service;
    }

    // Save AI usage log
    @PostMapping
    public ResponseEntity<AIUsageLog> saveUsage(
            @RequestBody AIUsageLog usageLog) {

        logger.info("Received request to save AI usage log");

        return ResponseEntity.ok(service.saveUsage(usageLog));
    }

    // Get all AI usage logs
    @GetMapping
    public ResponseEntity<List<AIUsageLog>> getAllUsage() {

        logger.info("Received request to fetch all AI usage logs");

        return ResponseEntity.ok(service.getAllUsage());
    }

    // Get provider-wise usage
    @GetMapping("/provider/{provider}")
    public ResponseEntity<List<AIUsageLog>> getUsageByProvider(
            @PathVariable String provider) {

        logger.info("Received request to fetch AI usage logs for provider: {}", provider);

        return ResponseEntity.ok(
                service.getUsageByProvider(provider)
        );
    }

    // Get provider-wise summary
    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getUsageSummary() {

        logger.info("Received request to fetch AI usage summary");

        return ResponseEntity.ok(service.getUsageSummary());
    }
}