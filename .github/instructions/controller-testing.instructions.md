---
applyTo: "**/*ControllerTest.java"
description: "Web-layer test conventions for @RestController classes"
---

# Controller tests

These rules layer on top of `java-testing.instructions.md` when you're writing
tests for `*Controller` classes.

## Test class setup

```java
@WebMvcTest(UserController.class)
@DisplayName("UserController")
class UserControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockitoBean private UserService userService; // Spring Boot 3.4+
    // For Spring Boot < 3.4, use @MockBean instead.
}
```

- **Use `@WebMvcTest(<Controller>.class)`**, not `@SpringBootTest`. This loads
  only the web layer for fast, focused tests.
- **Mock every service** the controller uses with `@MockitoBean` (SB 3.4+) or
  `@MockBean` (SB ≤ 3.3). This project is on 3.3 — use `@MockBean`.
- **Use `MockMvc`** for all HTTP interactions. Do not start a real server.

## What to verify

- **HTTP status code** — `.andExpect(status().isOk())`, `.isCreated()`,
  `.isNotFound()`, `.isBadRequest()`.
- **Location header** for `201 Created` responses.
- **Response body** with `jsonPath` — never deserialize and equate objects.
- **Service interaction** with `verify(service).method(args)`.

## Required test cases per endpoint

1. **Happy path** — valid request, asserted status + body + location (if POST).
2. **Validation failure** — malformed body → `400 Bad Request` with the
   `VALIDATION_FAILED` error code, covering at least one field error.
3. **Business exception** — e.g., service throws `ResourceNotFoundException`
   → controller returns `404` with the correct error body.
4. **Forbidden transitions** — service throws `InvalidRequestException` →
   controller returns `400`.

## Request body serialization

Use the injected `ObjectMapper`:

```java
mockMvc.perform(post("/api/users")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(request)))
    .andExpect(status().isCreated())
    .andExpect(header().string("Location", containsString("/api/users/")))
    .andExpect(jsonPath("$.email").value("ada@example.com"));
```

## Anti-patterns

- Asserting on full JSON strings (`"{ \"email\": \"ada\" }"`). Use jsonPath.
- Re-testing validation rules that Bean Validation handles — one negative case
  per field group is enough.
- `@AutoConfigureMockMvc` + `@SpringBootTest` when `@WebMvcTest` suffices.
