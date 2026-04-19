---
mode: ask
description: "Review my staged git diff against team standards before I open a PR."
---

Review my staged `git diff` against every team standard. This is the last
check before I open a PR — be strict.

Go through the diff file by file and report findings under these headings.
Only include a heading if it has at least one finding.

**Architecture**
- Controllers doing business logic?
- Cross-feature calls reaching into another feature's repository/entity?
- Entities leaked out of controllers without DTO mapping?

**Null safety**
- Missing `Objects.requireNonNull` on public method parameters?
- `.orElse(null)` anywhere?
- Public methods returning `null`?

**Logging**
- String concatenation in log statements?
- `System.out` / `printStackTrace`?
- INFO logs inside hot loops?
- Logs that could leak PII, tokens, or secrets?

**Dependency injection**
- Field `@Autowired`? Setter injection?
- `@Autowired` on a single-constructor class?

**Transactions**
- Service write method without `@Transactional`?
- `@Transactional` on repository or controller?

**Exception handling**
- `throw new RuntimeException(...)` where a `BusinessException` subclass fits?
- `catch (Exception ...)` that swallows and returns a fallback?

**Validation**
- Request DTO missing Bean Validation annotations?
- Controller missing `@Valid` on `@RequestBody`?

**Testing**
- New public method without a test?
- JUnit 4 imports, Hamcrest, or `org.junit.Assert`?
- `public` on test class/methods?
- Missing null-parameter test, missing error-path test?
- `assertEquals` instead of AssertJ?
- `@SpringBootTest` where `@WebMvcTest` or plain `@ExtendWith(MockitoExtension.class)` suffices?

**Configuration**
- Hardcoded URLs, ports, timeouts, or credentials?
- Duplicated keys across `application.properties` and a profile-specific file?

Close with: "**Verdict:** ready / needs changes — N blocking, M nits."
