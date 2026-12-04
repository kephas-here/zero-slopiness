# Grader Rules

Rules learned from real sloppiness-check feedback. Each rule is backed by evidence from grader logs.
This file is maintained by the training workflow (TRAINING.md in the source repo). Don't hand-edit the counts.
See [grader-profile.md](grader-profile.md) for how the grader works and its categories.

**Format per rule:**

```
### R<n>. <Short rule, phrased as what to do>
- Seen: <labs> lab(s), <findings> finding(s) | Severity: high / medium / low | Category: <grader category> | Last seen: <YYYY-MM-DD>
- Grader said: "<short paraphrase of the deduction>"
- Do: <concrete action>
- Don't: <concrete anti-pattern>
- Sources: <log file names>
```

Severity: **high** = seen in 2+ labs, or in a 3x-weighted category, or tied to a brief requirement. **medium** = a 2x category, or several findings in one lab. **low** = one finding in a 1x category.
Rule numbers are stable (the scanner and checklist cite them); the order below is by severity, then how often seen.

---

<!-- RULES START -->

### R1. Make the README match the repo and its evidence exactly
- Seen: 3 labs, 8 findings | Severity: high | Category: Documentation & completeness, Readability & naming | Last seen: 2026-12-04
- Grader said: layout tree omits or misplaces packages; a results table cites numbers not in the evidence file it points to; "see git log" for detail isn't verifiable offline; a required deliverable only referenced indirectly; a PowerShell alternative hidden as a comment inside a bash block.
- Do: Generate the layout tree from the real file system just before submitting. Every number and table must appear, in the same form, in the evidence file it cites. Link every required deliverable by exact path in a "Deliverables" list. Put history narrative in a CHANGELOG or link commit SHAs. Give each shell its own labelled code block.
- Don't: Hand-write trees or tables from memory, leave numbers from an earlier run, or point readers somewhere they can't check.
- Sources: 2026-12-04-loyalty-points-lab.md, 2026-12-04-pharmacy-lab.md, 2026-12-04-cannery-tally-lab.md

### R4. One output channel, and make output injectable
- Seen: 3 labs, 5 findings | Severity: high | Category: Error handling & observability, Readability & naming | Last seen: 2026-12-04
- Grader said: success via `System.out` but failures via Logger; a rejection both logged and printed; no logging at all, so refusals vanish; a report service writes straight to `System.out`, so tests can't capture it.
- Do: Use a logger for events, warnings and failures. Write required program output through an injected `PrintStream` / `Writer` (constructor parameter; `System.out` passed in only by `main`). Log each event once. Say in the README where the logging boundary is.
- Don't: Log and print the same message, report failures only with `System.out`, or hard-wire `System.out` inside services.
- Sources: 2026-12-04-loyalty-points-lab.md, 2026-12-04-pharmacy-lab.md, 2026-12-04-cannery-tally-lab.md

### R7. Wire dependencies in one place and inject configuration
- Seen: 3 labs, 4 findings | Severity: high | Category: Structure & architecture | Last seen: 2026-12-04
- Grader said: registry assembled inline in `main` and rebuilt in a test; a facade class sat in `model/`; a static data-directory constant used by services, tools and tests ties the service to a fixed relative path.
- Do: Put object wiring in one factory/config class that `main` and tests both use. Pass paths, directories and settings in through constructors. Keep services/facades in their own package, separate from `model`.
- Don't: Duplicate wiring, mix orchestration into entity packages, or reach for static path constants from inside services.
- Sources: 2026-12-04-loyalty-points-lab.md, 2026-12-04-pharmacy-lab.md, 2026-12-04-cannery-tally-lab.md

### R13. Keep commit history short, conventional and free of noise
- Seen: 3 labs, 4 findings | Severity: high | Category: Build, delivery & version control | Last seen: 2026-12-04
- Grader said: near-duplicate "add/refresh test output" commits; a case-only rename commit; subjects over ~72 characters; no conventional prefixes.
- Do: Use conventional prefixes on every commit (`feat:`, `fix:`, `refactor:`, `test:`, `docs:`, `build:`, `chore:`), subjects of 72 characters or fewer, detail in the body. Name files exactly as the brief does from the first commit. Squash regenerated outputs and fix-ups into the commit that caused them before pushing.
- Don't: Leave "refresh output", "rename to match brief", or paragraph-long subjects in the final history.
- Sources: 2026-12-04-loyalty-points-lab.md, 2026-12-04-pharmacy-lab.md, 2026-12-04-cannery-tally-lab.md

### R2. Fix known weaknesses; don't just admit them in the README
- Seen: 2 labs, 3 findings | Severity: high | Category: Correctness & robustness, Structure & architecture, Documentation | Last seen: 2026-12-04
- Grader said: README admits money is still `double` and that a method still branches on a type; extension steps contradict "no existing class changes".
- Do: Before writing a "limitations" line, try to fix it. If it truly stays, give the risk, why it's acceptable for this lab, and what you'd do next. Re-read the README for statements that contradict each other or your design claims.
- Don't: Write "acknowledged but left" or "still does X" as a throwaway line.
- Sources: 2026-12-04-pharmacy-lab.md, 2026-12-04-loyalty-points-lab.md

### R3. Never use double/float for money or points; guard integer arithmetic
- Seen: 2 labs, 4 findings | Severity: high | Category: Correctness & robustness, Readability & naming | Last seen: 2026-12-04
- Grader said: `double` multiplier mixed with BigDecimal code; `(int)(x * 1.5)` truncation; `int` multiply can overflow; totals kept as `double`.
- Do: Use `BigDecimal` (explicit scale and `RoundingMode`) or integer minor units for money. Integer-ratio math for multipliers (`points * 3 / 2`). `Math.multiplyExact` / `addExact` where values can grow, or document the bound. One numeric representation everywhere.
- Don't: Mix `double` and `BigDecimal`, or cast floating-point results to `int`.
- Sources: 2026-12-04-loyalty-points-lab.md, 2026-12-04-pharmacy-lab.md

### R11. Commit a build file and make it the canonical build
- Seen: 2 labs, 3 findings | Severity: high | Category: Build & delivery, Test hygiene | Last seen: 2026-12-04
- Grader said: no `pom.xml` shown, so tests aren't reproducible; README leads with a hand-written `javac` line or a `find` one-liner.
- Do: Commit `pom.xml` (or Gradle files) with pinned versions. README build/test steps are `mvn clean verify` / `mvn test` first; raw `javac` only as a fallback, if at all. Show the build file in the layout tree.
- Sources: 2026-12-04-pharmacy-lab.md, 2026-12-04-cannery-tally-lab.md

### R5. Validate and normalise every entry point at construction
- Seen: 2 labs, 3 findings | Severity: high | Category: Security & data protection (3x), Correctness & robustness | Last seen: 2026-12-04
- Grader said: couldn't confirm every entry point rejects null/blank; a field validated only at use time; parsed fields not trimmed, so ` STANDARD` was rejected, with no stated policy on whitespace.
- Do: Validate in every constructor, factory, parser and public mutator (`Objects.requireNonNull`, blank checks, ranges) so an invalid object can't exist. Decide the normalisation policy (trim, case) for parsed input, apply it in one place, test it, and state it in the README along with the validation points.
- Don't: Validate only when the value is used later, or leave whitespace/case handling undecided.
- Sources: 2026-12-04-pharmacy-lab.md, 2026-12-04-cannery-tally-lab.md

### R6. Prove "behaves the same" claims with an automated golden-output test
- Seen: 1 lab, 2 findings | Severity: high | Category: Correctness & robustness, Test hygiene | Last seen: 2026-12-04
- Grader said: behaviour parity checked by eyeballing output against a text file; no test asserts the output matches the expected-output file.
- Do: When the brief says behaviour must be preserved, add a test that runs the program (capturing output via the injected stream, R4) and compares it to the committed expected-output file.
- Don't: Rely on manual comparison.
- Sources: 2026-12-04-pharmacy-lab.md

### R20. Make tests independent, location-proof, deterministic and fast
- Seen: 1 lab, 3 findings | Severity: medium | Category: Test hygiene | Last seen: 2026-12-04
- Grader said: a test reads `data/` by relative path and fails from another working directory; assertions depend on static global counters shared across tests; `@RepeatedTest(20)` over real data is slow and timing-dependent.
- Do: Use `@TempDir` fixtures or paths resolved from the classpath/project root. Reset or avoid shared static state (`@BeforeEach`), so test order doesn't matter. Keep one deterministic run, plus a small repeat count only where concurrency needs it (standards §9: independent, fast, repeatable).
- Don't: Depend on the working directory, test order, or large repeat counts over real data.
- Sources: 2026-12-04-cannery-tally-lab.md

### R9. Test interactions, edges and contracts, not only easy values
- Seen: 1 lab, 3 findings | Severity: medium | Category: Test hygiene | Last seen: 2026-12-04
- Grader said: no test for a tier combined with a bonus; no null-id lookup test for an `Optional` contract; test values {0, 1, 25} too thin.
- Do: For each pair of interacting features, add a combined case. Test null/empty/invalid inputs on every public contract. Include boundary and large values. Use parameterized tests.
- Sources: 2026-12-04-loyalty-points-lab.md

### R16. Use full-word names everywhere, and name clever constructs
- Seen: 1 lab, 3 findings | Severity: medium | Category: Readability & naming | Last seen: 2026-12-04
- Grader said: `Path f` and `String[] p` break the otherwise full-word naming; an anonymous `BufferedReader` subclass overriding `close()` would be clearer as a named wrapper class.
- Do: Full-word names for every parameter and local (`file`, `fields`); single letters only for loop counters and obvious lambda parameters (standards §3.1). Turn anonymous subclasses with real behaviour into small named classes.
- Don't: Let one short name slip in among full-word ones; the grader notices inconsistency.
- Sources: 2026-12-04-cannery-tally-lab.md

### R17. Keep one source of truth for shared formats and constants
- Seen: 1 lab, 1 finding | Severity: medium | Category: Structure & architecture | Last seen: 2026-12-04
- Grader said: the same output string format is built in a generator and in an accumulator, so the two can drift.
- Do: Put formats, messages and magic values used by more than one class into one formatter or constant, and have both sides (including tools and test-data generators) use it (standards §2.2 DRY).
- Sources: 2026-12-04-cannery-tally-lab.md

### R18. Handle the failure path of every operation
- Seen: 1 lab, 2 findings | Severity: medium | Category: Correctness & robustness | Last seen: 2026-12-04
- Grader said: on timeout, futures were never cancelled, so a blocked worker may keep running; a counter recorded a close before `super.close()`, so a failed close still counted.
- Do: On timeout or error, cancel outstanding `Future`s (`cancel(true)`) as well as `shutdownNow()`, and say what happens to blocked I/O. Update counters and state only after the operation succeeds.
- Sources: 2026-12-04-cannery-tally-lab.md

### R19. Keep error messages null-safe and detailed; no silent catches
- Seen: 1 lab, 2 findings | Severity: medium | Category: Error handling & observability | Last seen: 2026-12-04
- Grader said: `e.getCause().getMessage()` can NPE when the message is null; a catch with only a comment swallows detail and could at least log at debug.
- Do: Build messages null-safely (fall back to the cause's class name; `Objects.toString(msg, cause.getClass().getSimpleName())`). Every catch either rethrows with context, returns a result, or logs (debug is fine for expected cases) with the offending value.
- Sources: 2026-12-04-cannery-tally-lab.md

### R8. Use polymorphism fully: no residual type checks
- Seen: 1 lab, 1 finding | Severity: medium | Category: Structure & architecture | Last seen: 2026-12-04
- Grader said: `dispense` still branches on `PRESCRIPTION` for one output detail, undermining the polymorphism claim.
- Do: Move type-specific behaviour (including formatting) into the subtype. Search for `instanceof`, `switch` on a type enum, and `getType() ==` after a polymorphism refactor.
- Sources: 2026-12-04-pharmacy-lab.md

### R10. Make sure no custom exception can escape uncaught
- Seen: 1 lab, 1 finding | Severity: medium | Category: Error handling & observability | Last seen: 2026-12-04
- Grader said: confirm no other call site can let the exception escape and crash the run.
- Do: Trace every throw site of each custom exception to its catch. Catch at one boundary, and say in the README which class that is. Test the failure path.
- Sources: 2026-12-04-pharmacy-lab.md

### R12. Don't commit machine-specific artefacts
- Seen: 1 lab, 2 findings | Severity: medium | Category: Configuration & dependency hygiene, Build & delivery | Last seen: 2026-12-04
- Grader said: committed build logs contain absolute local paths.
- Do: Commit a trimmed summary of test output with paths removed. Scan text artefacts for `C:\Users`, `/home/`, `/Users/` before committing.
- Sources: 2026-12-04-loyalty-points-lab.md

### R14. Root packages in the project, never bare generic names
- Seen: 1 lab, 1 finding | Severity: low | Category: Readability & naming | Last seen: 2026-12-04
- Grader said: top-level packages `enums` and `exception` are generic.
- Do: `com.<org>.<project>.<layer>`, per standards §3.5 and §11.1.
- Sources: 2026-12-04-pharmacy-lab.md

### R15. Scope coverage and mutation tools to business code
- Seen: 1 lab, 1 finding | Severity: low | Category: Configuration & dependency hygiene | Last seen: 2026-12-04
- Grader said: PIT `targetClasses` includes the demo class, inflating the mutant count.
- Do: Point PIT `targetClasses` / JaCoCo includes at business packages; exclude `main`/demo/wiring classes.
- Sources: 2026-12-04-loyalty-points-lab.md

<!-- RULES END -->
