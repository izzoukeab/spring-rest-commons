# spring-rest-commons

![Java](https://img.shields.io/badge/Java-21-blue)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.x-brightgreen)
![Maven](https://img.shields.io/badge/Maven-3.9+-orange)
![License](https://img.shields.io/badge/License-MIT-lightgrey)

Reusable REST utilities for Spring Boot — structured error responses, exception
handling, pagination, and custom validators.

---

## Features

- `ApiError` + `ExceptionName` — structured, serializable error payloads with timestamp
- `ApiException` — typed runtime exception carrying HTTP status and error details
- `GlobalExceptionHandler` — centralized `@RestControllerAdvice` with SLF4J logging
- `PageResponse<T>` — serializable pagination wrapper over Spring's `Page<T>`
- `PageRequestHelper` — safe `Pageable` builder with bounds enforcement
- `@NullOrNotBlank` — accepts `null`, rejects blank strings
- `@NoHtml` — rejects strings containing HTML tags or entities
- `@ValidEnum` — validates that a string matches an enum constant

---

## Installation

```xml
<dependency>
    <groupId>io.javloom</groupId>
    <artifactId>spring-rest-commons</artifactId>
    <version>0.0.1-SNAPSHOT</version>
</dependency>
```

---

## Exception handling

### Throwing typed exceptions

```java
// 404
throw ApiException.notFound("User", userId);

// Generic
throw ApiException.of(HttpStatus.CONFLICT,
        ExceptionName.ConflictException,
        "Email already exists");
```

`GlobalExceptionHandler` intercepts all `ApiException` subclasses automatically
— no extra configuration needed.

### Error response format

```json
{
  "message": "User not found with identifier: 42",
  "exceptionName": "ResourceNotFoundException",
  "timestamp": "2026-04-18T19:00:00Z"
}
```

### Validation error response format

```json
{
  "message": "Validation failed",
  "exceptionName": "ValidationException",
  "timestamp": "2026-04-18T19:00:00Z",
  "fieldErrors": [
    { "field": "email", "message": "must not be blank" },
    { "field": "role",  "message": "must be one of: ADMIN, USER, MODERATOR" }
  ]
}
```

### Available `ExceptionName` values

| Name | Typical HTTP status |
|---|---|
| `ResourceNotFoundException` | 404 |
| `BadRequestException` | 400 |
| `ValidationException` | 400 |
| `UnauthorizedException` | 401 |
| `ForbiddenException` | 403 |
| `ConflictException` | 409 |
| `UnprocessableEntityException` | 422 |
| `TooManyRequestsException` | 429 |
| `InternalServerErrorException` | 500 |
| `ServiceUnavailableException` | 503 |

---

## Pagination

```java
@GetMapping
public ResponseEntity<PageResponse<UserDto>> getAll(
        @RequestParam(defaultValue = "0")   int page,
        @RequestParam(defaultValue = "20")  int size,
        @RequestParam(defaultValue = "id")  String sortBy,
        @RequestParam(defaultValue = "ASC") Sort.Direction direction) {

    Pageable pageable = PageRequestHelper.of(page, size, sortBy, direction);
    Page<UserDto> result = userService.findAll(pageable);

    return ResponseEntity.ok(PageResponse.of(result));
}
```

**Response:**
```json
{
  "content": [...],
  "page": 0,
  "size": 20,
  "totalElements": 150,
  "totalPages": 8,
  "first": true,
  "last": false
}
```

> Page size is capped at `100`. Negative page numbers are normalized to `0`.

---

## Validators

### `@NullOrNotBlank`

Accepts `null` but rejects blank strings. Use on optional fields that must be
meaningful when provided.

```java
public class UpdateUserRequest {

    @NullOrNotBlank
    private String username;

    @NullOrNotBlank(message = "Bio cannot be blank if provided")
    private String bio;
}
```

| | `null` | `""` | `"  "` | `"hello"` |
|---|---|---|---|---|
| `@NotNull` | ❌ | ✅ | ✅ | ✅ |
| `@NotBlank` | ❌ | ❌ | ❌ | ✅ |
| `@NullOrNotBlank` | ✅ | ❌ | ❌ | ✅ |

---

### `@NoHtml`

Rejects strings containing HTML tags (`<b>`, `<script>`) or HTML entities
(`&amp;`, `&#x27;`). Use on any user-provided text field.

```java
public class CreatePostRequest {

    @NotBlank
    @NoHtml
    private String title;

    @NullOrNotBlank
    @NoHtml
    private String summary;
}
```

---

### `@ValidEnum`

Validates that a string matches a constant in the given enum class.
Case-insensitive by default.

```java
public class CreateUserRequest {

    @ValidEnum(enumClass = Role.class)
    private String role;           // "admin", "ADMIN", "Admin" → all accepted

    @ValidEnum(enumClass = Status.class, ignoreCase = false)
    private String status;         // exact case required
}
```

On failure, the violation message lists all accepted values:
```
must be one of: ADMIN, USER, MODERATOR
```

---

## Combining validators

```java
public class CreateUserRequest {

    @NotBlank
    @NoHtml
    private String username;

    @ValidEnum(enumClass = Role.class)
    private String role;

    @NullOrNotBlank
    @NoHtml
    private String bio;
}
```

---

## Project structure

```
io/javloom/commons/
├── response/
│   └── ApiError.java
├── pagination/
│   ├── PageResponse.java
│   └── PageRequestHelper.java
├── exception/
│   ├── ExceptionName.java
│   ├── ApiException.java
│   └── GlobalExceptionHandler.java
└── validation/
    ├── annotation/
    │   ├── NullOrNotBlank.java
    │   ├── NoHtml.java
    │   └── ValidEnum.java
    └── validator/
        ├── NullOrNotBlankValidator.java
        ├── NoHtmlValidator.java
        └── ValidEnumValidator.java
```

---

## Requirements

- Java 21+
- Spring Boot 3.4+
- Maven 3.9+

---

## License

MIT — free to use in personal and commercial projects.

---

*Part of the [Javloom](https://github.com/javloom) open-source toolkit.*