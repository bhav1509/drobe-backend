package com.drobe.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class DrobeBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(DrobeBackendApplication.class, args);
	}

}
