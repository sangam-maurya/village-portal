package com.example.main.controller;

import com.example.main.payload.VillageUserSignupDto;
import com.example.main.service.Interface.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/users")
@CrossOrigin(origins = "*")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/find")
    public ResponseEntity<VillageUserSignupDto> getMyData(Authentication auth) {

        String username = auth.getName();
        logger.info("Received request to fetch user data for: {}", username);

        VillageUserSignupDto dto = userService.getMyData(username);

        logger.info("User data fetched successfully for: {}", username);
        return ResponseEntity.ok(dto);
    }

    @PutMapping(
            value = "/update",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateMyData(
            Authentication auth,
            @RequestPart("user") String userJson,
            @RequestParam(value = "profileImage", required = false)
            MultipartFile profileImage) throws Exception {

        String username = auth.getName();

        logger.info("Received request to update user data for: {}", username);

        ObjectMapper objectMapper = new ObjectMapper();

        VillageUserSignupDto dto =
                objectMapper.readValue(userJson, VillageUserSignupDto.class);

        VillageUserSignupDto updatedDto =
                userService.updateMyData(username, dto, profileImage);

        logger.info("User data updated successfully for: {}", username);

        return ResponseEntity.ok("User Updated Successfully");

    }

    @DeleteMapping("/delete")
    public ResponseEntity<String> deleteMyAccount(Authentication auth) {

        String username = auth.getName();
        logger.info("Received request to delete account for: {}", username);

        userService.deleteMyAccount(username);

        logger.info("User account deleted successfully for: {}", username);

        return new ResponseEntity<>("user delete successfully ", HttpStatus.OK);
    }
}