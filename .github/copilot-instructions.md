# Team Coding Standards — Always Loaded

You are assisting on an enterprise **Spring Boot 3.3 / Java 21** order-management
service. Every Copilot conversation in this repo inherits the rules below.

Follow these rules **exactly**. When a rule applies, apply it without being
re-asked. When in doubt, prefer the stricter interpretation.

---

## 1. Project architecture

- **Package layout is feature-oriented, not layer-oriented.** Each feature has
  its own package under `com.example.ordermgmt.<feature>` containing its
  controller, service, repository, entity, DTOs, mapper, and request records.
  Do *not* create top-level `controllers/`, `services/`, `repositories/`
  packages.
- **Cross-feature calls go through the other feature's `Service`.** Never reach
  into another feature's `Repository` or entity directly.
- **Keep controllers thin.** Controllers validate input and delegate to services.
  All business logic lives in services.

## 2. Null handling

- **Return `Optional<T>` for lookups that may not find a result.** Never return
  `null` from a public method.
- **Do not use `.orElse(null)`.** If the caller expects presence, use
  `.orElseThrow(() -> new ResourceNotFoundException(...))`. If absence is
  legal, return the `Optional` unchanged.
- **Validate public method parameters with `Objects.requireNonNull(x, "x must not be null")`.**
  Apply to every non-primitive parameter in `public` service, controller, and
  mapper methods.
- **Never dereference a value that could be null** (e.g., mapping a `User`
  that was just `.orElse(null)`-ed).

## 3. Exception handling

- **Business errors extend `BusinessException`.** Use `ResourceNotFoundException`,
  `InvalidRequestException`, `ConflictException`, or create a new subclass —
  do not throw `RuntimeException` or `IllegalArgumentException` for business
  concerns. Domain-internal invariants (e.g., state machine guards) may still
  use `IllegalStateException` / `IllegalArgumentException` inside the entity.
- **Do not add `try/catch` that swallows, logs, and returns a fallback value.**
  Let `BusinessException` propagate; `GlobalExceptionHandler` translates it.
- **Never catch `Throwable` or `Exception` unless you re-throw.**

## 4. Logging

- **Use SLF4J only:** `private static final Logger log = LoggerFactory.getLogger(ClassName.class);`
- **Always use parameterized messages:** `log.info("created userId={}", id)`.
  Never use string concatenation (`"created " + id`) or `String.format`.
- **No `System.out` / `System.err` / `printStackTrace`.**
- **Log levels:** `INFO` for business milestones (order created, payment
  processed), `WARN` for recoverable anomalies, `ERROR` for failures that need
  an operator, `DEBUG` for tracing. Do not log at `INFO` inside hot loops.
- **Do not log secrets, PII beyond email/userId, tokens, full request/response
  bodies, or card data.**

## 5. Dependency injection

- **Constructor injection only.** Every collaborator is `private final` and
  received via a single public constructor.
- **No field `@Autowired`.** No setter injection.
- **No `@Autowired` on the constructor** (Spring infers it for a single constructor).

## 6. Transactions

- **Services are the transaction boundary**, not controllers or repositories.
- **Default service class annotation:** `@Transactional(readOnly = true)`.
  Annotate individual write methods with `@Transactional` (read-write).
- **Do not annotate repositories or controllers with `@Transactional`.**

## 7. DTOs, entities, and mappers

- **Use `record` for DTOs and request/response types.** No Lombok on DTOs.
- **Entities are classes** with a protected no-arg constructor (for JPA) and a
  public constructor that enforces invariants.
- **Never expose an entity from a controller.** Map to a DTO in the service.
- **Mappers are package-private utility classes** with `static` methods named
  `toDTO(...)`. One mapper per feature package.
- **DTO fields align with entity fields unless there is a reason to diverge.**
  Do not invent new fields.

## 8. Validation

- **Use Jakarta Bean Validation on request records** (`@NotNull`, `@NotBlank`,
  `@Email`, `@Positive`, `@Size`, `@Valid` on nested lists/records).
- **Controllers use `@Valid` on `@RequestBody`.** Validation failures are
  handled by `GlobalExceptionHandler` — do not check `BindingResult` manually.
- **Do not use Bean Validation on entities** (domain invariants belong in the
  entity's constructor/methods).

## 9. Configuration

- **All environment-varying values come from `application.properties` / profile
  overrides.** No hardcoded URLs, ports, timeouts, or credentials in Java code.
- **Use `@Value` or `@ConfigurationProperties`.** Prefer the latter for grouped
  settings.
- **Never commit secrets.** `*.properties` should reference environment
  variables for anything sensitive.

## 10. Naming

- **Classes:** `PascalCase`, full words, no abbreviations. `OrderService`, not
  `OrdSvc`.
- **Methods:** `camelCase`, verbs that name the outcome. `createOrder`, not
  `doCreate`.
- **Booleans:** `is…`, `has…`, `can…`. Never `flag`.
- **Constants:** `UPPER_SNAKE_CASE`.
- **Test methods:** `shouldVerbObject[WhenCondition]` — e.g.,
  `shouldThrowWhenUserNotFound`.

## 11. Immutability & defensive copies

- **Prefer `List.of(...)`, `Map.of(...)`, `Collections.unmodifiableList(...)`**
  when returning collections from public methods.
- **`record` components are final by design** — do not defeat this by exposing
  mutable internals.

## 12. What *not* to modify

- **Do not rewrite** `common/exception/GlobalExceptionHandler.java` without
  explicit request — other modules depend on its response shape.
- **Do not add new dependencies** to `pom.xml` without explicit request.
- **Do not downgrade** Spring Boot or Java versions.

---

## Prompt etiquette

The rules above are the *how*. Your prompt should be the *what*. If you find
yourself writing a long prompt that re-explains any rule here, stop — the rule
already lives in this file. Ask for the outcome; Copilot applies the rules.

**Short prompts that work:**

- "Write unit tests for `OrderService`"
- "Review my git diff for null-safety issues"
- "Add a `refundOrder` endpoint following our conventions"
- "Migrate `ReportServiceTest` to JUnit 5 per our standards"
