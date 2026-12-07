package com.example.main.controller;

import com.example.main.service.EmailVerificationService;
import org.apache.coyote.BadRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/verification")
@CrossOrigin(origins = "*")
public class EmailVerificationController {

    private static final Logger logger = LoggerFactory.getLogger(EmailVerificationController.class);

    private final EmailVerificationService emailVerificationService;

    public EmailVerificationController(
            EmailVerificationService emailVerificationService) {
        this.emailVerificationService = emailVerificationService;
    }

    @PostMapping("/send-otp")
    public ResponseEntity<String> sendOtp(
            @RequestParam String email) {

        logger.info("Received request to send OTP for email: {}", email);

        emailVerificationService.saveOtp(email);

        logger.info("OTP sent successfully for email: {}", email);

        return new ResponseEntity<>(
                "OTP sent successfully",
                HttpStatus.OK
        );
    }

    @PostMapping("/forget-pass")
    public ResponseEntity<?> forgetPass(@RequestParam String email,
                                        @RequestParam String otp,
                                        @RequestParam String newPassword) throws BadRequestException {

        logger.info("Received password reset request for email: {}", email);

        String result = emailVerificationService.forgetPassword(email, otp, newPassword);

        logger.info("Password reset process completed for email: {}", email);

        return new ResponseEntity<>(result, HttpStatus.OK);
    }
}