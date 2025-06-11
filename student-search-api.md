# Document Dynamic Search API - Spring Boot + JPA Specification

## Overview

This API enables flexible, reusable, and extensible dynamic search functionality for the `Document` entity using Spring Boot, PostgreSQL, and the JPA Criteria Specification API. It supports searching by required and optional fields using operations such as:

- `equals`
- `like`
- `in`
- `between`
- `date range`

## Use Case

We often need a search API where:
- Some fields are mandatory (e.g., `documentType`, `sectionNames`)
- Others are optional (`documentId`, `content`, `documentSize`, etc.)
- Fields can have different types of filtering logic (`like` for content, `in` for section names, `equals` for document type)

This solution provides a scalable way to handle all that with minimal if-else logic.

## Benefits of Dynamic Search

1. **Efficient Database Queries**
   - Uses JPA Criteria API to build optimized SQL queries
   - Only includes conditions for non-null search parameters
   - Reduces database load by avoiding unnecessary joins or conditions

2. **Flexible Search Patterns**
   - Supports both AND (all criteria must match) and OR (any criteria can match) operations
   - Allows searching across multiple document types and sections simultaneously
   - Enables partial text matching within document content

3. **Type-Safe and Maintainable**
   - Leverages Java's type system to prevent runtime errors
   - Centralizes search logic in specification classes
   - Makes it easy to add new search criteria without modifying existing code

4. **Performance Optimization**
   - Builds dynamic queries based on provided criteria
   - Avoids N+1 query problems through proper join handling
   - Supports pagination and sorting for large result sets

5. **Business Value**
   - Enables quick document retrieval in large document management systems
   - Supports complex search scenarios like finding documents by type, section, and content
   - Facilitates compliance and audit requirements through comprehensive search capabilities

## Features

| Feature                      | Description                                                                 |
|-----------------------------|-----------------------------------------------------------------------------|
| `documentType` (required)   | Must be provided, used as base filter using `equals`                        |
| `sectionNames` (required)   | List of sections to search for, using `IN` clause                           |
| `documentId`                | Optional ID filter using exact `equals` match                               |
| `content`                   | Optional text search using case-insensitive `LIKE`                          |
| `documentSize`              | Optional size filter using `equals` or range                                |
| `enrolledDate`              | Optional date filter using exact match or range                             |

## Technical Design

### 1. Entity: Document.java
Includes all relevant fields such as `documentId`, `documentType`, `sectionName`, `documentSize`, `content`, and `enrolledDate`.

### 2. DTO: DocumentSearchRequest.java
Accepts dynamic search input. Validates required fields with `@NotNull` and `@NotEmpty`.

### 3. PredicateBuilder.java
Centralized, reusable helper class with methods for building predicates:
```java
addEqualIfPresent(...)
addLikeIfPresent(...)
addInIfPresent(...)
addBetweenIfPresent(...)
addDateRangeIfPresent(...)
```

### 4. DocumentSpecification.java
Constructs a dynamic query using the PredicateBuilder. Only appends conditions for non-null fields.

## Reusability

- Just drop `PredicateBuilder` and `DocumentSpecification` into any project
- Use a similar `SearchRequest` DTO per entity
- Generic enough to scale across most domain objects

## Pros

- Clean logic (no long if-else chains)
- Reusable for any entity
- Easy to extend with other operators (NOT IN, OR, etc.)
- Centralized error handling with proper validation messages
- Test-friendly due to isolated logic per component
- Supports both AND and OR search patterns
- Type-safe predicate building
- Efficient database query generation

## Cons

- Slightly more boilerplate for new entities (DTO + spec)
- Doesn't support nested entity search out-of-the-box
- Requires understanding of JPA Criteria API

## Example Search JSON

```json
{
  "documentType": "A",
  "sectionNames": ["Affirmative", "Part B"],
  "documentId": 1,
  "content": "contract terms",
  "documentSize": 2.5,
  "enrolledDate": "2024-03-20"
}
```

## Validation & Error Handling

- `documentType` and `sectionNames` are required. If missing, returns 400 with:
```json
{
  "documentType": "Document type is required",
  "sectionNames": "At least one section name is required"
}
```

- All validations handled by `@Validated` + global `@ControllerAdvice`

## Future Enhancements

- Add `sort`, `page`, `size` parameters
- Swagger/OpenAPI documentation
- Export results to CSV
- Dynamic query builder UI
- Support for full-text search
- Caching layer for frequent searches
- Search result highlighting
- Search analytics and metrics

## File Structure

```
└── document-search-api/
    ├── entity/
    │   └── Document.java
    ├── dto/
    │   └── DocumentSearchRequest.java
    ├── spec/
    │   ├── PredicateBuilder.java
    │   ├── DocumentSpecification.java
    │   └── OrDocumentSpecification.java
    ├── controller/
    │   └── DocumentController.java
    ├── service/
    │   └── DocumentService.java
    └── exception/
        └── GlobalExceptionHandler.java
```

## Related Tools

- Spring Boot 3.x
- JPA Specification API
- Jakarta Validation
- PostgreSQL 15+
- OpenAPI/Swagger
- JUnit 5
- Mockito

## Suggested Tests

| Test Type              | What to Test                            |
|------------------------|------------------------------------------|
| Unit Tests             | PredicateBuilder & Specification logic   |
| Integration Tests      | Full API call with various filters       |
| Validation Tests       | Missing required fields, invalid data    |
| Performance Tests      | Query execution time with large datasets |

## Questions?

Feel free to tag @dev-team or @anish.niroula for questions, improvements, or PR discussions.

## Performance Optimization

### Traditional JPA Methods vs Dynamic Search

#### Traditional Approach
```java
// Repository with multiple specific methods
public interface DocumentRepository extends JpaRepository<Document, Long> {
    // Basic search
    List<Document> findByDocumentTypeAndSectionNameIn(String type, List<String> sections);
    
    // Adding more criteria
    List<Document> findByDocumentTypeAndSectionNameInAndDocumentSize(
        String type, List<String> sections, Double size);
    
    // Adding content search
    List<Document> findByDocumentTypeAndSectionNameInAndDocumentSizeAndContentContaining(
        String type, List<String> sections, Double size, String content);
    
    // Adding date range
    List<Document> findByDocumentTypeAndSectionNameInAndDocumentSizeAndContentContainingAndEnrolledDateBetween(
        String type, List<String> sections, Double size, String content, 
        LocalDate startDate, LocalDate endDate);
}
```

Problems with Traditional Approach:
1. **Method Explosion**: Each combination of search criteria requires a new method
2. **Code Duplication**: Similar query logic is repeated across methods
3. **Maintenance Overhead**: Adding new search criteria requires new methods
4. **Runtime Performance**: 
   - Each method creates a separate query plan in the database
   - Database must maintain multiple query plans
   - No query reuse across different search combinations

#### Dynamic Search Approach
```java
// Single repository method using Specification
public interface DocumentRepository extends JpaRepository<Document, Long>, 
    JpaSpecificationExecutor<Document> {
    // All search functionality through Specification
}

// Dynamic query building
public class DocumentSpecification {
    public static Specification<Document> build(DocumentSearchRequest request) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            // Only add conditions for non-null fields
            if (request.getDocumentType() != null) {
                predicates.add(cb.equal(root.get("documentType"), 
                    request.getDocumentType()));
            }
            if (request.getSectionNames() != null) {
                predicates.add(root.get("sectionName")
                    .in(request.getSectionNames()));
            }
            // ... other conditions added dynamically
        };
    }
}
```

Benefits of Dynamic Search:

1. **Query Plan Optimization**
   - Database creates and caches a single query plan
   - Query plan adapts based on provided criteria
   - Better query plan reuse across different search combinations
   - Reduced database load for query plan management

2. **Memory Efficiency**
   - No method explosion in repository interface
   - Single implementation handles all search combinations
   - Reduced memory footprint in application
   - Better JVM optimization due to code reuse

3. **N+1 Problem Prevention**
   - Traditional approach:
     ```java
     // N+1 problem with traditional methods
     List<Document> docs = repository.findByDocumentType("A");
     for (Document doc : docs) {
         // Each access to related entities causes a new query
         doc.getRelatedEntities(); // N additional queries
     }
     ```
   - Dynamic approach:
     ```java
     // Single query with joins when needed
     Specification<Document> spec = (root, query, cb) -> {
         if (needsRelatedEntities) {
             root.fetch("relatedEntities", JoinType.LEFT);
         }
         return cb.equal(root.get("documentType"), "A");
     };
     ```

4. **Readability and Maintainability**
   - Traditional approach:
     ```java
     // Complex if-else chain
     public List<Document> searchDocuments(SearchRequest request) {
         if (request.getType() != null && request.getSections() != null) {
             if (request.getSize() != null) {
                 if (request.getContent() != null) {
                     return repository.findByDocumentTypeAndSectionNameInAndDocumentSizeAndContentContaining(
                         request.getType(), request.getSections(), 
                         request.getSize(), request.getContent());
                 }
                 return repository.findByDocumentTypeAndSectionNameInAndDocumentSize(
                     request.getType(), request.getSections(), request.getSize());
             }
             return repository.findByDocumentTypeAndSectionNameIn(
                 request.getType(), request.getSections());
         }
         // ... more nested if-else
     }
     ```
   - Dynamic approach:
     ```java
     // Clean, declarative code
     public List<Document> searchDocuments(SearchRequest request) {
         return repository.findAll(DocumentSpecification.build(request));
     }
     ```

5. **Performance Metrics**
   - Traditional approach:
     - O(n) methods for n search criteria combinations
     - Each method requires separate database query plan
     - Higher memory usage for method definitions:
       ```java
       // Each of these methods consumes memory in the JVM:
       // 1. Method metadata (name, parameters, return type)
       // 2. Compiled bytecode
       // 3. JPA query metadata
       // 4. Method references in the repository interface
       List<Document> findByDocumentTypeAndSectionNameIn(...);
       List<Document> findByDocumentTypeAndSectionNameInAndDocumentSize(...);
       List<Document> findByDocumentTypeAndSectionNameInAndDocumentSizeAndContentContaining(...);
       List<Document> findByDocumentTypeAndSectionNameInAndDocumentSizeAndContentContainingAndEnrolledDateBetween(...);
       // For 5 search criteria, you need 2^5 - 1 = 31 methods!
       // Each method adds to the permanent generation (PermGen) memory
       ```
     - More complex code paths for maintenance
   
   - Dynamic approach:
     - O(1) methods regardless of search criteria:
       ```java
       // Only one method definition, regardless of search criteria:
       List<Document> findAll(Specification<Document> spec);
       
       // The specification is created at runtime and doesn't
       // contribute to permanent memory usage
       Specification<Document> spec = DocumentSpecification.build(request);
       ```
     - Single, optimized query plan
     - Lower memory footprint:
       - One method definition instead of many
       - No permanent storage of query metadata
       - Runtime-only specification objects
       - Better garbage collection of unused specifications
     - Simpler, more maintainable code

6. **Query Execution Time**
   - Traditional: 
     - Each method combination creates a new query
     - Database must parse and plan each query separately
     - Higher overhead for query preparation
   
   - Dynamic:
     - Query structure is built once and reused
     - Database can optimize the query plan
     - Parameters are bound efficiently
     - Better query cache utilization

7. **Scalability**
   - Traditional:
     - Adding new search criteria requires new methods
     - Repository interface grows exponentially
     - More complex testing requirements
   
   - Dynamic:
     - New criteria added without changing interface
     - Single point of modification
     - Easier to test and maintain
     - Better support for future requirements
