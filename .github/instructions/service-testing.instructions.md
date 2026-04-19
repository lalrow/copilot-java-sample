---
applyTo: "**/*ServiceTest.java"
description: "Unit-test conventions specifically for Service classes"
---

# Service unit tests

These rules layer on top of `java-testing.instructions.md` when you're writing
tests for `*Service` classes.

## Test class setup

```java
@ExtendWith(MockitoExtension.class)
@DisplayName("<ServiceName>")
class <ServiceName>Test {

    @Mock private CollaboratorA collaboratorA;
    @Mock private CollaboratorB collaboratorB;

    @InjectMocks private <ServiceName> service;

    @BeforeEach
    void setUp() { /* build realistic domain fixtures */ }
}
```

- **No Spring context.** Never `@SpringBootTest`, `@DataJpaTest`, or any
  Spring test slice for a plain service unit test. Plain Mockito only.
- **Mock every collaborator.** Never instantiate a real collaborator and pass
  it in (not even a repository — use `@Mock`).

## What to verify

- **Return value shape** with AssertJ (`isNotNull`, field-level `isEqualTo`).
- **Collaborator calls** with `verify(collaborator).method(args)` for every
  non-trivial side effect (save, notify, publish, audit).
- **Collaborator calls that should NOT happen** in error paths, with
  `verify(collaborator, never()).method(any())`.
- **Transaction annotation is present at the method or class level** — don't
  test this in unit tests (that's framework behavior).

## Required test cases per service method

For each public service method, cover:

1. Happy path with realistic input
2. Each `BusinessException` the method can throw (ResourceNotFound, Conflict,
   InvalidRequest — whichever apply)
3. Null argument → `NullPointerException` with message mentioning the
   parameter name (enforced by `Objects.requireNonNull`)
4. Any domain state guard (e.g., "cannot pay an already-paid order")

## What NOT to do

- Do not test private helper methods directly.
- Do not assert on logging output in service tests (use a dedicated test
  if logging is genuinely part of a contract).
- Do not use `ArgumentCaptor` unless verifying a computed value passed to a
  collaborator — simple `verify(...).method(specificValue)` is cleaner.
