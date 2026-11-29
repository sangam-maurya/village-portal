
package com.example.main.service;

import com.example.main.entity.VillageKnowledge;
import com.example.main.reposetry.VillageKnowledgeRepository;
import com.example.main.service.Interface.VillageKnowledgeService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class VillageKnowledgeServiceImpl
        implements VillageKnowledgeService {

    private final VillageKnowledgeRepository repository;

    public VillageKnowledgeServiceImpl(
            VillageKnowledgeRepository repository) {
        this.repository = repository;
    }

    @Override
    public VillageKnowledge saveKnowledge(
            VillageKnowledge knowledge) {
        return repository.save(knowledge);
    }

    @Override
    public List<VillageKnowledge> getAllKnowledge() {
        return repository.findAll();
    }

    @Override
    public Optional<VillageKnowledge> getKnowledgeById(Long id) {
        return repository.findById(id);
    }

    @Override
    public List<VillageKnowledge> getActiveKnowledge() {
        return repository.findByActiveTrue();
    }

    @Override
    public List<VillageKnowledge> getKnowledgeByCategory(
            String category) {
        return repository
                .findByCategoryIgnoreCaseAndActiveTrue(category);
    }

    @Override
    public List<VillageKnowledge> searchByTitle(String title) {
        return repository
                .findByTitleContainingIgnoreCaseAndActiveTrue(title);
    }

    @Override
    public VillageKnowledge updateKnowledge(
            Long id, VillageKnowledge knowledge) {

        VillageKnowledge existing = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Knowledge not found: " + id));

        existing.setTitle(knowledge.getTitle());
        existing.setCategory(knowledge.getCategory());
        existing.setContent(knowledge.getContent());
        existing.setKeywords(knowledge.getKeywords());
        existing.setSource(knowledge.getSource());
        existing.setActive(knowledge.isActive());

        return repository.save(existing);
    }

    @Override
    public void deleteKnowledge(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Knowledge not found: " + id);
        }

        repository.deleteById(id);
    }
    @Override
    public List<VillageKnowledge> searchRelevantKnowledge(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }

        return repository.searchRelevantKnowledge(
                keyword.trim(),
                PageRequest.of(0, 5)
        );
    }
}
