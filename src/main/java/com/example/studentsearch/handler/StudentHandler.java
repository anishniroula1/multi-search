package com.example.studentsearch.handler;

import com.example.studentsearch.annotation.Validate;
import com.example.studentsearch.dto.StudentSearchRequest;
import com.example.studentsearch.entity.Student;
import com.example.studentsearch.service.StudentService;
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

    public StudentHandler(StudentService service) {
        this.service = service;
    }

    @Validate
    public Mono<ServerResponse> searchStudents(ServerRequest request) {
        return request.bodyToMono(StudentSearchRequest.class)
            .flatMap(searchRequest -> {
                Flux<Student> students = Flux.fromIterable(service.searchStudents(searchRequest))
                    .subscribeOn(Schedulers.boundedElastic());
                return ServerResponse.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(students, Student.class);
            });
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