
package com.example.main.controller;

import com.example.main.entity.VillageKnowledge;
import com.example.main.service.Interface.VillageKnowledgeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v2/village/knowledge")
public class VillageKnowledgeController {

    private final VillageKnowledgeService service;

    public VillageKnowledgeController(
            VillageKnowledgeService service) {
        this.service = service;
    }

    // Add knowledge
    @PostMapping
    public ResponseEntity<VillageKnowledge> addKnowledge(
            @RequestBody VillageKnowledge knowledge) {

        return ResponseEntity.ok(
                service.saveKnowledge(knowledge));
    }

    // Get all knowledge
    @GetMapping
    public ResponseEntity<List<VillageKnowledge>> getAllKnowledge() {
        return ResponseEntity.ok(service.getAllKnowledge());
    }

    // Get knowledge by ID
    @GetMapping("/{id}")
    public ResponseEntity<VillageKnowledge> getById(
            @PathVariable Long id) {

        return service.getKnowledgeById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Get active knowledge
    @GetMapping("/active")
    public ResponseEntity<List<VillageKnowledge>> getActiveKnowledge() {
        return ResponseEntity.ok(service.getActiveKnowledge());
    }

    // Search by category
    @GetMapping("/category/{category}")
    public ResponseEntity<List<VillageKnowledge>> getByCategory(
            @PathVariable String category) {

        return ResponseEntity.ok(
                service.getKnowledgeByCategory(category));
    }

    // Search by title
    @GetMapping("/search")
    public ResponseEntity<List<VillageKnowledge>> searchByTitle(
            @RequestParam String title) {

        return ResponseEntity.ok(service.searchByTitle(title));
    }

    // Update knowledge
    @PutMapping("/{id}")
    public ResponseEntity<VillageKnowledge> updateKnowledge(
            @PathVariable Long id,
            @RequestBody VillageKnowledge knowledge) {

        return ResponseEntity.ok(
                service.updateKnowledge(id, knowledge));
    }

    // Delete knowledge
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteKnowledge(
            @PathVariable Long id) {

        service.deleteKnowledge(id);
        return ResponseEntity.noContent().build();
    }
}
