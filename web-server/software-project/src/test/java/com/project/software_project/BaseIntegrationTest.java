package com.project.software_project;

import org.junit.jupiter.api.BeforeAll;
import io.github.cdimascio.dotenv.Dotenv;

public abstract class BaseIntegrationTest {

    @BeforeAll
    static void loadEnvironment() {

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
        System.setProperty("AWS_DISABLED", env.get("AWS_DISABLED"));

        System.setProperty("GOOGLE_CLIENT_ID", env.get("GOOGLE_CLIENT_ID"));
        System.setProperty("CANVAS_ACCESS_TOKEN", env.get("CANVAS_ACCESS_TOKEN"));
        System.setProperty("AI_SANDBOX_KEY", env.get("AI_SANDBOX_KEY"));
        System.setProperty("jwt.secret", env.get("JWT_SECRET"));
    }
}