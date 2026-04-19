---
mode: agent
description: "Scaffold a complete new feature (entity + repo + service + controller + DTOs + mapper + tests) following team conventions."
---

I want to add a new feature to this order-management service. Create a
complete vertical slice following the team's feature-package layout.

**Ask me for this input if I didn't provide it in the prompt:**

- **Feature name** (singular, lowercase) — e.g., `shipment`, `invoice`
- **Entity fields** — name, type, constraints (nullable? unique? precision?)
- **Business operations** — what verbs belong on the entity / service
  (e.g., shipment: `dispatch()`, `markDelivered()`)
- **Endpoints** — which REST operations the controller exposes

Once you have those, create the following files under
`com.example.ordermgmt.<feature>`:

1. **`<Feature>.java`** — JPA entity. `@Entity`, `@Table(name = "<features>")`,
   `Long id` with `@GeneratedValue(IDENTITY)`, `@Version`, `Instant createdAt`,
   `Instant updatedAt`. Protected no-arg constructor. Public constructor
   enforcing invariants via `Objects.requireNonNull` and explicit checks.
   State transitions via named methods — no public setters.
2. **`<Feature>Status.java`** — enum, if the feature has lifecycle states.
3. **`<Feature>Repository.java`** — extends `JpaRepository<<Feature>, Long>`.
   Add finder methods derived from query keywords (`findByX`, `existsByX`).
4. **`<Feature>DTO.java`** — `record`, mirrors the entity's public surface.
5. **`Create<Feature>Request.java`** — `record` with Jakarta validation.
6. **`<Feature>Mapper.java`** — package-private, `static toDTO(<Feature>)`.
7. **`<Feature>Service.java`** — class-level `@Transactional(readOnly = true)`,
   method-level `@Transactional` on writes. CRUD + any business operations.
   SLF4J logger, `Objects.requireNonNull` on every public parameter.
   Throws `ResourceNotFoundException`, `ConflictException`,
   `InvalidRequestException` as appropriate.
8. **`<Feature>Controller.java`** — `@RestController`,
   `@RequestMapping("/api/<features>")`. Endpoints mirror the requested CRUD
   + business operations. `@Valid @RequestBody` for bodies. `ResponseEntity`
   with `Location` header for creates.
9. **`<Feature>ServiceTest.java`** — full unit test per team standards:
   `@Nested` groups per method, happy/error/null coverage, realistic
   fixtures, `verify(...)` for side effects.
10. **`<Feature>ControllerTest.java`** — `@WebMvcTest`, `@MockBean` for the
    service, one happy test + one validation failure + one not-found per
    endpoint.

**Consistency checks you must run before returning:**

- Every public service/controller/mapper method param has `Objects.requireNonNull`
- No `public` on test classes / methods
- No `@Autowired` anywhere
- No `System.out`, no string concatenation in logs
- No `.orElse(null)`
- Response DTO contains no entity reference

When done, summarize: "Generated N files for feature <name>. Covered
endpoints: [...]. Covered test cases: [...]".
