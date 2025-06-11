package com.example.documentsearch.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Document Search API")
                .description("""
                    A Spring Boot REST API for searching document records with flexible search criteria.
                    
                    Features:
                    - Search by document type (A, B, C) - Required
                    - Search by section names (list of values) - Required
                    - Search by document ID (exact match)
                    - Search by document size
                    - Search by content (partial match)
                    - Search by enrollment date
                    - Combined search with multiple criteria
                    
                    The database is automatically populated with sample document records on startup.
                    """)
                .version("1.0")
                )
            .servers(List.of(
                new Server()
                    .url("http://localhost:8080")
                    .description("Local development server")
            ));
    }
} 