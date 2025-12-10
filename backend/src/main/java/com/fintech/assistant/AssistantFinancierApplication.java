package com.fintech.assistant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class AssistantFinancierApplication {

    public static void main(String[] args) {
        SpringApplication.run(AssistantFinancierApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("🏦 Assistant Financier Intelligent API");
        System.out.println("========================================");
        System.out.println("✅ Application started successfully!");
        System.out.println("📖 API Documentation: http://localhost:8080/swagger-ui.html");
        System.out.println("🔍 Health Check: http://localhost:8080/actuator/health");
        System.out.println("========================================\n");
    }
}
