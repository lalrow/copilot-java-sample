---
mode: ask
description: "Review the current file (or git diff) for null-safety issues per team standards."
---

Review the currently open file — or my staged `git diff` if I mention it —
for null-safety issues against the team's null-handling rules:

1. **`public` method parameters that are non-primitive** — every one must be
   guarded by `Objects.requireNonNull(x, "x must not be null")` at the top of
   the method. Flag any that are missing.
2. **`.orElse(null)` usage** — flag every occurrence. The correct form is
   `.orElseThrow(() -> new ResourceNotFoundException(...))` if absence is a
   business error, or return the `Optional` unchanged if absence is legal.
3. **Methods that return `null`** — public methods should return `Optional<T>`
   or throw.
4. **Dereferencing a value that could be null** — especially right after an
   `.orElse(null)` or a raw `.get()`.
5. **Entities exposed from a controller** without mapping to a DTO.
6. **Mapper methods that accept a possibly-null entity** — `UserMapper.toDTO`
   and friends should start with `Objects.requireNonNull`.

Output format:

```
Null-safety review

- file:line — issue — why it's a problem — suggested fix
- ...

Summary: N issues across M files.
```

Don't rewrite the code unless I ask. Just flag.
