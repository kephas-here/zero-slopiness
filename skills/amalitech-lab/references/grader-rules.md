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

Severity: **high** = seen in 2+ labs, or in a 3x-weighted category, or tied to a brief requirement, or has pushed a category to Level 2. **medium** = a 2x category, or several findings in one lab. **low** = one finding in a 1x category.
Rule numbers are stable (the scanner and checklist cite them); the order below is by severity, then how often seen. "Level 2" marks rules whose findings sat in a Level 2 category.

---

<!-- RULES START -->

### R21. Make docs, config, comments and commit messages agree with each other (Level 2)
- Seen: 2 labs, 7 findings | Severity: high | Category: Configuration, Build & version control, Documentation, Readability | Last seen: 2026-12-04
- Grader said: `pom.xml` sets `mutationThreshold` 80 but the README says 90 twice and a commit says it set the threshold, so "the history is not trustworthy as a record" (Config, Build and Docs all went to Level 2); compiler release 21 but the README says it was run on JDK 25; a code comment lists three fixed tiers while the design allows any tier; README mixes the starter's behaviour with the fixed state.
- Do: Before submitting, list every number, version and setting the README, analysis docs and commit messages state, and check each one against the file that defines it (`pom.xml`, code, evidence output). Say once which version of the code the README documents. Pin the JDK (`maven.compiler.release` plus a toolchain or enforcer rule) and document the JDK you actually ran. Keep comments in line with the design they sit in.
- Don't: Change a value in the pom without updating the README, write a commit message describing a change the diff doesn't contain, or leave starter-era comments that contradict your design.
- Sources: 2026-12-04-loyalty-lab-student-b.md, 2026-12-04-cannery-lab-student-b-first-pass.md

### R1. Make the README match the repo and its evidence exactly
- Seen: 4 labs, 19 findings | Severity: high | Category: Documentation & completeness, Readability & naming, Build, Configuration, Test hygiene | Last seen: 2026-12-04
- Also cited: a README claiming 24 tests when the file has fewer; an expected-output block missing the warning line the README says is logged; a referenced `design-sketch.png` not shown; README telling users to download JUnit jars manually instead of relying on Maven; a personal clone URL; evidence files that are bare PASS/FAIL with no command or date; an incident note still a template (`YYYY-MM-DD HH:MM`, empty tables); a one-line orphan NOTES.md duplicating the README.
- Grader said: layout tree omits or misplaces packages; a results table cites numbers not in the evidence file it points to; "see git log" for detail isn't verifiable offline; a required deliverable only referenced indirectly; a PowerShell alternative hidden as a comment inside a bash block; a results table row cut off mid-sentence with a dangling `|`; a test command hard-coding the Windows `;` classpath separator; a README claiming a "five-step narrative" the code doesn't show.
- Do: Generate the layout tree from the real file system just before submitting. Every number and table must appear, in the same form, in the evidence file it cites. Link every required deliverable by exact path in a "Deliverables" list. Put history narrative in a CHANGELOG or link commit SHAs. Give each shell its own labelled code block, or prefer the build tool (`mvn test`) which is the same on every OS. Re-read every table row to its end.
  Count tests from the build output (`Tests run:`), paste real output including stderr lines, commit every referenced image, give each evidence file a header with the command and date, and fill in or delete templates and orphan notes. Use `git clone <repo-url>` rather than your own fork's URL.
- Don't: Hand-write trees or tables from memory, leave numbers from an earlier run, point readers somewhere they can't check, or document OS-specific commands as the only way.
- Sources: 2026-12-04-loyalty-points-lab.md, 2026-12-04-pharmacy-lab.md, 2026-12-04-cannery-tally-lab.md, 2026-12-04-loyalty-lab-student-b.md, 2026-12-04-cannery-lab-student-b-first-pass.md, 2026-11-27-realty-pharmacy-brightline-graded.md

### R23. Validate input before using it, and report the right error (Level 2)
- Seen: 2 labs, 5 findings | Severity: high | Category: Correctness & robustness, Error handling | Last seen: 2026-12-04
- Grader said: a short line was detected by catching `ArrayIndexOutOfBoundsException` instead of checking `fields.length`; the count was parsed before the type was checked, so an unknown type reported a bad count; a `CancellationException` from a timed-out task was reported like any other failure; a repository returning `null` would NPE outside the try.
- Do: Check structure first (field count, null, blank), then the discriminating field (type, kind), then the values, and throw `IllegalArgumentException` with a message naming the line and field. Distinguish a timeout (`CancellationException` / `TimeoutException`) from a task failure in what you report. Guard or document every return value that could be null (prefer `Optional`).
- Don't: Use runtime exceptions (`ArrayIndexOutOfBoundsException`, `NullPointerException`, `NumberFormatException` from the wrong field) as control flow, or let one failure masquerade as another.
- Sources: 2026-12-04-cannery-lab-student-b-first-pass.md, 2026-12-04-loyalty-lab-student-b.md

### R4. One output channel, and make output injectable
- Seen: 3 labs, 6 findings | Severity: high | Category: Error handling & observability, Readability & naming | Last seen: 2026-12-04
- Grader said: success via `System.out` but failures via Logger; a rejection both logged and printed; no logging at all, so refusals vanish; a report service writes straight to `System.out`, so tests can't capture it; a demo prints failures to stdout without telling expected rejections from unexpected bugs.
- Do: Use a logger for events, warnings and failures (WARN for expected rejections, ERROR for bugs). Write required program output through an injected `PrintStream` / `Writer` (constructor parameter; `System.out` passed in only by `main`). Log each event once. Say in the README where the logging boundary is.
- Don't: Log and print the same message, report failures only with `System.out`, or hard-wire `System.out` inside services.
- Sources: 2026-12-04-loyalty-points-lab.md, 2026-12-04-pharmacy-lab.md, 2026-12-04-cannery-tally-lab.md, 2026-12-04-loyalty-lab-student-b.md

### R7. Wire dependencies in one place, inject configuration, keep invariants with their owner
- Seen: 3 labs, 6 findings | Severity: high | Category: Structure & architecture | Last seen: 2026-12-04
- Grader said: registry assembled inline in `main` and rebuilt in a test; a facade class sat in `model/`; a static data-directory constant ties the service to a fixed relative path; static factory methods on the scheme act as a hidden global while the README says rules are injected; duplicate-tier detection lives in the calculator instead of where the rule list is assembled; `DEFAULT_DATA_DIR = Path.of("data")` with no override by argument or property (even in the −3.29 modular rebuild).
- Do: Put object wiring in one factory/config class that `main` and tests both use, and call it the composition root in the README. Pass instances, paths and settings in through constructors, and let `main` take paths from an argument or system property with the default as fallback. Check invariants of a collection where the collection is built.
- Don't: Duplicate wiring, mix orchestration into entity packages, reach for static path constants or static factories from inside services, or claim injection where callers use statics.
- Sources: 2026-12-04-loyalty-points-lab.md, 2026-12-04-pharmacy-lab.md, 2026-12-04-cannery-tally-lab.md, 2026-12-04-loyalty-lab-student-b.md

### R13. Keep commit history short, conventional, noise-free, buildable and true (Level 2)
- Seen: 4 labs, 14 findings | Severity: high | Category: Build, delivery & version control | Last seen: 2026-12-04
- Grader said: near-duplicate "add/refresh test output" and "re-run the evidence" commits; the same subject twice in a row; a case-only rename commit; subjects over ~72 characters; no conventional prefixes; a commit claiming a setting the files don't have (see R21); "fix: correct malformed pom.xml" and "fix: remove extra braces" show a broken build reached history, so "validate the build before committing" (Build went to Level 2); `refactor:` used for README and .gitignore changes; "fix: address review findings on robustness, naming and documentation" bundles unrelated concerns; merge commits with no rationale; near-duplicate `docs:` commits fixing the same inconsistency.
- Do: Run `mvn verify` (or the lab's build) before every commit. Use accurate conventional prefixes (`feat:`, `fix:`, `refactor:` only for code restructuring, `test:`, `docs:` for README and docs, `build:` for pom, `chore:` for .gitignore and tooling), subjects of 72 characters or fewer, detail in the body. One concern per commit. Name files exactly as the brief does from the first commit. Before pushing, squash regenerated outputs, duplicates, build repairs and fix-ups into the commit they belong to (`git rebase` with fixup, asking the user first). Prefer a linear history, or give merge commits a one-line rationale. Check each message describes its diff.
- Don't: Leave "refresh output", "rename to match brief", "fix malformed pom", repeated subjects, catch-all "address review findings" commits, or paragraph-long subjects in the final history.
- Sources: 2026-12-04-loyalty-points-lab.md, 2026-12-04-pharmacy-lab.md, 2026-12-04-cannery-tally-lab.md, 2026-12-04-loyalty-lab-student-b.md, 2026-11-27-realty-pharmacy-brightline-graded.md, 2026-12-04-cannery-lab-modular-java-advanced.txt

### R3. Never use double/float for money or points; guard numeric conversions (Level 2)
- Seen: 2 labs, 7 findings | Severity: high | Category: Correctness & robustness, Readability & naming | Last seen: 2026-12-04
- Grader said: `double` multiplier mixed with BigDecimal code; `(int)(x * 1.5)` truncation; `int` multiply can overflow; totals kept as `double`; `divideToIntegralValue(...).intValue()` silently truncates and overflows, and the README admits the overflow but the code doesn't guard it (Correctness Level 2); three nested calls in one expression hide the steps; `map.merge(key, cases, Long::sum)` can silently overflow (`Math::addExact`).
- Do: Use `BigDecimal` (explicit scale and `RoundingMode`) or integer minor units for money. Convert with `intValueExact()` / `longValueExact()` or `setScale(0, RoundingMode.DOWN)` plus a range check that throws a named exception. Integer-ratio math for multipliers (`points * 3 / 2`). `Math.multiplyExact` / `addExact` where values can grow. Break chained calculations into named locals.
- Don't: Mix `double` and `BigDecimal`, cast floating-point results to `int`, call `intValue()` / `longValue()` on a BigDecimal, or document an overflow instead of guarding it.
- Sources: 2026-12-04-loyalty-points-lab.md, 2026-12-04-pharmacy-lab.md, 2026-12-04-loyalty-lab-student-b.md

### R22. Make every technical claim in analysis docs correct and confirmed (Level 2)
- Seen: 2 labs, 3 findings | Severity: high | Category: Correctness & robustness, Documentation | Last seen: 2026-12-04
- Grader said: ANALYSIS.md claims "NaN is silently accepted" for a BigDecimal, which is impossible and "undermines the analysis" (cited in two categories); DIAGNOSIS.md admits an exception name was never confirmed.
- Do: Reproduce every bug or behaviour you describe (a test, a run, the stack trace) before writing it down, and quote the real output. If something is inferred, say so plainly and why.
- Don't: Copy generic failure modes (NaN, overflow, race) onto types or code where they can't happen, or leave "I think it was..." in a deliverable.
- Sources: 2026-12-04-loyalty-lab-student-b.md, 2026-12-04-cannery-lab-student-b-first-pass.md

### R11. Keep exactly one build path, preferably Maven, and pin it
- Seen: 3 labs, 6 findings | Severity: high | Category: Build & delivery, Configuration, Test hygiene | Last seen: 2026-12-04
- Grader said: no `pom.xml` shown, so tests aren't reproducible; README leads with a hand-written `javac` line or a `find` one-liner; a `pom.xml` exists but the README and tests use raw `javac`, "either wire the build through Maven or remove the POM" (cited in Config and Build).
- Do: Commit `pom.xml` (or Gradle files) with pinned versions, and make README build/test steps `mvn clean verify` / `mvn test`. If the lab is a single-file starter run with `javac`/`java`, removing an unused pom is accepted; what matters is one path. Show the build file in the layout tree.
- Don't: Keep a build file nothing uses, or document two ways to build.
- Sources: 2026-12-04-pharmacy-lab.md, 2026-12-04-cannery-tally-lab.md, 2026-12-04-cannery-lab-student-b-first-pass.md

### R5. Validate and normalise every entry point at construction
- Seen: 3 labs, 9 findings | Severity: high | Category: Security & data protection (3x), Correctness & robustness, Readability | Last seen: 2026-12-04
- Grader said: couldn't confirm every entry point rejects null/blank; a field validated only at use time; parsed fields not trimmed, so ` STANDARD` was rejected; a member id checked only for null/blank, with no length or character rule, so unbounded strings reach the repository and messages; an exception message echoes the raw amount.
- Also cited (Correctness, 2 more labs): a constructor looping over a list or calling `List.copyOf` without `Objects.requireNonNull(list, "name")`, so a null gives a bare NPE with no field name; one parsed field (`runType`) not given the same blank check as the others; `split(",")` with no comment that fields can't contain commas.
- Do: Validate in every constructor, factory, parser and public mutator (`Objects.requireNonNull(value, "fieldName")` before any use, blank checks on every field alike, ranges, length and pattern for ids) so an invalid object can't exist. State the input format assumptions (delimiter, no quoting) in a comment. Decide the normalisation policy (trim, case) for parsed input, apply it in one place, test it, and state it in the README along with the validation points. Describe bad input in messages (field, rule broken) without echoing large or sensitive raw values.
- Don't: Validate only when the value is used later, accept unbounded ids, or reflect raw input into messages that get logged.
- Sources: 2026-12-04-pharmacy-lab.md, 2026-12-04-cannery-tally-lab.md, 2026-12-04-loyalty-lab-student-b.md

### R12. Don't commit machine-specific artefacts
- Seen: 2 labs, 3 findings | Severity: high | Category: Configuration & dependency hygiene, Build & delivery | Last seen: 2026-12-04
- Grader said: committed build logs contain absolute local paths; a baseline-output file captured the full IntelliJ command line including the user's home path.
- Do: Commit only program output (run from the terminal, or trim the IDE header). Scan text artefacts for `C:\Users`, `/home/`, `/Users/` before committing.
- Sources: 2026-12-04-loyalty-points-lab.md, 2026-12-04-loyalty-lab-student-b.md

### R20. Make tests independent, location-proof, deterministic and fast
- Seen: 3 labs, 9 findings | Severity: high | Category: Test hygiene | Last seen: 2026-12-04
- Grader said: a test reads `data/` by relative path and fails from another working directory; a test reads the committed `data/` directory, so it depends on repo state rather than a fixture; assertions depend on static global counters shared across tests; `@RepeatedTest(20)` over real data is slow; a hand-rolled harness keeps `FAILURES`/`checks` as static mutable state; a load test runs 100 full tallies in the unit suite; a test calls `Main.main` and mutates global `System.out` ("fragile under parallel execution" even with `@ResourceLock`), coupling it to console formatting.
- Do: Use `@TempDir` fixtures, test resources, or checked-in golden files. Reset or avoid shared static state (`@BeforeEach`), so test order doesn't matter. Inject the output stream (R4) and test through it; assert returned state where possible. Keep one deterministic run, plus a small repeat count only where concurrency needs it; make heavy load runs opt-in (a system property or a separate tag) (standards §9).
- Don't: Depend on the working directory, committed data, test order, static mutable state, `System.setOut`, or large repeat counts in the default suite.
- Sources: 2026-12-04-cannery-tally-lab.md, 2026-12-04-cannery-lab-student-b-first-pass.md, 2026-11-27-realty-pharmacy-brightline-graded.md, 2026-12-04-cannery-lab-modular-java-advanced.txt

### R2. Fix known weaknesses; don't just admit them in the README
- Seen: 3 labs, 4 findings | Severity: high | Category: Correctness & robustness, Structure & architecture, Documentation | Last seen: 2026-12-04
- Grader said: README admits money is still `double` and that a method still branches on a type; extension steps contradict "no existing class changes"; README admits amounts above a threshold overflow but the code neither guards nor documents it in-line (Level 2); README admits logging was deferred, so a store outage leaves no trace; scheme constants "flagged as a known next step" still cited.
- Do: Before writing a "limitations" line, try to fix it. If it truly stays, guard it in code (a named exception), give the risk, why it's acceptable for this lab, and what you'd do next. Re-read the README for statements that contradict each other or your design claims.
- Don't: Write "acknowledged but left" or "still does X" as a throwaway line.
- Sources: 2026-12-04-pharmacy-lab.md, 2026-12-04-loyalty-points-lab.md, 2026-12-04-loyalty-lab-student-b.md

### R19. Keep error messages null-safe and detailed; no silent catches
- Seen: 2 labs, 3 findings | Severity: high | Category: Error handling & observability | Last seen: 2026-12-04
- Grader said: `e.getCause().getMessage()` can NPE when the message is null; a catch with only a comment swallows detail; a default uncaught-exception handler only increments a counter and discards the exception.
- Do: Build messages null-safely (fall back to the cause's class name; `Objects.toString(msg, cause.getClass().getSimpleName())`). Every catch and handler either rethrows with context, returns a result, or logs (debug is fine for expected cases) with the offending value and stack trace.
- Sources: 2026-12-04-cannery-tally-lab.md, 2026-12-04-cannery-lab-student-b-first-pass.md

### R16. Use full-word names that say what they hold
- Seen: 2 labs, 4 findings | Severity: high | Category: Readability & naming | Last seen: 2026-12-04
- Grader said: `Path f` and `String[] p` break the otherwise full-word naming; an anonymous `BufferedReader` subclass would be clearer as a named class; `expectedScalar` actually holds held cases and should be `expectedHeld`.
- Do: Full-word names for every parameter and local (`file`, `fields`); single letters only for loop counters and obvious lambda parameters (standards §3.1). Rename variables when their meaning changes, and mirror the field they correspond to. Turn anonymous subclasses with real behaviour into small named classes.
- Don't: Let one short or stale name slip in among good ones; the grader notices inconsistency.
- Sources: 2026-12-04-cannery-tally-lab.md, 2026-12-04-cannery-lab-student-b-first-pass.md

### R29. Make every rubric deliverable readable, explicit and verifiable
- Seen: 2 labs, 6 findings | Severity: high | Category: Rubric (final grade), Documentation | Last seen: 2026-11-27
- Grader said: ANALYSIS.md / DESIGN_NOTES.md "content was not provided" or "appears truncated", so analysis and reasoning marks were held back; "does not explicitly designate and justify one of these as 'the one improvement'" (lost 40% of that criterion); added validation changed behaviour the brief said to preserve, without being flagged as deliberate; the original program is not in the repo, so old and new can't be run side by side; a `git worktree add <sha>` route to the original isn't reproducible.
- Do: Keep each deliverable short and focused, and repeat its key conclusions in a README section that links it. Use the brief's exact wording as headings ("The one improvement beyond the brief: <name>", with why it matters to this business). List every behaviour deviation under "Deliberate deviations". Keep the original program in the repo (`docs/original/` or a tag) with a command to run it.
- Don't: Bury the chosen improvement among several, change preserved behaviour silently, or rely on a long deliverable being read to the end.
- Sources: 2026-11-27-realty-pharmacy-brightline-graded.md, 2026-12-04-cannery-lab-modular-java-advanced.txt

### R28. Protect personal data, not just secrets
- Seen: 2 labs, 5 findings | Severity: high | Category: Security & data protection (3x) | Last seen: 2026-12-04
- Grader said: `toString()` prints a customer's full name (phones were masked, names weren't); `getTransactions()` exposes full patient and prescriber history to any caller; an exception message echoes the raw amount; catalog data rendered into HTML unescaped (XSS); a deploy script copies whole directories, so a stray secret would ship.
- Do: Mask or omit personal fields in `toString()` and logs consistently. Return narrow queries (by customer, by id) instead of whole histories, or document the method as internal. Escape output rendered into HTML. Deploy an explicit file list.
- Don't: Mask one personal field and print another, or hand out full records "for convenience".
- Sources: 2026-11-27-realty-pharmacy-brightline-graded.md, 2026-12-04-loyalty-lab-student-b.md

### R30. Keep whitespace and formatting consistent
- Seen: 2 labs, 6 findings | Severity: high | Category: Readability & naming | Last seen: 2026-11-27
- Grader said: trailing spaces after `{` and enum constants; stray whitespace on blank lines; two trailing blank lines at end of file; two consecutive blank lines before a class; a trailing blank line before a closing brace; mis-indented Javadoc; a wrapped message line indented one space off the 4-space continuation style.
- Do: Run the IDE formatter on every file and strip trailing whitespace on save; end files with one newline; one blank line between members; continuation indent consistent across files. The scanner flags trailing whitespace and blank-line runs.
- Don't: Hand-edit indentation, or leave formatting to the last commit.
- Sources: 2026-11-27-realty-pharmacy-brightline-graded.md

### R31. In scripts and web handlers, guard every destructive or failing step (Level 2)
- Seen: 1 lab, 8 findings | Severity: high | Category: Correctness & robustness, API & database hygiene, Configuration | Last seen: 2026-11-27
- Grader said: `find "$LOG_DIR" ... -delete` with no check that the directory exists; the access-log write isn't wrapped, so an unwritable log dir raises after the response is sent; `item['name']` assumed present, so one bad item 500s the whole page; `/version` returns 200 with `"?"` when the value is missing; only `do_GET` implemented, so other methods get an unlogged 501; config loaded into module globals at import time; a log directory hard-coded in a script while the app reads it from config; a test edits the real script with `sed` without checking the substitution happened.
- Do: Check that directories and variables exist before destructive commands (`set -euo pipefail`, `[ -d "$DIR" ] || exit 1`). Wrap side-effect I/O and log failures. Skip and log malformed records instead of failing the whole response. Return accurate status codes (500 or 503 with a message, not 200 with a placeholder). Handle or explicitly reject every HTTP method, logged. Read every path and setting from the same config/env source, loaded at startup, not import. Assert that test setup steps took effect.
- Don't: Let one bad input or one unwritable path turn into a traceback per request.
- Sources: 2026-11-27-realty-pharmacy-brightline-graded.md

### R6. Prove "behaves the same" claims with an automated golden-output test
- Seen: 1 lab, 2 findings | Severity: high | Category: Correctness & robustness, Test hygiene | Last seen: 2026-12-04
- Grader said: behaviour parity checked by eyeballing output against a text file; no test asserts the output matches the expected-output file.
- Do: When the brief says behaviour must be preserved, add a test that runs the program (capturing output via the injected stream, R4) and compares it to the committed expected-output file.
- Don't: Rely on manual comparison.
- Sources: 2026-12-04-pharmacy-lab.md

### R24. Catch narrowly, log what you catch, and don't relabel programming errors (Level 2)
- Seen: 3 labs, 8 findings | Severity: high | Category: Error handling & observability | Last seen: 2026-12-04
- Grader said: catching `RuntimeException` around a repository call relabels programming errors as `MemberLookupException` (cited in both students' loyalty labs, even when a comment justified it); a store failure wrapped but never logged, with the README admitting logging was deferred; catching `ArrayIndexOutOfBoundsException` to detect a short line; Python `except Exception` swallowing the error into `type(exc).__name__` and a bare 500, and a silenced `log_message` (Error handling went to Level 2); a domain exception extending `IllegalArgumentException`, so generic catches lose its meaning.
- Do: Catch only the exception types the call documents (or your own), wrap them with context, and log the cause once at the boundary. Give domain exceptions their own base class (`PharmacyException extends RuntimeException`). Distinguish failure kinds (timeout vs not found vs invalid). Let programming errors (NPE, IAE from your own code, AIOOBE) surface.
- Don't: `catch (RuntimeException | Exception | Throwable e)` or `except Exception` around business calls, swallow errors into a type name, silence a logger, or catch JDK runtime exceptions to make decisions.
- Sources: 2026-12-04-loyalty-lab-student-b.md, 2026-12-04-cannery-lab-student-b-first-pass.md, 2026-11-27-realty-pharmacy-brightline-graded.md

### R26. Assert your own contract precisely: your messages and fields, not JDK text or unpromised behaviour
- Seen: 2 labs, 7 findings | Severity: high | Category: Test hygiene | Last seen: 2026-12-04
- Grader said: missing-amount, missing-id and blank-id tests assert only the exception type while the README promises "one detail" per failure test; a null-id test relies on `HashMap.get(null)`; a `returnsEmptyForANullId` test asserts behaviour the interface never promises (cited in two students' loyalty labs); asserting the full message including `java.io.IOException: disk error` couples the test to JDK formatting; asserting the `Objects.requireNonNull` message `"seenAgain"` tests an implementation detail.
- Do: For exceptions you define, keep the result and assert your message or field: `var thrown = assertThrows(X.class, ...); assertEquals("...", thrown.getMessage());`. For wrapped JDK exceptions, assert your prefix and `getCause()` type. For JDK-generated exceptions (NPE from `requireNonNull`), assert the type only. Document a contract in the interface (Javadoc) before testing it, or drop the test.
- Don't: Leave a bare `assertThrows(...)` for your own exceptions, assert JDK message text, or test incidental behaviour of a collection.
- Sources: 2026-12-04-loyalty-lab-student-b.md, 2026-11-27-realty-pharmacy-brightline-graded.md, 2026-12-04-cannery-lab-modular-java-advanced.txt

### R9. Test interactions, edges and contracts, not only easy values
- Seen: 1 lab, 3 findings | Severity: medium | Category: Test hygiene | Last seen: 2026-12-04
- Grader said: no test for a tier combined with a bonus; no null-id lookup test for an `Optional` contract; test values {0, 1, 25} too thin.
- Do: For each pair of interacting features, add a combined case. Test null/empty/invalid inputs on every public contract. Include boundary and large values. Use parameterized tests.
- Sources: 2026-12-04-loyalty-points-lab.md

### R27. Make entities deterministic and class hierarchies deliberate
- Seen: 1 lab, 4 findings | Severity: medium | Category: Structure & architecture, Correctness & robustness, Readability | Last seen: 2026-11-27
- Grader said: an entity self-generates `UUID.randomUUID()`, coupling identity to the model and making runs non-deterministic (cited in two categories); `PrescriptionMedication` not `final` while sibling `OverTheCounterMedication` is; abstract bases not `sealed`, so the compiler can't check the hierarchy; the sealed-type switch's two cases are asymmetric with no comment saying why.
- Do: Inject ids (or derive them deterministically) through the constructor or a factory. Make every leaf class `final` and bases `sealed ... permits` unless extension is intended and documented. Comment a case that is handled differently on purpose.
- Sources: 2026-11-27-realty-pharmacy-brightline-graded.md, 2026-12-04-cannery-lab-modular-java-advanced.txt

### R25. Give each class and method one job; keep tooling out of production code
- Seen: 1 lab, 2 findings | Severity: medium | Category: Structure & architecture | Last seen: 2026-12-04
- Grader said: `generate()` (test-data tooling) lives in the production class with the tally logic; `tally` mixes orchestration, timeout policy and result aggregation in one method. (It accepted the single-file design itself.)
- Do: Move data generators and fixtures to test code or a separate tool class (a separate section at least, in a single-file lab). Extract aggregation, timeout handling and orchestration into separate methods.
- Don't: Mix generation, policy and aggregation in one method, even when the lab keeps everything in one file.
- Sources: 2026-12-04-cannery-lab-student-b-first-pass.md

### R17. Keep one source of truth for shared formats and constants
- Seen: 3 labs, 6 findings | Severity: high | Category: Structure & architecture, Configuration | Last seen: 2026-12-04
- Grader said: the same output string format is built in a generator and in an accumulator, so the two can drift; `FILES = 150` / `RECORDS_PER_FILE = 60` are magic constants tied to sample data; business constants live in code (accepted for a lab, still noted); `SPEND_PER_POINT` buried in a rule class instead of beside the other scheme numbers; a one-minute timeout implied only by the README instead of a named constant where it's enforced.
- Do: Put formats, messages and magic values used by more than one class into one formatter or constant, and have both sides use it (standards §2.2 DRY). Name and comment constants tied to sample data so they aren't read as production limits. Keep all scheme/business numbers together in the config class, and every limit (timeouts, sizes) as a named constant where it's enforced.
- Sources: 2026-12-04-cannery-tally-lab.md, 2026-12-04-cannery-lab-student-b-first-pass.md, 2026-12-04-loyalty-lab-student-b.md, 2026-11-27-realty-pharmacy-brightline-graded.md, 2026-12-04-cannery-lab-modular-java-advanced.txt

### R18. Handle the failure path of every operation
- Seen: 1 lab (2 submissions), 3 findings | Severity: medium | Category: Correctness & robustness | Last seen: 2026-12-04
- Grader said: on timeout, futures were never cancelled, so a blocked worker may keep running; a counter recorded a close before `super.close()`, so a failed close still counted (cited again in a later, modular rebuild of the same lab).
- Do: On timeout or error, cancel outstanding `Future`s (`cancel(true)`) as well as `shutdownNow()`, and say what happens to blocked I/O. Update counters and flags only after the operation succeeds (`super.close(); closed = true;`). See R23 for reporting a timeout as a timeout.
- Sources: 2026-12-04-cannery-tally-lab.md, 2026-12-04-cannery-lab-modular-java-advanced.txt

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

### R14. Root packages in the project, never bare generic names
- Seen: 1 lab, 1 finding | Severity: low | Category: Readability & naming | Last seen: 2026-12-04
- Grader said: top-level packages `enums` and `exception` are generic.
- Do: `com.<org>.<project>.<layer>`, per standards §3.5 and §11.1. Exception: a single-file starter the brief keeps in the default package was accepted as is.
- Sources: 2026-12-04-pharmacy-lab.md

### R15. Scope coverage and mutation tools to business code
- Seen: 1 lab, 1 finding | Severity: low | Category: Configuration & dependency hygiene | Last seen: 2026-12-04
- Grader said: PIT `targetClasses` includes the demo class, inflating the mutant count.
- Do: Point PIT `targetClasses` / JaCoCo includes at business packages; exclude `main`/demo/wiring classes.
- Sources: 2026-12-04-loyalty-points-lab.md

<!-- RULES END -->
