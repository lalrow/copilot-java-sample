---
mode: agent
description: "Add a new REST endpoint to an existing feature, touching all layers and tests."
---

I want to add a new REST endpoint to an existing feature. I'll tell you which
feature and what the endpoint does. Your job is to produce a complete,
consistent change across all layers — not just the controller.

Please produce changes in this order and stop for my review between (5) and (6)
if the service logic is non-trivial:

1. **Request record** — new file under the feature package; Jakarta validation
   annotations on every field.
2. **Response DTO** — reuse the existing DTO if the shape matches; add a new
   record only if needed.
3. **Service method** — class already has `@Transactional(readOnly = true)`;
   annotate this method with `@Transactional` if it writes. Start with
   `Objects.requireNonNull` for each parameter, log the business event at
   INFO, delegate to domain objects, let `BusinessException` propagate.
4. **Controller method** — `@Valid @RequestBody` for bodies, `@PathVariable`
   for ids, call the service, return `ResponseEntity` with correct status.
   `201 Created` + `Location` header for creations, `204 No Content` for
   deletes, plain body for reads/updates.
5. **Update `GlobalExceptionHandler`** — only if you introduced a new
   `BusinessException` subclass.
6. **Unit test for the service method** — happy path, each BusinessException
   it can throw, null parameter, any state guard.
7. **Controller test for the endpoint** — `@WebMvcTest`, `@MockBean`; happy,
   validation failure, not-found, any forbidden-state case.

Do **not**:
- Put business logic in the controller
- Catch and swallow `BusinessException`
- Return entities from the controller
- Hard-code strings that should come from `application.properties`
