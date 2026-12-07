
package com.example.main.reposetry;

import com.example.main.entity.VillageMemory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VillageMemoryRepository
        extends JpaRepository<VillageMemory, Long> {

    List<VillageMemory>
    findTop30ByUserIdAndMemoryTypeOrderByCreatedAtDesc(
            Long userId, String memoryType);

    List<VillageMemory>
    findTop30ByMemoryTypeAndUserIdIsNullOrderByCreatedAtDesc(
            String memoryType);
}
