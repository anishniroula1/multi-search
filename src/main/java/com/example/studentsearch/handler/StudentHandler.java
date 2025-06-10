package com.example.studentsearch.handler;

import com.example.studentsearch.dto.StudentSearchRequest;
import com.example.studentsearch.entity.Student;
import com.example.studentsearch.service.StudentService;
import com.example.studentsearch.validation.ObjectValidator;
import com.example.studentsearch.validation.ValidationException;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Component
public class StudentHandler {
    private final StudentService service;
    private final ObjectValidator validationHandler;

    public StudentHandler(StudentService service, ObjectValidator validationHandler) {
        this.service = service;
        this.validationHandler = validationHandler;
    }

    public Mono<ServerResponse> searchStudents(ServerRequest request) {
        return Mono.just(request)
            .flatMap(req -> req.bodyToMono(StudentSearchRequest.class))
            .flatMap(validationHandler::validate)
            .flatMap(searchRequest -> {
                Flux<Student> students = Flux.fromIterable(service.searchStudents(searchRequest))
                    .subscribeOn(Schedulers.boundedElastic());
                return ServerResponse.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(students, Student.class);
            }).onErrorResume(ValidationException.class, e -> 
            ServerResponse.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(e.getErrors())
        );
    }

    public Mono<ServerResponse> streamStudents(ServerRequest request) {
        Flux<Student> students = Flux.fromIterable(service.getAllStudents())
            .subscribeOn(Schedulers.boundedElastic())
            .repeat()
            .delayElements(java.time.Duration.ofSeconds(1));

        return ServerResponse.ok()
            .contentType(MediaType.TEXT_EVENT_STREAM)
            .body(students, Student.class);
    }
} 