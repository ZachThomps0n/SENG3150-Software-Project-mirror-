package com.project.software_project;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import io.github.cdimascio.dotenv.Dotenv;

@SpringBootApplication
public class SoftwareProjectApplication {

	public static void main(String[] args) {
		Dotenv env = Dotenv.load();

		System.setProperty("DB_URL", env.get("DB_URL"));
		System.setProperty("DB_USERNAME", env.get("DB_USERNAME"));
		System.setProperty("DB_PASSWORD", env.get("DB_PASSWORD"));
		
		SpringApplication.run(SoftwareProjectApplication.class, args);
	}

}
