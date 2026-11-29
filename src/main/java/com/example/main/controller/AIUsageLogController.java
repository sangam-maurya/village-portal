
package com.example.main.controller;

import com.example.main.entity.AIUsageLog;
import com.example.main.service.AIUsageLogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v2/village/ai-usage")
public class AIUsageLogController {

    private final AIUsageLogService service;

    public AIUsageLogController(AIUsageLogService service) {
        this.service = service;
    }

    // Save AI usage log
    @PostMapping
    public ResponseEntity<AIUsageLog> saveUsage(
            @RequestBody AIUsageLog usageLog) {

        return ResponseEntity.ok(service.saveUsage(usageLog));
    }

    // Get all AI usage logs
    @GetMapping
    public ResponseEntity<List<AIUsageLog>> getAllUsage() {

        return ResponseEntity.ok(service.getAllUsage());
    }

    // Get provider-wise usage
    @GetMapping("/provider/{provider}")
    public ResponseEntity<List<AIUsageLog>> getUsageByProvider(
            @PathVariable String provider) {

        return ResponseEntity.ok(
                service.getUsageByProvider(provider)
        );
    }

    // Get provider-wise summary
    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getUsageSummary() {

        return ResponseEntity.ok(service.getUsageSummary());
    }
}
