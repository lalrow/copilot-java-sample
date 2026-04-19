# copilot-java-sample

An enterprise-flavored Spring Boot 3 / Java 21 sample project designed to be
opened in an IDE with **GitHub Copilot** enabled. It ships with a realistic
multi-module domain, a rich set of `.github/copilot-instructions.md` rules,
path-specific `*.instructions.md` files, and reusable `*.prompt.md` workflows.

The goal: a single clone where you can prompt Copilot **short** questions and
get **team-consistent** output — because the rules live in the instruction
files, not in every prompt.

---

## Domain at a glance

```
com.example.ordermgmt
├── user           Users with lifecycle (ACTIVE → SUSPENDED → DEACTIVATED)
├── product        Catalog + InventoryService for reserve/release
├── order          Orders with line items, status machine, totals
├── payment        Gateway integration, audit, payment processing
├── notification   Async order + payment notifications
├── reporting      Report service (with a planted JUnit 4 test for migration)
└── common         BusinessException hierarchy + GlobalExceptionHandler
```

`OrderService` deliberately depends on `UserService`, `ProductService`,
`InventoryService`, and `NotificationService` — a realistic cross-feature
call graph that makes "add a feature that touches N files" prompts
meaningful.

---

## Running

```bash
mvn spring-boot:run           # start on :8080 with H2 in-memory DB
mvn test                      # run the test suite
mvn -Dspring-boot.run.profiles=dev spring-boot:run   # dev profile
```

No external services required — H2 in-memory, a stub payment gateway, and an
async notification service that just logs.

---

## Copilot configuration

### Always-loaded rules
`.github/copilot-instructions.md` — team-wide conventions. Every Copilot
conversation in this repo inherits them. Rules cover:

- Feature-package architecture
- Null handling (Optional, `Objects.requireNonNull`, no `orElse(null)`)
- Exception handling (`BusinessException` hierarchy)
- SLF4J parameterized logging, no concatenation
- Constructor injection only
- `@Transactional` boundaries on services
- Record-based DTOs, entity encapsulation
- Jakarta Bean Validation on request records
- Naming, immutability, configuration via properties

### Path-specific rules
`.github/instructions/*.instructions.md` — each has an `applyTo` glob that
narrows its scope:

| File | `applyTo` | Purpose |
|------|-----------|---------|
| `spring-boot.instructions.md` | `**/src/main/**` | Controller/service/repo/entity patterns for production code |
| `java-testing.instructions.md` | `**/src/test/**/*.java` | JUnit 5 + Mockito + AssertJ base rules |
| `service-testing.instructions.md` | `**/*ServiceTest.java` | `@ExtendWith(MockitoExtension.class)`, no Spring context |
| `controller-testing.instructions.md` | `**/*ControllerTest.java` | `@WebMvcTest` + `MockMvc` + `@MockBean` |

Same short prompt (`"Write unit tests for OrderService"`) produces a plain
Mockito test; same short prompt against `PaymentController` produces a
`@WebMvcTest`, because the `applyTo` targeting switches the active rule set.

### Reusable workflows (prompt files)
`.github/prompts/*.prompt.md` — invoke from Copilot Chat's slash-command
menu or reference as `#<prompt-name>`:

| Prompt | What it does |
|--------|-------------|
| `generate-unit-tests` | Full JUnit 5 + Mockito + AssertJ test for the open class |
| `add-rest-endpoint` | Add an endpoint across request/service/controller/tests |
| `migrate-junit4-to-5` | Apply every team transformation to a legacy test file |
| `review-null-safety` | Audit file or diff for null-handling violations |
| `add-new-entity` | Scaffold a complete new feature (10 files) |
| `pre-pr-review` | Strict diff review against all team standards before PR |

---

## Try these prompts

After opening in IntelliJ / VS Code with Copilot Chat:

```
"Write unit tests for OrderService"
```
→ Uses `service-testing.instructions.md`; generates a full `@Nested`-grouped
test with happy/error/null coverage for every public method.

```
"Write unit tests for PaymentController"
```
→ Same one-line prompt; different output — a `@WebMvcTest` with `MockMvc`
and `jsonPath`, because the `applyTo` pattern switched the loaded rules.

```
"Add a refundOrder endpoint to OrderService"
```
→ Touches request record + service method + controller + tests. Uses
`add-rest-endpoint.prompt.md` conventions.

```
"Migrate ReportServiceTest to JUnit 5 per our standards"
```
→ `ReportServiceTest.java` was intentionally written in JUnit 4 with seven
team-standard violations. The `migrate-junit4-to-5` prompt fixes them all.

```
"Review my application properties files for duplicates and Spring Boot best
practice issues"
```
→ `application-dev.properties` has a planted duplicate of
`spring.jpa.open-in-view` (flagged in a comment). Copilot should catch it.

```
"Review my git diff for null-safety issues"
```
→ Use after making changes to surface `orElse(null)`,
missing `Objects.requireNonNull`, or entity leakage.

---

## Planted teaching targets

Intentional rough spots for specific exercises:

| Location | What | Used by |
|----------|------|---------|
| `src/test/.../reporting/ReportServiceTest.java` | JUnit 4 runner, `Assert.assertEquals`, `@Test(expected=…)`, `testFoo` naming, `public class` | `migrate-junit4-to-5.prompt.md` |
| `src/main/resources/application-dev.properties` | Duplicate of `spring.jpa.open-in-view` (marked in a comment) | Properties-audit prompt |

Everything else is clean, idiomatic, and passes the team rules.

---

## Extending this repo

- **New feature** → `add-new-entity.prompt.md`
- **New endpoint on an existing feature** → `add-rest-endpoint.prompt.md`
- **New tests** → `generate-unit-tests.prompt.md`
- **Before PR** → `pre-pr-review.prompt.md`

If a rule is missing from the instruction files and you find yourself
re-explaining it in prompts, add it to `copilot-instructions.md` (for
always-on) or a new `*.instructions.md` with an `applyTo` glob (for scoped).
