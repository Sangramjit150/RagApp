package com.sangramjit.RagApp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@ConfigurationPropertiesScan
public class RagAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(RagAppApplication.class, args);
	}

}
