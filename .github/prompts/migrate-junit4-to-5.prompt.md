---
mode: agent
description: "Migrate a JUnit 4 test file to JUnit 5 + Mockito + AssertJ per team standards."
---

Migrate the currently open JUnit 4 test file to JUnit 5 per the team's
testing standards. Apply every one of these transformations:

| From | To |
|------|-----|
| `@RunWith(MockitoJUnitRunner.class)` | `@ExtendWith(MockitoExtension.class)` |
| `public class` / `public void` | package-private (drop `public`) |
| `@Before` / `@After` | `@BeforeEach` / `@AfterEach` |
| `testFoo` method names | `shouldVerbWhenCondition` + `@DisplayName` |
| `Assert.assertEquals(a, b)` | `assertThat(b).isEqualTo(a)` |
| `Assert.assertTrue(x)` / `assertFalse(x)` | `assertThat(x).isTrue()` / `.isFalse()` |
| `Assert.assertNull` / `assertNotNull` | `assertThat(x).isNull()` / `.isNotNull()` |
| `@Test(expected = X.class)` | `assertThatThrownBy(() -> …).isInstanceOf(X.class)` |
| `Mockito.when(...)` | `when(...)` (static import) |
| Flat list of tests | `@Nested` groups per method under test |
| Missing structure | `// given / // when / // then` comments |

Also:
- Add `@DisplayName` on the class and on each `@Nested` group.
- Preserve the **test behavior** — same methods covered, same assertions,
  same mock setup. Refactor *form*, not *logic*.
- If the original test misses cases the team standard requires (null input
  check, business exception case), flag them in a short follow-up list below
  the migrated file — don't silently add tests that weren't there.

After migration, show me a diff summary: "converted N assertions, M runners,
K exception-expected blocks".
