package com.example.main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.bcrypt.BCrypt;

import java.util.concurrent.ThreadLocalRandom;

@SpringBootApplication
public class VillagePortalBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(VillagePortalBackendApplication.class, args);
	}
}
