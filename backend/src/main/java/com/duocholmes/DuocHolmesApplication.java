package com.duocholmes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class DuocHolmesApplication {

	public static void main(String[] args) {
		SpringApplication.run(DuocHolmesApplication.class, args);
	}
}
