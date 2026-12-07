package com.example.main.service;

import com.example.main.entity.VillageKnowledge;
import com.example.main.reposetry.VillageKnowledgeRepository;
import com.example.main.service.Interface.VillageKnowledgeService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

@Service
public class VillageKnowledgeServiceImpl
        implements VillageKnowledgeService {

    private static final Logger logger =
            LoggerFactory.getLogger(VillageKnowledgeServiceImpl.class);

    private final VillageKnowledgeRepository repository;
     public VillageKnowledgeServiceImpl(
            VillageKnowledgeRepository repository) {
        this.repository = repository;
    }

    @Override
    public VillageKnowledge saveKnowledge(
            VillageKnowledge knowledge) {

        logger.info("Saving village knowledge: {}", knowledge.getTitle());
        return repository.save(knowledge);
    }

    @Override
    public List<VillageKnowledge> getAllKnowledge() {
        logger.info("Fetching all village knowledge");
        return repository.findAll();
    }

    @Override
    public Optional<VillageKnowledge> getKnowledgeById(Long id) {
        logger.info("Fetching village knowledge by ID: {}", id);
        return repository.findById(id);
    }

    @Override
    public List<VillageKnowledge> getActiveKnowledge() {
        logger.info("Fetching all active village knowledge");
        return repository.findByActiveTrue();
    }

    @Override
    public List<VillageKnowledge> getKnowledgeByCategory(
            String category) {

        logger.info("Fetching active knowledge by category: {}", category);
        return repository
                .findByCategoryIgnoreCaseAndActiveTrue(category);
    }

    @Override
    public List<VillageKnowledge> searchByTitle(String title) {

        logger.info("Searching village knowledge by title: {}", title);
        return repository
                .findByTitleContainingIgnoreCaseAndActiveTrue(title);
    }

    @Override
    public VillageKnowledge updateKnowledge(
            Long id, VillageKnowledge knowledge) {

        logger.info("Updating village knowledge with ID: {}", id);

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

        logger.info("Deleting village knowledge with ID: {}", id);

        if (!repository.existsById(id)) {
            logger.warn("Village knowledge not found with ID: {}", id);
            throw new RuntimeException("Knowledge not found: " + id);
        }

        repository.deleteById(id);
        logger.info("Village knowledge deleted successfully. ID: {}", id);
    }

    @Override
    public List<VillageKnowledge> searchRelevantKnowledge(String keyword) {

        logger.info("Searching relevant village knowledge");

        if (keyword == null || keyword.isBlank()) {
            logger.warn("Search keyword is empty or null");
            return List.of();
        }

        return repository.searchRelevantKnowledge(
                keyword.trim(),
                PageRequest.of(0, 5)
        );
    }
}