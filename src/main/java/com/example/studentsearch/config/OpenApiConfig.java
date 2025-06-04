package com.example.studentsearch.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI studentSearchOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Student Search API")
                .description("""
                    A Spring Boot REST API for searching student records with flexible search criteria.
                    
                    Features:
                    - Search by name (case-insensitive partial match)
                    - Search by major (single value or list of values)
                    - Search by rank
                    - Search by city
                    - Search by GPA
                    - Combined search with multiple criteria
                    
                    The database is automatically populated with 100 sample student records on startup.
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