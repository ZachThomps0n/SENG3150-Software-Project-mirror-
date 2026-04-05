package com.project.software_project;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.Async;

import io.github.cdimascio.dotenv.Dotenv;

@Async
@SpringBootApplication
public class SoftwareProjectApplication {

	public static void main(String[] args) {
		Dotenv env = Dotenv.load();

		System.setProperty("DB_URL", env.get("DB_URL"));
		System.setProperty("DB_USERNAME", env.get("DB_USERNAME"));
		System.setProperty("DB_PASSWORD", env.get("DB_PASSWORD"));

		String syncStatus = env.get("SYNC_ENABLED");
		if (syncStatus == null) {
			syncStatus = "false";
		}

		System.setProperty("SYNC_ENABLED", syncStatus);

		System.setProperty("AWS_ACCESS_KEY", env.get("AWS_ACCESS_KEY"));
		System.setProperty("AWS_SECRET_ACCESS_KEY", env.get("AWS_SECRET_ACCESS_KEY"));
		System.setProperty("AWS_REGION", env.get("AWS_REGION"));
		System.setProperty("AWS_BUCKET", env.get("AWS_BUCKET"));

		System.setProperty("GOOGLE_CLIENT_ID", env.get("GOOGLE_CLIENT_ID"));

		System.setProperty("CANVAS_ACCESS_TOKEN", env.get("CANVAS_ACCESS_TOKEN"));

<<<<<<< HEAD
		System.setProperty("AI_SANDBOX_KEY", env.get("AI_SANDBOX_KEY"));
=======
		System.setProperty("jwt.secret", env.get("JWT_SECRET"));

>>>>>>> e22f203 (Apply JWT tokens to security configs, waiting on existing work for implementation)
		
		SpringApplication.run(SoftwareProjectApplication.class, args);
	}

}
