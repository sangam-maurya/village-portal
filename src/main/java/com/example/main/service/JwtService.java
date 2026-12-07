package com.example.main.service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;

@Service
public class JwtService {

    private static final Logger logger =
            LoggerFactory.getLogger(JwtService.class);

    @Value("${jwt.algorithm.key}")
    private String algorithmKey;

    @Value("${jwt.issuer}")
    private String issuer;

    @Value("${jwt.expiry.duration}")
    private int expiryTime;

    private Algorithm algorithm;

    @PostConstruct
    public void postConstruct() {
        logger.info("Initializing JWT algorithm");

        algorithm = Algorithm.HMAC256(algorithmKey);

        logger.info("JWT algorithm initialized successfully");
    }

    // ---------------- TOKEN GENERATE -------------------
    public String generateToken(String username) {

        logger.info("Generating JWT token for user: {}", username);

        String token = JWT.create()
                .withClaim("name", username)
                .withExpiresAt(new Date(System.currentTimeMillis() + expiryTime))
                .withIssuer(issuer)
                .sign(algorithm);

        logger.info("JWT token generated successfully for user: {}", username);

        return token;
    }

    // ---------------- GET USERNAME ---------------------
    public String getUsername(String token) {

        logger.debug("Extracting username from JWT token");

        DecodedJWT decodedJWT = JWT.require(algorithm)
                .withIssuer(issuer)
                .build()
                .verify(token);

        return decodedJWT.getClaim("name").asString();
    }

    // ---------------- CHECK EXPIRATION -----------------
    public boolean isTokenExpired(String token) {

        logger.debug("Checking JWT token expiration");

        DecodedJWT decodedJWT = JWT.decode(token);
        Date expiryDate = decodedJWT.getExpiresAt();

        boolean expired = expiryDate.before(new Date());

        logger.debug("JWT token expired: {}", expired);

        return expired;
    }

    // ---------------- VALIDATE TOKEN -------------------
    public boolean validateToken(String token, org.springframework.security.core.userdetails.UserDetails userDetails) {
        try {

            logger.debug("Validating JWT token for user: {}",
                    userDetails.getUsername());

            String username = getUsername(token);

            boolean valid = (username.equals(userDetails.getUsername()) // username match
                    && !isTokenExpired(token));               // not expired

            logger.debug("JWT token validation result for user {}: {}",
                    username, valid);

            return valid;

        } catch (Exception e) {

            logger.warn("JWT token validation failed: {}", e.getMessage());

            return false;
        }
    }
}