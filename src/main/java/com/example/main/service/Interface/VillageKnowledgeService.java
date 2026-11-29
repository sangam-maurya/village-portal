package com.example.main.service.Interface;

import com.example.main.entity.VillageKnowledge;

import java.util.List;
import java.util.Optional;

public interface VillageKnowledgeService {

    VillageKnowledge saveKnowledge(VillageKnowledge knowledge);

    List<VillageKnowledge> getAllKnowledge();

    Optional<VillageKnowledge> getKnowledgeById(Long id);

    List<VillageKnowledge> getActiveKnowledge();

    List<VillageKnowledge> getKnowledgeByCategory(String category);

    List<VillageKnowledge> searchByTitle(String title);

    VillageKnowledge updateKnowledge(
            Long id,
            VillageKnowledge knowledge
    );

    void deleteKnowledge(Long id);
    List<VillageKnowledge> searchRelevantKnowledge(String keyword);
}
