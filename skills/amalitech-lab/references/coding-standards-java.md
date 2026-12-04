# AmaliTech Coding Standards: Java Edition (condensed)

Source: *AmaliTech Coding Standards, Java Edition* (2026 draft, based on the 2022 standard). Section numbers (§) match the original, so cite them in reviews, e.g. "violates §4.5 flag argument".
Sections §2–4, §6–10 and §12 are language-agnostic: apply them to non-Java labs too.

## §2 Principles
- KISS, DRY (one authoritative place for each piece of knowledge), YAGNI (no functionality until needed).
- Composition over inheritance: hold a collaborator rather than extend a class.
- Readability over conciseness.
- Consistency: do a thing one way across the project. If you must deviate, say why in a comment.

## §3 Naming
- §3.1 Descriptive names; if a name needs a comment, rename it. No single letters except loop counters (i, j, k) and obvious lambda params.
- §3.2 No misleading type words: `users`, not `userList`; no `userList2`.
- §3.3 Pronounceable names (`generationDate`, not `genymdhms`).
- §3.4 No magic numbers: named constants (`SESSION_TIMEOUT = Duration.ofMinutes(30)`).
- §3.5 No noise words (`Info`, `Data`, `Manager`, `Object`, `The`): `User`, not `UserInfo`. No Hungarian (`strName`) or member prefixes (`m_name`, `_name`). One word per concept: don't mix `fetch`/`retrieve`/`get` for the same kind of operation.

| Identifier | Rule | Example |
|---|---|---|
| Package | lower case, reversed domain, no underscores | `com.amalitech.booking.seating` |
| Class / interface | UpperCamelCase noun; acronyms as words | `SeatMap`, `HttpClient` (not `HTTPClient`) |
| Method | lowerCamelCase verb | `reserve()`, `calculateTotal()`, `isAvailable()` |
| Variable / parameter | lowerCamelCase, never `_` or `$` prefix | `seatCount` |
| Constant (static final, deeply immutable) | UPPER_SNAKE_CASE | `MAX_PARTICIPANTS` |
| Type parameter | single capital, optional digit | `T`, `E`, `T2` |

## §4 Functions
- §4.1 Small: rarely over 20 lines. Extract well-named private methods.
- §4.2 Do one thing; the name says what (`emailActiveSubscribers`).
- §4.3 Few parameters: 1–2 ideal, avoid 3+; group related values into a `record`.
- §4.4 No hidden side effects (a `checkPassword` must not also start a session).
- §4.5 No boolean flag arguments: split into two methods (`createFile` / `createTemporaryFile`).

## §5 Concurrency
- §5.1 Use an `ExecutorService` (close it; try-with-resources), not `new Thread(...)`. Java 21: `Executors.newVirtualThreadPerTaskExecutor()` for I/O work.
- §5.2 Compose async steps with `CompletableFuture`; return the future and handle failure (`exceptionally` that reports and rethrows `CompletionException`).
- §5.3 Minimise shared mutable state: records/final fields; `AtomicInteger`, `ConcurrentHashMap` over hand-rolled locking.

## §6 Error handling
- §6.1 Never swallow exceptions. **Logging and carrying on is also a violation**: the caller thinks it worked. Catch only where you can do something useful: rethrow with context, or turn one specific expected failure into a result type the caller must handle. Otherwise let it propagate.
- §6.2 Don't ignore failed async work (`.exceptionally(f -> null)` is a violation).
- §6.3 When wrapping, keep the cause and add what you were doing: `throw new ScheduleLoadException("Could not read schedule from " + file, e)`. Never `throw new RuntimeException("Error")`.

## §7 Formatting
- §7.1 Newspaper order: high-level at top, detail further down.
- §7.2 Blank lines between concepts; §7.3 related lines dense (no useless Javadoc on fields).
- §7.4 Declare variables close to first use; loop vars in the loop statement.
- §7.5 Instance variables at the top of the class.
- §7.6 Caller above callee, kept close.
- §7.7 Spaces around assignment operators; no space between method name and `(`; `, ` between args.
- §7.8 Indent each level. Width agreed by the team and enforced by the formatter; default Google style (2 spaces).

## §8 Objects and data structures
- Private fields; expose behaviour, not data. Use `record` for pure data carriers.
- No hybrids (half behaviour, half public fields / getters-setters for everything).
- Small classes, few instance variables. Base classes know nothing of subclasses.
- Several methods over one method switched by a parameter.
- Prefer instance methods over static ones so behaviour can be replaced and tested.

## §9 Testing (TDD)
- **100% statement and branch coverage required**, and every test must assert something that would fail if the behaviour were wrong. Coverage without meaningful assertions does not meet the standard; mutation testing (PIT) is the suggested check.
- Tests are clean, readable, named for what they test, simple, independent, fast, repeatable.
- **One concept per test.** Several asserts on one behaviour are fine (`assertAll`); several behaviours in one test are not.

## §10 Comments
- §10.1 Comment only the *why* the code can't express (business rule, non-obvious decision, workaround). Javadoc on public API describing the contract is fine. No narrating comments (`// loop through every character`).
- §10.2 No journal comments (dated change logs), no commented-out code: git holds history.
- §10.3 No banners / positional markers (`//////// Model ////////`).

## §11 Source structure (Google Java Style for Java specifics)
- One top-level class per file, named after it. Order: licence, package, imports, class.
- **No wildcard imports.** Static imports and normal imports in two separate blocks, each in ASCII order.
- **Braces always** on `if`/`else`/`for`/`do`/`while`, even single statements. Opening brace at end of line.
- **100-character column limit.** One variable per declaration (`int count = 0, row = 0;` is a violation).
- No horizontal alignment. Don't break indentation.

## §12 SOLID
- SRP: one reason to change per class.
- OCP: add behaviour by adding classes (e.g. a `List<Rule>` injected into a validator), not editing working code.
- LSP: subclasses usable wherever the parent is expected (prefer a sealed interface + records over `Square extends Rectangle`).
- ISP: small, focused interfaces; no `UnsupportedOperationException` stubs to satisfy a fat interface.
- DIP: depend on interfaces, injected through the constructor; the caller chooses the implementation. No `new ConcreteThing()` hard-wired in fields.

## §13 Team responsibility
- Peer code review each iteration; team lead reviews before final merge.
