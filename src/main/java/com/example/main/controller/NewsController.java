package com.example.main.controller;

import com.example.main.payload.NewsDto;
import com.example.main.service.Interface.NewsService;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/news")
public class NewsController {

    private static final Logger logger = LoggerFactory.getLogger(NewsController.class);

    private final NewsService newsService;
    private final ObjectMapper objectMapper;

    public NewsController(NewsService newsService, ObjectMapper objectMapper) {
        this.newsService = newsService;
        this.objectMapper = objectMapper;
    }

//    @PostMapping("/admin/news")
//    public ResponseEntity<NewsDto> createNews(
//            @Valid @RequestBody NewsDto newsDto) {
//
//        return ResponseEntity.status(HttpStatus.CREATED)
//                .body(newsService.createNews(newsDto));
//    }

    @PostMapping(value = "/admin/news", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<NewsDto> createNews(
            @RequestPart("newsDto") String newsDtoJson,
            @RequestPart(value = "newsImage", required = false) MultipartFile newsImage)
            throws Exception {

        logger.info("Received request to create news");

        NewsDto newsDto = objectMapper.readValue(newsDtoJson, NewsDto.class);

        logger.info("News DTO parsed successfully. Image attached: {}", newsImage != null && !newsImage.isEmpty());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(newsService.createNews(newsDto, newsImage));
    }

    @GetMapping("/admin/news")
    public ResponseEntity<List<NewsDto>> getAllNews() {

        logger.info("Received request to fetch all news");

        return ResponseEntity.ok(newsService.getAllNews());
    }

    @GetMapping("/admin/news/{id}")
    public ResponseEntity<NewsDto> getNewsById(
            @PathVariable long id) {

        logger.info("Received request to fetch news with ID: {}", id);

        return ResponseEntity.ok(newsService.getNewsById(id));
    }

    @PutMapping("/admin/news/{id}")
    public ResponseEntity<NewsDto> updateNews(
            @PathVariable long id,
            @RequestBody NewsDto newsDto) {

        logger.info("Received request to update news with ID: {}", id);

        return ResponseEntity.ok(
                newsService.updateNews(newsDto, id));
    }

    @DeleteMapping("/admin/news/{id}")
    public ResponseEntity<String> deleteNews(
            @PathVariable long id) {

        logger.info("Received request to delete news with ID: {}", id);

        newsService.deleteNews(id);

        logger.info("News deleted successfully with ID: {}", id);

        return new ResponseEntity<>("News deleted successfully with Id " + id, HttpStatus.OK);
    }

    @GetMapping("/news")
    public ResponseEntity<List<NewsDto>> getPublicNews() {

        logger.info("Received request to fetch published public news");

        return ResponseEntity.ok(newsService.getPublishedNews());
    }
}