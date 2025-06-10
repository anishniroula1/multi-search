package com.example.studentsearch.router;

import com.example.studentsearch.dto.StudentSearchRequest;
import com.example.studentsearch.entity.Student;
import com.example.studentsearch.handler.StudentHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

@Configuration
@Tag(name = "Student", description = "Student search and stream APIs")
public class StudentRouter {

    @Bean
    @RouterOperations({
        @RouterOperation(
            path = "/api/students/search",
            method = RequestMethod.POST,
            produces = MediaType.APPLICATION_JSON_VALUE,
            operation = @Operation(
                operationId = "searchStudents",
                summary = "Search students",
                description = "Search students based on provided criteria",
                requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Search criteria",
                    required = true,
                    content = @Content(schema = @Schema(implementation = StudentSearchRequest.class))
                ),
                responses = {
                    @ApiResponse(
                        responseCode = "200",
                        description = "Search results",
                        content = @Content(schema = @Schema(implementation = Student.class, type = "array"))
                    ),
                    @ApiResponse(responseCode = "400", description = "Invalid search criteria")
                }
            )
        ),
        @RouterOperation(
            path = "/api/students/all",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_NDJSON_VALUE,
            operation = @Operation(
                operationId = "allStudents",
                summary = "All students",
                description = "All students",
                responses = {
                    @ApiResponse(
                        responseCode = "200",
                        description = "Get all students",
                        content = @Content(schema = @Schema(implementation = Student.class, type = "array"))
                    )
                }
            )
        )
    })
    public RouterFunction<ServerResponse> studentRoutes(StudentHandler handler) {
        return RouterFunctions.route()
            .POST("/api/students/search", handler::searchStudents)
            .GET("/api/students/all", handler::streamStudents)
            .build();
    }
} 