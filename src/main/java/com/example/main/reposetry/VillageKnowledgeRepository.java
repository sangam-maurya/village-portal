package com.example.main.reposetry;

import com.example.main.entity.VillageKnowledge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

@Repository
public interface VillageKnowledgeRepository
        extends JpaRepository<VillageKnowledge, Long> {

    List<VillageKnowledge> findByActiveTrue();

    List<VillageKnowledge> findByCategoryIgnoreCaseAndActiveTrue(
            String category
    );

    List<VillageKnowledge> findByTitleContainingIgnoreCaseAndActiveTrue(
            String title
    );

    @Query("""
    SELECT k FROM VillageKnowledge k
    WHERE k.active = true
    AND (
        LOWER(k.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(k.category) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(k.content) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(k.keywords) LIKE LOWER(CONCAT('%', :keyword, '%'))
    )
    ORDER BY k.updatedAt DESC
    """)
    List<VillageKnowledge> searchRelevantKnowledge(
            @Param("keyword") String keyword,
            Pageable pageable
    );
}
