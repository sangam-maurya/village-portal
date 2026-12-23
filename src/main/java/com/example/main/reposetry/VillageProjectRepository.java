package com.example.main.reposetry;

import com.example.main.entity.VillageProject;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VillageProjectRepository extends JpaRepository<VillageProject, Long> {
    List<VillageProject> findTop10ByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrCategoryContainingIgnoreCaseOrLocationContainingIgnoreCase(
            String title,
            String description,
            String category,
            String location
    );
}
