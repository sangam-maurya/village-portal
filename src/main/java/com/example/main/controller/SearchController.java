package com.example.main.controller;

import com.example.main.payload.SearchResultDto;
import com.example.main.service.Interface.SearchService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/search")
@CrossOrigin
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> search(
            @RequestParam String q) {

        List<SearchResultDto> results = searchService.search(q);

        Map<String, Object> response = new HashMap<>();

        if (results.isEmpty()) {
            response.put("success", false);
            response.put("message", "No search results found for: " + q);
            response.put("data", results);

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        response.put("success", true);
        response.put("message", "Search results found successfully");
        response.put("data", results);

        return ResponseEntity.ok(response);
    }
}