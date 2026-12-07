package com.example.main.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

@Service
public class OtpHashService {

    private static final Logger logger =
            LoggerFactory.getLogger(OtpHashService.class);

    @Value("${otp.hash.secret}")
    private String secret;

    public String hashOtp(String otp) {
        try {
            logger.info("OTP hashing process started");

            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec key = new SecretKeySpec(
                    secret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );

            mac.init(key);

            byte[] hash = mac.doFinal(
                    otp.getBytes(StandardCharsets.UTF_8)
            );

            logger.info("OTP hashing completed successfully");

            return HexFormat.of().formatHex(hash);

        } catch (Exception e) {
            logger.error("Unable to hash OTP", e);
            throw new IllegalStateException("Unable to hash OTP", e);
        }
    }
}