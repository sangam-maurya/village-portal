package com.example.main.controller;

import com.example.main.service.CloudflareAIService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai/cloudflare")
public class CloudflareTestController {

    private final CloudflareAIService cloudflareAIService;

    public CloudflareTestController(
            CloudflareAIService cloudflareAIService) {
        this.cloudflareAIService = cloudflareAIService;
    }

    @GetMapping("/test")
    public String testCloudflare() {
        return cloudflareAIService.testCloudflare();
    }
}