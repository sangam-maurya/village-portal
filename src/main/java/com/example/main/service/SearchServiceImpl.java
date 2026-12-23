package com.example.main.service;

import com.example.main.entity.News;
import com.example.main.entity.VillageProblem;
import com.example.main.entity.VillageProject;
import com.example.main.payload.SearchResultDto;
import com.example.main.reposetry.NewsRepository;
import com.example.main.reposetry.VillageProblemRepository;
import com.example.main.reposetry.VillageProjectRepository;
import com.example.main.service.Interface.SearchService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class SearchServiceImpl implements SearchService {

    private final NewsRepository newsRepository;
    private final VillageProjectRepository projectRepository;
    private final VillageProblemRepository problemRepository;

    public SearchServiceImpl(
            NewsRepository newsRepository,
            VillageProjectRepository projectRepository,
            VillageProblemRepository problemRepository) {

        this.newsRepository = newsRepository;
        this.projectRepository = projectRepository;
        this.problemRepository = problemRepository;
    }

    @Override
    public List<SearchResultDto> search(String query) {

        if (query == null || query.isBlank() || query.trim().length() < 2) {
            return List.of();
        }

        String keyword = query.trim();

        List<SearchResultDto> results = new ArrayList<>();

        // Search News
        List<News> newsList =
                newsRepository
                        .findTop10ByActiveTrueAndTitleContainingIgnoreCaseOrActiveTrueAndDescriptionContainingIgnoreCaseOrActiveTrueAndCategoryContainingIgnoreCase(
                                keyword, keyword, keyword);

        newsList.forEach(news -> results.add(
                new SearchResultDto(
                        news.getId(),
                        "NEWS",
                        news.getTitle(),
                        news.getDescription(),
                        news.getCategory(),
                        null,
                        null,
                        "/news/" + news.getId()
                )
        ));

        // Search Village Projects
        List<VillageProject> projects =
                projectRepository
                        .findTop10ByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrCategoryContainingIgnoreCaseOrLocationContainingIgnoreCase(
                                keyword, keyword, keyword, keyword);

        projects.forEach(project -> results.add(
                new SearchResultDto(
                        project.getId(),
                        "PROJECT",
                        project.getTitle(),
                        project.getDescription(),
                        project.getCategory(),
                        project.getLocation(),
                        project.getStatus(),
                        "/projects/" + project.getId()
                )
        ));

        // Search Village Problems
        List<VillageProblem> problems =
                problemRepository
                        .findTop10ByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrCategoryContainingIgnoreCaseOrLocationContainingIgnoreCase(
                                keyword, keyword, keyword, keyword);

        problems.forEach(problem -> results.add(
                new SearchResultDto(
                        problem.getId(),
                        "PROBLEM",
                        problem.getTitle(),
                        problem.getDescription(),
                        problem.getCategory(),
                        problem.getLocation(),
                        problem.getStatus(),
                        "/problems/" + problem.getId()
                )
        ));

        return results.stream()
                .sorted(Comparator.comparing(
                        SearchResultDto::getTitle,
                        String.CASE_INSENSITIVE_ORDER))
                .limit(20)
                .toList();
    }
}