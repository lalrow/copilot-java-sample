---
applyTo: "**/src/test/**/*.java"
description: "Base testing rules — applies to every Java test file"
---

# Testing standards (all Java tests)

## Framework

- **JUnit 5 (Jupiter)** always. Never JUnit 4 in new code.
  - `org.junit.jupiter.api.Test`, `@BeforeEach`, `@DisplayName`, `@Nested`
  - `@ExtendWith(MockitoExtension.class)` (not `@RunWith(MockitoJUnitRunner.class)`)
- **Mockito 5+** for mocking.
- **AssertJ** (`assertThat(...)`) for all assertions.
  - Never Hamcrest, never `org.junit.Assert`, never `Assertions.assertEquals`.
- **Exception assertions:** `assertThatThrownBy(() -> ...).isInstanceOf(...)`.
  Never `@Test(expected = ...)`.

## Visibility

- Test classes and methods are **package-private** (no `public` keyword).

## Structure

- Use `@Nested` classes to group tests by method under test, e.g.,
  `class CreateUser { … }`, `class GetUser { … }`.
- Each test has a `@DisplayName("should <verb> when <condition>")` that reads as
  English.
- Method name matches: `shouldVerbWhenCondition` (camelCase).

## Body shape — given / when / then

Every test body follows this structure with the comments:

```java
@Test
@DisplayName("should <verb> when <condition>")
void shouldVerbWhenCondition() {
    // given
    <setup>

    // when
    <call under test>

    // then
    assertThat(...)....;
    verify(...)....;
}
```

If the test is a single-line exception assertion, use `// when / then` on one
block:

```java
// when / then
assertThatThrownBy(() -> subject.act(null))
    .isInstanceOf(NullPointerException.class);
```

## Coverage expectations

Every test class covers at least:

1. **Happy path** — the intended behavior
2. **Error path** — the business exception the method can throw
3. **Edge cases** — null input, empty collection, not-found, boundary values

If a method can't fail, document why in a comment; do not skip coverage without
a reason.

## Mocks

- `@Mock` on collaborators, `@InjectMocks` on the subject under test.
- Return values from mocks must reflect realistic domain data — never return
  `new User()` with default-constructed fields. Build real objects that would
  pass the entity's invariants.
- Use `verify(mock).method(args)` to assert side effects on collaborators.
- Use `verify(mock, never()).method(any())` when asserting something was *not*
  called (e.g., save was skipped when validation failed).

## Anti-patterns to reject

- `public class` / `public void` on test methods
- `testFoo` / `test_foo` naming
- `@Test(expected = …)`
- `assertEquals(expected, actual)` — use `assertThat(actual).isEqualTo(expected)`
- Mocking a class under test (never `@Mock` the subject)
- Testing mock behavior rather than real logic (e.g., asserting that
  `mock.save(...)` returns what you told it to return)
- `@SpringBootTest` for what could be a plain unit test
