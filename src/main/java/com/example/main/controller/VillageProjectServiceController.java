package com.example.main.controller;

import com.example.main.payload.VillageProjectDto;
import com.example.main.service.Interface.VillageProjectService;
import com.example.main.service.VillageProjectServiceImpl;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("api/v2/village")
@CrossOrigin(origins = "*")
public class VillageProjectServiceController {

    private static final Logger logger = LoggerFactory.getLogger(VillageProjectServiceController.class);

    private final VillageProjectService villageProjectService;

    public VillageProjectServiceController(VillageProjectService villageProjectService) {
        this.villageProjectService = villageProjectService;
    }

    @PostMapping("/create")
    public ResponseEntity<VillageProjectDto> createAboutVillage(
            @Valid @RequestBody VillageProjectDto dto) {

        logger.info("Received request to create village project");

        VillageProjectDto villageProject = villageProjectService.createVillageProject(dto);

        logger.info("Village project created successfully");

        return new ResponseEntity<>(villageProject, HttpStatus.CREATED);
    }

    @GetMapping("/find")
    public ResponseEntity<List<VillageProjectDto>> getAboutVillage() {

        logger.info("Received request to fetch all village projects");

        List<VillageProjectDto> allVillageProjects = villageProjectService.getAllVillageProjects();

        logger.info("Fetched {} village projects", allVillageProjects.size());

        return new ResponseEntity<>(allVillageProjects, HttpStatus.OK);
    }

    @GetMapping("/byid/{id}")
    public ResponseEntity<VillageProjectDto> getAboutVillageById(@PathVariable long id) {

        logger.info("Received request to fetch village project with ID: {}", id);

        VillageProjectDto villageProjectById = villageProjectService.getVillageProjectById(id);

        return new ResponseEntity<>(villageProjectById, HttpStatus.OK);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<VillageProjectDto> updateAboutVillage(
            @PathVariable long id,
            @Valid @RequestBody VillageProjectDto dto) {

        logger.info("Received request to update village project with ID: {}", id);

        VillageProjectDto villageProjectDto = villageProjectService.updateVillageProject(dto, id);

        logger.info("Village project updated successfully with ID: {}", id);

        return new ResponseEntity<>(villageProjectDto, HttpStatus.OK);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteAboutVillage(@PathVariable long id) {

        logger.info("Received request to delete village project with ID: {}", id);

        villageProjectService.deleteVillageProject(id);

        logger.info("Village project deleted successfully with ID: {}", id);

        return new ResponseEntity<>("item deleted", HttpStatus.OK);
    }
}