package com.example.studentsearch.router;

import com.example.studentsearch.handler.StudentHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

@Configuration
public class StudentRouter {
    
    @Bean
    public RouterFunction<ServerResponse> studentRoutes(StudentHandler handler) {
        return RouterFunctions.route()
            .POST("/api/students/search", handler::searchStudents)
            .GET("/api/students/stream", handler::streamStudents)
            .build();
    }
} 