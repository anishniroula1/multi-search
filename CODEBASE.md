# Student Search Application

A Spring Boot application that provides a flexible search API for student records with reactive endpoints.

## Project Structure

```
src/main/java/com/example/studentsearch/
├── StudentSearchApplication.java
├── config/
│   ├── DataInitializer.java      # Initializes sample student data
│   ├── GlobalErrorHandler.java   # Global error handling
│   └── OpenApiConfig.java        # OpenAPI/Swagger documentation
├── dto/
│   ├── ErrorResponse.java        # Error response structure
│   └── StudentSearchRequest.java # Search request DTO
├── entity/
│   └── Student.java             # Student entity
├── handler/
│   └── StudentHandler.java      # Reactive request handlers
├── repository/
│   └── StudentRepository.java   # JPA repository
├── router/
│   └── StudentRouter.java       # Route definitions
├── service/
│   └── StudentService.java      # Business logic
├── specification/
│   ├── PredicateBuilder.java    # Dynamic predicate builder
│   └── StudentSpecification.java # Search specification
└── validation/
    └── ObjectValidator.java     # Request validation
```

## Code Documentation

### Main Application

#### StudentSearchApplication.java
```java
package com.example.studentsearch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class StudentSearchApplication {
    public static void main(String[] args) {
        SpringApplication.run(StudentSearchApplication.class, args);
    }
}
```

### Configuration

#### DataInitializer.java
```java
package com.example.studentsearch.config;

import com.example.studentsearch.entity.Student;
import com.example.studentsearch.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;

@Configuration
public class DataInitializer {
    private static final String[] MAJORS = {
        "Computer Science", "Mathematics", "Physics", "Chemistry", "Biology",
        "Engineering", "Business", "Economics", "Psychology", "History"
    };

    private static final String[] CITIES = {
        "New York", "Los Angeles", "Chicago", "Houston", "Phoenix",
        "Philadelphia", "San Antonio", "San Diego", "Dallas", "San Jose"
    };

    private static final String[] FIRST_NAMES = {
        "John", "Emma", "Michael", "Sophia", "William",
        "Olivia", "James", "Ava", "Alexander", "Isabella"
    };

    private static final String[] LAST_NAMES = {
        "Smith", "Johnson", "Williams", "Brown", "Jones",
        "Garcia", "Miller", "Davis", "Rodriguez", "Martinez"
    };

    @Bean
    CommandLineRunner initData(StudentRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                Random random = new Random();
                List<Student> students = new java.util.ArrayList<>();

                for (int i = 1; i <= 100; i++) {
                    String firstName = FIRST_NAMES[random.nextInt(FIRST_NAMES.length)];
                    String lastName = LAST_NAMES[random.nextInt(LAST_NAMES.length)];
                    
                    int year = 2020 + random.nextInt(5);
                    int month = 1 + random.nextInt(12);
                    int day = 1 + random.nextInt(28);
                    LocalDate enrolledDate = LocalDate.of(year, month, day);

                    Student student = new Student(
                        null,
                        firstName + " " + lastName,
                        i,
                        MAJORS[random.nextInt(MAJORS.length)],
                        CITIES[random.nextInt(CITIES.length)],
                        2.0 + (random.nextDouble() * 2.0),
                        enrolledDate
                    );
                    students.add(student);
                }

                repository.saveAll(students);
            }
        };
    }
}
```

#### GlobalErrorHandler.java
```java
package com.example.studentsearch.config;

import com.example.studentsearch.dto.ErrorResponse;
import com.example.studentsearch.validation.ObjectValidator.ValidationError;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
@Order(-2)
public class GlobalErrorHandler implements ErrorWebExceptionHandler {
    private final ObjectMapper objectMapper;

    public GlobalErrorHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        ServerHttpResponse response = exchange.getResponse();
        
        if (response.isCommitted()) {
            return Mono.error(ex);
        }

        try {
            if (ex instanceof ValidationError validationError) {
                response.setStatusCode(HttpStatus.BAD_REQUEST);
                response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
                
                String errorJson = objectMapper.writeValueAsString(validationError.getErrorResponse());
                DataBufferFactory bufferFactory = response.bufferFactory();
                DataBuffer buffer = bufferFactory.wrap(errorJson.getBytes());
                return response.writeWith(Mono.just(buffer));
            }

            if (ex instanceof ResponseStatusException statusEx) {
                response.setStatusCode(statusEx.getStatusCode());
                response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
                
                ErrorResponse errorResponse = ErrorResponse.builder()
                    .error(HttpStatus.valueOf(statusEx.getStatusCode().value()).getReasonPhrase())
                    .statusCode(statusEx.getStatusCode().value())
                    .message(statusEx.getReason())
                    .build();
                
                String errorJson = objectMapper.writeValueAsString(errorResponse);
                DataBufferFactory bufferFactory = response.bufferFactory();
                DataBuffer buffer = bufferFactory.wrap(errorJson.getBytes());
                return response.writeWith(Mono.just(buffer));
            }

            ErrorResponse errorResponse = ErrorResponse.builder()
                .error(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase())
                .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message("An unexpected error occurred")
                .build();

            response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR);
            response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
            String errorJson = objectMapper.writeValueAsString(errorResponse);
            DataBufferFactory bufferFactory = response.bufferFactory();
            DataBuffer buffer = bufferFactory.wrap(errorJson.getBytes());
            return response.writeWith(Mono.just(buffer));
        } catch (Exception e) {
            return Mono.error(e);
        }
    }
}
```

#### OpenApiConfig.java
```java
package com.example.studentsearch.config;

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
```

### DTOs

#### ErrorResponse.java
```java
package com.example.studentsearch.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {
    private String error;
    private int statusCode;
    private String message;
    private Map<String, String> errors;
}
```

#### StudentSearchRequest.java
```java
package com.example.studentsearch.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "Request object for searching students")
public class StudentSearchRequest {
    @NotNull(message = "Rank is required")
    @Schema(description = "Student's rank (exact match)", example = "1")
    private Integer rank;

    @NotNull(message = "Name is required")
    @Schema(description = "Student's name (case-insensitive partial match)", example = "John")
    private String name;

    @Schema(description = "Student's city (case-insensitive partial match)", example = "New York")
    private String city;

    @Schema(description = "Student's major(s) - list of values for case-insensitive partial match", 
            example = "[\"Computer Science\", \"Mathematics\"]")
    private List<String> majors;

    @Schema(description = "Minimum GPA value (inclusive)", example = "3.0")
    private Double gpaMin;

    @Schema(description = "Maximum GPA value (inclusive)", example = "4.0")
    private Double gpaMax;

    @Schema(description = "Start date of enrollment range (inclusive)", example = "2023-01-01")
    private LocalDate enrolledDateFrom;

    @Schema(description = "End date of enrollment range (inclusive)", example = "2023-12-31")
    private LocalDate enrolledDateTo;
}
```

### Entity

#### Student.java
```java
package com.example.studentsearch.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldNameConstants;
import java.time.LocalDate;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "students")
@FieldNameConstants
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Integer rank;

    @Column(nullable = false)
    private String major;

    private String city;
    private Double gpa;

    @Column(name = "enrolled_date", nullable = false)
    @Temporal(TemporalType.DATE)
    private LocalDate enrolledDate;
}
```

### Handler

#### StudentHandler.java
```java
package com.example.studentsearch.handler;

import com.example.studentsearch.dto.StudentSearchRequest;
import com.example.studentsearch.entity.Student;
import com.example.studentsearch.service.StudentService;
import com.example.studentsearch.validation.ObjectValidator;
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
```

### Repository

#### StudentRepository.java
```java
package com.example.studentsearch.repository;

import com.example.studentsearch.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long>, JpaSpecificationExecutor<Student> {
}
```

### Router

#### StudentRouter.java
```java
package com.example.studentsearch.router;

import com.example.studentsearch.dto.StudentSearchRequest;
import com.example.studentsearch.entity.Student;
import com.example.studentsearch.handler.StudentHandler;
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
            produces = MediaType.APPLICATION_JSON_VALUE,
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
```

### Service

#### StudentService.java
```java
package com.example.studentsearch.service;

import com.example.studentsearch.dto.StudentSearchRequest;
import com.example.studentsearch.entity.Student;
import com.example.studentsearch.repository.StudentRepository;
import com.example.studentsearch.specification.StudentSpecification;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class StudentService {
    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public List<Student> searchStudents(StudentSearchRequest request) {
        Specification<Student> spec = StudentSpecification.build(request);
        return repository.findAll(spec);
    }

    public List<Student> getAllStudents() {
        return repository.findAll();
    }
}
```

### Specification

#### PredicateBuilder.java
```java
package com.example.studentsearch.specification;

import jakarta.persistence.criteria.*;
import java.util.List;
import java.time.LocalDate;

public class PredicateBuilder {
    private final List<Predicate> predicates;
    private final CriteriaBuilder cb;
    private final Root<?> root;

    public PredicateBuilder(List<Predicate> predicates, CriteriaBuilder cb, Root<?> root) {
        this.predicates = predicates;
        this.cb = cb;
        this.root = root;
    }

    public <T> Path<T> get(String field) {
        return root.get(field);
    }

    public void addEqualIfPresent(String field, Object value) {
        if (value != null) {
            predicates.add(cb.equal(get(field), value));
        }
    }

    public void addLikeIfPresent(String field, String value) {
        if (value != null && !value.isEmpty()) {
            predicates.add(cb.like(cb.lower(get(field)), "%" + value.toLowerCase() + "%"));
        }
    }

    public void addInIfPresent(String field, List<String> values) {
        if (values != null && !values.isEmpty()) {
            predicates.add(get(field).in(values));
        }
    }

    public void addBetweenIfPresent(String field, Double min, Double max) {
        if (min != null && max != null) {
            predicates.add(cb.between(get(field), min, max));
        } else if (min != null) {
            predicates.add(cb.greaterThanOrEqualTo(get(field), min));
        } else if (max != null) {
            predicates.add(cb.lessThanOrEqualTo(get(field), max));
        }
    }

    public void addDateRangeIfPresent(String field, LocalDate from, LocalDate to) {
        if (from != null && to != null) {
            predicates.add(cb.between(get(field), from, to));
        } else if (from != null) {
            predicates.add(cb.greaterThanOrEqualTo(get(field), from));
        } else if (to != null) {
            predicates.add(cb.lessThanOrEqualTo(get(field), to));
        }
    }
}
```

#### StudentSpecification.java
```java
package com.example.studentsearch.specification;

import com.example.studentsearch.dto.StudentSearchRequest;
import com.example.studentsearch.entity.Student;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.*;
import java.util.*;

public class StudentSpecification {
    private StudentSpecification() {} // Prevent instantiation

    public static Specification<Student> build(StudentSearchRequest request) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            PredicateBuilder builder = new PredicateBuilder(predicates, cb, root);

            // Required fields
            builder.addEqualIfPresent(Student.Fields.rank, request.getRank());
            builder.addLikeIfPresent(Student.Fields.name, request.getName());

            // Optional fields
            builder.addLikeIfPresent(Student.Fields.city, request.getCity());
            builder.addInIfPresent(Student.Fields.major, request.getMajors());

            // Range fields
            builder.addBetweenIfPresent(Student.Fields.gpa, 
                request.getGpaMin(), request.getGpaMax());
            
            builder.addDateRangeIfPresent(Student.Fields.enrolledDate, 
                request.getEnrolledDateFrom(), request.getEnrolledDateTo());

            // Add order by rank
            query.orderBy(cb.asc(root.get(Student.Fields.rank)));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
```

### Validation

#### ObjectValidator.java
```java
package com.example.studentsearch.validation;

import com.example.studentsearch.dto.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Component
public class ObjectValidator {
    private static final Logger log = LoggerFactory.getLogger(ObjectValidator.class);
    private final Validator validator;
    private final ObjectMapper objectMapper;

    public ObjectValidator(Validator validator, ObjectMapper objectMapper) {
        this.validator = validator;
        this.objectMapper = objectMapper;
    }

    public <T> Mono<T> validate(T obj) {
        log.debug("Validating object: {}", obj);
        Set<?> violations = validator.validate(obj);
        log.debug("Found {} violations", violations.size());
        
        if (!violations.isEmpty()) {
            Map<String, String> errors = new HashMap<>();
            violations.forEach(violation -> {
                ConstraintViolation<?> cv = (ConstraintViolation<?>) violation;
                String field = cv.getPropertyPath().toString();
                String message = cv.getMessage();
                log.debug("Validation error - field: {}, message: {}", field, message);
                errors.put(field, message);
            });
            log.debug("Validation failed with errors: {}", errors);

            ErrorResponse errorResponse = ErrorResponse.builder()
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .message(errors.values().iterator().next())
                .errors(errors)
                .build();

            return Mono.error(() -> new ValidationError(errorResponse));
        }
        
        log.debug("Validation passed for object: {}", obj);
        return Mono.just(obj);
    }

    public static class ValidationError extends RuntimeException {
        private final ErrorResponse errorResponse;

        public ValidationError(ErrorResponse errorResponse) {
            super(errorResponse.getMessage());
            this.errorResponse = errorResponse;
        }

        public ErrorResponse getErrorResponse() {
            return errorResponse;
        }
    }
}
```

## Getting Started

1. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```

2. Access the API documentation:
   ```
   http://localhost:8080/swagger-ui.html
   ```

3. Sample search request:
   ```json
   {
     "rank": 1,
     "name": "John",
     "city": "New York",
     "majors": ["Computer Science"],
     "gpaMin": 3.5,
     "gpaMax": 4.0,
     "enrolledDateFrom": "2023-01-01",
     "enrolledDateTo": "2023-12-31"
   }
   ``` 