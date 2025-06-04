
# 🧠 Student Dynamic Search API — Spring Boot + JPA Specification

## 📌 Overview

This API enables **flexible, reusable, and extensible** dynamic search functionality for the `Student` entity using Spring Boot, PostgreSQL, and the JPA Criteria Specification API. It supports searching by required and optional fields using operations such as:

- `equals`
- `like`
- `in`
- `between`
- `date range`

## 🎯 Use Case

We often need a search API where:
- Some fields are mandatory (e.g., `rank`)
- Others are optional (`name`, `city`, `major`, etc.)
- Fields can have different types of filtering logic (`like` for names, `in` for majors, `range` for GPA)

This solution provides a scalable way to handle all that with **minimal if-else** logic.

---

## ✅ Features

| Feature                      | Description                                                                 |
|-----------------------------|-----------------------------------------------------------------------------|
| `rank` (required)           | Must be provided, used as base filter using `equals`                        |
| `name`, `city`              | Optional string filters, matched using `LIKE`                               |
| `majors`                    | Filter using `IN` clause                                                    |
| `gpaMin`, `gpaMax`          | Support GPA filtering using `BETWEEN`, `>=`, or `<=`                        |
| `enrolledDateFrom`, `To`    | Support date range filtering using `BETWEEN`, `>=`, or `<=`                 |

---

## 🏗️ Technical Design

### 1. **Entity: Student.java**
Includes all relevant fields such as `name`, `rank`, `gpa`, `city`, and `enrolledDate`.

### 2. **DTO: StudentSearchRequest.java**
Accepts dynamic search input. Validates required fields with `@NotNull`.

### 3. **PredicateBuilder.java**
Centralized, reusable helper class with static methods:
```java
addEqualIfPresent(...)
addLikeIfPresent(...)
addInIfPresent(...)
addBetweenIfPresent(...)
addDateRangeIfPresent(...)
```

### 4. **StudentSpecification.java**
Constructs a dynamic query using the PredicateBuilder. Only appends conditions for non-null fields.

---

## 🔁 Reusability

- Just drop `PredicateBuilder` and `StudentSpecification` into any project.
- Use a similar `SearchRequest` DTO per entity.
- Generic enough to scale across most domain objects.

---

## ✅ Pros

- ✅ **Clean logic** (no long if-else chains)
- ✅ **Reusable** for any entity
- ✅ **Easy to extend** with other operators (`NOT IN`, `OR`, etc.)
- ✅ **Centralized error handling** with proper validation messages
- ✅ **Test-friendly** due to isolated logic per component

---

## ⚠️ Cons

- ❌ Slightly more boilerplate for new entities (DTO + spec)
- ❌ Doesn't support nested entity search out-of-the-box
- ❌ No pagination/sorting (can be added easily)

---

## 🚀 Example Search JSON

```json
{
  "rank": 1,
  "name": "john",
  "city": "new",
  "majors": ["Math", "Physics"],
  "gpaMin": 3.5,
  "gpaMax": 4.0,
  "enrolledDateFrom": "2022-01-01",
  "enrolledDateTo": "2024-01-01"
}
```

---

## 🔒 Validation & Error Handling

- `rank` is required. If missing, returns 400 with:
```json
{
  "rank": "Rank is required."
}
```

- All validations handled by `@Validated` + global `@ControllerAdvice`.

---

## 🔁 Future Enhancements

- Add `sort`, `page`, `size` parameters
- Swagger/OpenAPI documentation
- Export results to CSV
- Dynamic query builder UI

---

## 📎 File Structure Recap

```
└── student-search-api/
    ├── entity/
    │   └── Student.java
    ├── dto/
    │   └── StudentSearchRequest.java
    ├── spec/
    │   ├── PredicateBuilder.java
    │   └── StudentSpecification.java
    ├── controller/
    │   └── StudentController.java
    ├── service/
    │   └── StudentService.java
    └── exception/
        └── GlobalExceptionHandler.java
```

---

## 🧩 Related Tools

- Spring Boot 3.x
- JPA Specification API
- Jakarta Validation
- PostgreSQL 15+

---

## 🧪 Suggested Tests

| Test Type              | What to Test                            |
|------------------------|------------------------------------------|
| Unit Tests             | PredicateBuilder & Specification logic   |
| Integration Tests      | Full API call with various filters       |
| Validation Tests       | Missing rank, invalid data types, etc.   |

---

## 📬 Questions?

Feel free to tag @dev-team or @anish.niroula for questions, improvements, or PR discussions.
