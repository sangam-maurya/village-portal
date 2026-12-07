package com.example.main.controller;

import com.example.main.entity.VillageInfo;
import com.example.main.service.Interface.VillageInfoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/villages/info")
@CrossOrigin(origins = "*")
public class VillageInfoController {

    private static final Logger logger = LoggerFactory.getLogger(VillageInfoController.class);

    private final VillageInfoService service;

    public VillageInfoController(VillageInfoService service) {
        this.service = service;
    }

    @PostMapping("/create")
    public ResponseEntity<VillageInfo> createVillageInfo(@RequestBody VillageInfo villageInfo) {

        logger.info("Received request to create village information");

        VillageInfo villageInfo1 = service.createVillageInfo(villageInfo);

        logger.info("Village information created successfully");

        return ResponseEntity.ok(villageInfo1);
    }

    @GetMapping("/all")
    public ResponseEntity<List<VillageInfo>> getAllVillageInfo(String username) {

        logger.info("Received request to fetch all village information");

        List<VillageInfo> allVillageInfo = service.getAllVillageInfo();

        logger.info("Fetched {} village information records", allVillageInfo.size());

        return ResponseEntity.ok(allVillageInfo);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<VillageInfo> updateVillageInfo(
            @RequestBody VillageInfo villageInfo,
            @PathVariable long id) {

        logger.info("Received request to update village information with ID: {}", id);

        VillageInfo villageInfo1 = service.updateVillageInfo(villageInfo, id);

        logger.info("Village information updated successfully with ID: {}", id);

        return ResponseEntity.ok(villageInfo1);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteVillageInfo(@PathVariable long id) {

        logger.info("Received request to delete village information with ID: {}", id);

        service.deleteVillageInfo(id);

        logger.info("Village information deleted successfully with ID: {}", id);

        return ResponseEntity.ok("Deleted id " + id);
    }
}