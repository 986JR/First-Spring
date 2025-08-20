package com.famliy.family.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class FamilyApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(FamilyApiApplication.class, args);
	}
	
}
