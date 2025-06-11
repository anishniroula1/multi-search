package com.example.documentsearch.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class OpenApiConfigTest {

    @Test
    void customOpenAPI_beanIsConfiguredCorrectly() {
        new ApplicationContextRunner()
            .withUserConfiguration(OpenApiConfig.class)
            .run(context -> {
                assertThat(context).hasSingleBean(OpenAPI.class);
                OpenAPI openAPI = context.getBean(OpenAPI.class);
                Info info = openAPI.getInfo();
                assertThat(info.getTitle()).isEqualTo("Document Search API");
                assertThat(info.getDescription()).contains("Spring Boot REST API for searching document records");
                assertThat(info.getDescription()).contains("Search by document type (A, B, C) - Required");
                assertThat(info.getDescription()).contains("Search by section names (list of values) - Required");
                assertThat(info.getVersion()).isEqualTo("1.0");
                assertThat(openAPI.getServers()).hasSize(1);
                Server server = openAPI.getServers().get(0);
                assertThat(server.getUrl()).isEqualTo("http://localhost:8080");
                assertThat(server.getDescription()).isEqualTo("Local development server");
            });
    }
} 