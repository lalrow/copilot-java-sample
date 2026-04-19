---
applyTo: "**/src/main/**"
description: "Production code conventions for Spring Boot main sources"
---

# Spring Boot main sources

These rules apply in addition to `copilot-instructions.md` when you're editing
production code under `src/main/`.

## Controllers

- `@RestController` + `@RequestMapping("/api/<resource>")` at the class level.
- One feature = one controller. Do not add cross-feature endpoints.
- Use verbs in the path only when REST semantics don't fit a resource:
  `POST /api/orders/{id}/cancel` is acceptable; prefer
  `POST /api/orders` over `POST /api/orders/create`.
- Return `ResponseEntity<T>` when setting status code or `Location` header.
  Plain `T` is fine for simple 200 responses.
- `POST` that creates a resource returns `201 Created` with a `Location` header
  built from `UriComponentsBuilder`.
- `DELETE` returns `204 No Content` via `@ResponseStatus(HttpStatus.NO_CONTENT)`.

## Services

- `@Service` on the class.
- Class-level `@Transactional(readOnly = true)`; method-level `@Transactional`
  on write methods.
- Validate inputs with `Objects.requireNonNull` at the top of each public
  method.
- Log at INFO when state changes in the domain (created, cancelled, paid).

## Repositories

- Interfaces extending `JpaRepository<Entity, Id>`.
- `@Repository` is optional (Spring Data detects it) — include it for clarity.
- Method names follow Spring Data query derivation: `findByEmail`,
  `existsByEmail`, `findByCustomerIdAndStatus`.
- Custom queries use `@Query` with JPQL — avoid native SQL unless necessary.

## Entities

- `@Entity`, `@Table(name = "...")` with explicit table name.
- `Long` id with `@GeneratedValue(strategy = GenerationType.IDENTITY)`.
- `@Version` field for optimistic locking on any mutable entity.
- Protected no-arg constructor for JPA; public constructor for domain creation.
- Mutation via intention-revealing methods (`order.cancel()`, `user.rename(...)`)
  — no public setters.
- `@Column(nullable = false)` on every non-nullable field.

## Features that span multiple files

When adding a new feature (e.g., "add refund endpoint"), touch:
1. **Request record** (new file, with validation)
2. **Service method** (add method, `@Transactional`, validate, log, delegate)
3. **Controller method** (add mapping, call service)
4. **DTO** (only if the response shape differs from existing DTOs)
5. **Unit test for the service method** (happy + error + null cases)
6. **Controller test for the endpoint** (happy + validation failure + not-found)

Do not stop after step 3. A feature without tests is incomplete.
