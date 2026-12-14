package com.example.main.controller;

import com.example.main.payload.VillageProblemDto;
import com.example.main.payload.VillageProblemUpdateDto;
import com.example.main.service.VillageProblemServiceImpl;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v2/problems")
@CrossOrigin(origins = "*")
public class VillageProblemController {

    private static final Logger logger = LoggerFactory.getLogger(VillageProblemController.class);

    private final VillageProblemServiceImpl villageProblemService;

    public VillageProblemController(VillageProblemServiceImpl villageProblemService) {
        this.villageProblemService = villageProblemService;
    }

    // Create Problem
    @PostMapping("/create")
    public ResponseEntity<VillageProblemDto> createProblem(
            @Valid @RequestBody VillageProblemDto dto) {

        logger.info("Received request to create village problem");

        VillageProblemDto problem =
                villageProblemService.createVillageProblem(dto);

        logger.info("Village problem created successfully");

        return new ResponseEntity<>(problem, HttpStatus.CREATED);
    }

    // Get All Problems
    @GetMapping
    public ResponseEntity<List<VillageProblemDto>> getAllProblems() {

        logger.info("Received request to fetch all village problems");

        List<VillageProblemDto> problems =
                villageProblemService.getAllVillageProblems();

        logger.info("Fetched {} village problems", problems.size());

        return new ResponseEntity<>(problems, HttpStatus.OK);
    }

    // Get Problem By ID
    @GetMapping("/{id}")
    public ResponseEntity<VillageProblemDto> getProblemById(
            @PathVariable long id, Authentication authentication) {

        String username = authentication.getName();

        logger.info("Received request to fetch village problem with ID: {} for user: {}", id, username);

        VillageProblemDto problem =
                villageProblemService.getVillageProblemById(id, username);

        return new ResponseEntity<>(problem, HttpStatus.OK);
    }

    // Update Problem
    @PutMapping("/update/{id}")
    public ResponseEntity<VillageProblemDto> updateProblem(
            @PathVariable long id,
            @Valid @RequestBody VillageProblemUpdateDto dto) {

        logger.info("Received request to update village problem with ID: {}", id);

        VillageProblemDto problem =
                villageProblemService.updateVillageProblem(dto, id);

        logger.info("Village problem updated successfully with ID: {}", id);

        return new ResponseEntity<>(problem, HttpStatus.OK);
    }

    // Delete Problem
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProblem(
            @PathVariable long id) {

        logger.info("Received request to delete village problem with ID: {}", id);

        villageProblemService.deleteVillageProblem(id);

        logger.info("Village problem deleted successfully with ID: {}", id);

        return new ResponseEntity<>("Problem deleted successfully", HttpStatus.OK);
    }

    @GetMapping("/my")
    public ResponseEntity<List<VillageProblemDto>> getMyProblems(
            Authentication authentication) {

        String username = authentication.getName();

        logger.info("Received request to fetch village problems for user: {}", username);

        List<VillageProblemDto> problems =
                villageProblemService.getMyVillageProblems(username);

        logger.info("Fetched {} village problems for user: {}", problems.size(), username);

        return new ResponseEntity<>(problems, HttpStatus.OK);
    }
}