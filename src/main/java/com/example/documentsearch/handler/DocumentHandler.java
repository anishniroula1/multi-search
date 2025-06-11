package com.example.documentsearch.handler;

import com.example.documentsearch.dto.DocumentSearchRequest;
import com.example.documentsearch.entity.Document;
import com.example.documentsearch.service.DocumentService;
import com.example.documentsearch.validation.ObjectValidator;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Component
public class DocumentHandler {
    private final DocumentService service;
    private final ObjectValidator validationHandler;

    public DocumentHandler(DocumentService service, ObjectValidator validationHandler) {
        this.service = service;
        this.validationHandler = validationHandler;
    }

    public Mono<ServerResponse> searchDocuments(ServerRequest request) {
        return Mono.just(request)
            .flatMap(req -> req.bodyToMono(DocumentSearchRequest.class))
            .flatMap(validationHandler::validate)
            .flatMap(searchRequest -> {
                Flux<Document> documents = Flux.fromIterable(service.searchDocuments(searchRequest))
                    .subscribeOn(Schedulers.boundedElastic());
                return ServerResponse.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(documents, Document.class);
            });
    }

    public Mono<ServerResponse> streamDocuments(ServerRequest request) {
        Flux<Document> documents = Flux.fromIterable(service.getAllDocuments());

        return ServerResponse.ok()
            .contentType(MediaType.TEXT_EVENT_STREAM)
            .body(documents, Document.class);
    }
} 