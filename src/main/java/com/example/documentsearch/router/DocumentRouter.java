package com.example.documentsearch.router;

import com.example.documentsearch.dto.DocumentSearchRequest;
import com.example.documentsearch.entity.Document;
import com.example.documentsearch.handler.DocumentHandler;
import io.swagger.v3.oas.annotations.Operation;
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
@Tag(name = "Document", description = "Document search and stream APIs")
public class DocumentRouter {

    @Bean
    @RouterOperations({
        @RouterOperation(
            path = "/api/documents/search",
            method = RequestMethod.POST,
            produces = MediaType.APPLICATION_JSON_VALUE,
            operation = @Operation(
                operationId = "searchDocuments",
                summary = "Search documents",
                description = "Search documents based on provided criteria",
                requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Search criteria",
                    required = true,
                    content = @Content(schema = @Schema(implementation = DocumentSearchRequest.class))
                ),
                responses = {
                    @ApiResponse(
                        responseCode = "200",
                        description = "Search results",
                        content = @Content(schema = @Schema(implementation = Document.class, type = "array"))
                    ),
                    @ApiResponse(responseCode = "400", description = "Invalid search criteria")
                }
            )
        ),
        @RouterOperation(
            path = "/api/documents/all",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE,
            operation = @Operation(
                operationId = "allDocuments",
                summary = "All documents",
                description = "Get all documents",
                responses = {
                    @ApiResponse(
                        responseCode = "200",
                        description = "List of all documents",
                        content = @Content(schema = @Schema(implementation = Document.class, type = "array"))
                    )
                }
            )
        )
    })
    public RouterFunction<ServerResponse> documentRoutes(DocumentHandler handler) {
        return RouterFunctions.route()
            .POST("/api/documents/search", handler::searchDocuments)
            .GET("/api/documents/all", handler::streamDocuments)
            .build();
    }
} 