package com.example.main.controller;

import com.example.main.entity.VillageKnowledge;
import com.example.main.service.Interface.VillageKnowledgeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v2/village/knowledge")
public class VillageKnowledgeController {

    private static final Logger logger = LoggerFactory.getLogger(VillageKnowledgeController.class);

    private final VillageKnowledgeService service;

    public VillageKnowledgeController(
            VillageKnowledgeService service) {
        this.service = service;
    }

    // Add knowledge
    @PostMapping
    public ResponseEntity<VillageKnowledge> addKnowledge(
            @RequestBody VillageKnowledge knowledge) {

        logger.info("Received request to add village knowledge");

        return ResponseEntity.ok(
                service.saveKnowledge(knowledge));
    }

    // Get all knowledge
    @GetMapping
    public ResponseEntity<List<VillageKnowledge>> getAllKnowledge() {

        logger.info("Received request to fetch all village knowledge");

        return ResponseEntity.ok(service.getAllKnowledge());
    }

    // Get knowledge by ID
    @GetMapping("/{id}")
    public ResponseEntity<VillageKnowledge> getById(
            @PathVariable Long id) {

        logger.info("Received request to fetch village knowledge with ID: {}", id);

        return service.getKnowledgeById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Get active knowledge
    @GetMapping("/active")
    public ResponseEntity<List<VillageKnowledge>> getActiveKnowledge() {

        logger.info("Received request to fetch active village knowledge");

        return ResponseEntity.ok(service.getActiveKnowledge());
    }

    // Search by category
    @GetMapping("/category/{category}")
    public ResponseEntity<List<VillageKnowledge>> getByCategory(
            @PathVariable String category) {

        logger.info("Received request to fetch knowledge by category: {}", category);

        return ResponseEntity.ok(
                service.getKnowledgeByCategory(category));
    }

    // Search by title
    @GetMapping("/search")
    public ResponseEntity<List<VillageKnowledge>> searchByTitle(
            @RequestParam String title) {

        logger.info("Received request to search village knowledge by title");

        return ResponseEntity.ok(service.searchByTitle(title));
    }

    // Update knowledge
    @PutMapping("/{id}")
    public ResponseEntity<VillageKnowledge> updateKnowledge(
            @PathVariable Long id,
            @RequestBody VillageKnowledge knowledge) {

        logger.info("Received request to update village knowledge with ID: {}", id);

        return ResponseEntity.ok(
                service.updateKnowledge(id, knowledge));
    }

    // Delete knowledge
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteKnowledge(
            @PathVariable Long id) {

        logger.info("Received request to delete village knowledge with ID: {}", id);

        service.deleteKnowledge(id);

        logger.info("Village knowledge deleted successfully with ID: {}", id);

        return ResponseEntity.noContent().build();
    }
}