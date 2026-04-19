---
mode: agent
description: "Generate a JUnit 5 + Mockito + AssertJ unit test for the open Java file, applying team testing standards."
---

Generate a unit test for the currently open Java class. Follow the team's
testing standards (see instruction files):

1. Place the new test at the mirrored path under `src/test/java/...` with the
   class name `<SourceClass>Test`.
2. Use `@ExtendWith(MockitoExtension.class)`, `@Mock` collaborators,
   `@InjectMocks` for the subject.
3. Group tests with `@Nested` classes per public method under test, each with
   `@DisplayName`.
4. Every test method uses the `given / when / then` comment scaffold and AssertJ
   assertions.
5. For each public method, cover:
   - Happy path with realistic domain fixtures (not default-constructed objects)
   - Every `BusinessException` the method can throw
   - `NullPointerException` path for each non-primitive parameter
   - Any explicit state-machine guard
6. Use `verify(collaborator).method(...)` for side effects and
   `verify(collaborator, never())...` for paths that should skip a call.
7. Never use JUnit 4, Hamcrest, or `org.junit.Assert`.

After generating the test, briefly list which method → which cases you
covered, so I can spot gaps.
