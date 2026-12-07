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
Source key: `psk` = 2026-12-06-four-labs-psk.md (batch-job rescue, Python storefront, AI-code standards clean-up, inherited-codebase rescue); `c3` = 2026-12-07-cannery-lab-student-c.md.

---

<!-- RULES START -->

### R21. Make docs, config, comments and commit messages agree with each other (Level 2)
- Seen: 3 labs, 9 findings | Severity: high | Category: Configuration, Build & version control, Documentation, Readability | Last seen: 2026-12-06
- Grader said: `pom.xml` sets `mutationThreshold` 80 but the README says 90 and a commit says it set it, so "the history is not trustworthy" (Config, Build and Docs all Level 2); compiler release 21 but README says JDK 25; a comment lists three fixed tiers while the design allows any; a README release note claims a timeout change that HANDOVER.md says never happened (cited in Build and Docs, Level 1), echoed by a stray NOTES.md.
- Do: Before submitting, list every number, version and setting the README, analysis/handover docs and commit messages state, and check each against the file that defines it (`pom.xml`, code, config, evidence). Say once which version of the code the README documents. Pin and document the JDK you ran. Keep comments in line with the design.
- Don't: Change a value without updating every doc that states it, write a commit message the diff doesn't support, or keep release notes for changes that didn't happen.
- Sources: 2026-12-04-loyalty-lab-student-b.md, 2026-12-04-cannery-lab-student-b-first-pass.md, psk

### R1. Make the README match the repo and its evidence exactly
- Seen: 7 labs, 28 findings | Severity: high | Category: Documentation & completeness, Readability, Build, Configuration, Test hygiene | Last seen: 2026-12-06
- Grader said: layout tree omits packages; a results table cites numbers not in its evidence file; "see git log" isn't verifiable offline; README claims 24 tests when there are fewer; a referenced image not committed; "download JUnit jars manually"; a personal clone URL; evidence files that are bare PASS/FAIL with no command or date; an incident note left as a template; tables cut off mid-row (twice in one lab); Windows-only `;` classpath.
- Also cited (psk): no JDK/Maven version prerequisites; raw-JDK steps that silently need `mvn` to have run first; a confusingly worded expected-output note; evidence files referenced but not indexed; a README step that omits when a new class is needed; Coding Standards § references with no link to the document; a coverage exclusion (`Demo`) not mentioned beside the 100% gate.
- Do: Generate the layout tree from the file system just before submitting. Every number and table must appear, in the same form, in the evidence file it cites. Link every deliverable by exact path in a "Deliverables" list, and add a one-line index of evidence files (file, what it shows). State prerequisites with versions. Make each documented path work on its own. Prefer the build tool (`mvn test`) over shell-specific commands. Count tests from `Tests run:`, give evidence files a command-and-date header, fill in or delete templates and orphan notes. Re-read every table row to its end.
- Don't: Hand-write trees or tables from memory, leave numbers from an earlier run, cite documents the reader can't open, or point readers somewhere they can't check.
- Sources: 2026-12-04-loyalty-points-lab.md, 2026-12-04-pharmacy-lab.md, 2026-12-04-cannery-tally-lab.md, 2026-12-04-loyalty-lab-student-b.md, 2026-12-04-cannery-lab-student-b-first-pass.md, 2026-11-27-realty-pharmacy-brightline-graded.md, psk

### R13. Keep commit history short, conventional, noise-free, buildable and true (Level 2)
- Seen: 8 labs, 22 findings | Severity: high | Category: Build, delivery & version control | Last seen: 2026-12-07
- Grader said: near-duplicate "refresh test output", "docs: add final ... evidence" and "chore: final tidy" commits ("squash into fewer meaningful commits"); the same subject twice; subjects over ~72 characters; mixed or missing conventional prefixes; "fix: correct malformed pom.xml" shows a broken build reached history (Build Level 2); `refactor:` for README changes; catch-all "address review findings" commits; merge commits with no rationale; a force-push of `main` mentioned in CONTRIBUTING but not explained in the handover; three `chore:` WIP updates to DIAGNOSIS.md plus `chore:` where `docs:` belonged put Build at Level 2 with no broken build (with an order claim the grader got wrong by reading the newest-first list as oldest-first).
- Do: Run the build before every commit. Use one convention throughout with accurate prefixes (`feat:`, `fix:`, `refactor:` for code only, `test:`, `docs:`, `build:`, `chore:`), subjects ≤72 characters, one concern per commit. Squash regenerated outputs, duplicates, evidence churn and build repairs into the commit they belong to before pushing (ask the user first). Explain any history rewrite in the handover/README with the reason.
- Don't: Leave "refresh output", "final tidy", "updates to X", "fix malformed pom", repeated subjects, or unexplained force-pushes in the final history.
- Sources: 2026-12-04-loyalty-points-lab.md, 2026-12-04-pharmacy-lab.md, 2026-12-04-cannery-tally-lab.md, 2026-12-04-loyalty-lab-student-b.md, 2026-11-27-realty-pharmacy-brightline-graded.md, 2026-12-04-cannery-lab-modular-java-advanced.txt, psk, c3

### R24. Catch narrowly, keep the cause, and don't relabel programming errors (Level 2)
- Seen: 5 labs, 13 findings | Severity: high | Category: Error handling & observability | Last seen: 2026-12-06
- Grader said: catching `RuntimeException` around a repository call relabels programming errors; a store failure wrapped but never logged; catching `ArrayIndexOutOfBoundsException` to detect a short line; Python `except Exception` keeping only `type(exc).__name__`, so incidents "can never be diagnosed", plus `log_message` silenced and tracebacks lost (Error handling Level 2 in both Python labs); a no-op `catch (FreightException e) { throw e; }`; bare `IllegalArgumentException` instead of a domain exception, so callers can't tell bad config from other errors.
- Do: Catch only the types the call documents, wrap them with context, and log the cause once (message and traceback; stderr in a Python server) at the boundary. Give domain exceptions their own base class and use it for your own validation failures. Express "rethrow ours, wrap the rest" plainly, without no-op catches. Distinguish failure kinds. Let programming errors surface.
- Don't: `catch (RuntimeException | Exception | Throwable e)` or `except Exception` around business calls, swallow an error into its type name, silence a logger, or rethrow what you just caught.
- Sources: 2026-12-04-loyalty-lab-student-b.md, 2026-12-04-cannery-lab-student-b-first-pass.md, 2026-11-27-realty-pharmacy-brightline-graded.md, psk

### R23. Validate input before using it, and report the right error (Level 2)
- Seen: 4 labs, 9 findings | Severity: high | Category: Correctness & robustness, Error handling | Last seen: 2026-12-07
- Grader said: a short line detected by catching `ArrayIndexOutOfBoundsException`; the count parsed before the type was checked; a timed-out task reported like any other failure; a repository returning `null` would NPE outside the try; `Integer.parseInt(args[i])` on bad CLI input throws a stack trace; a `threads` argument of 0 reaches `newFixedThreadPool` and fails opaquely (CLI parsing cited again, under Error handling); a sort key that returns `Integer.MAX_VALUE` for an id it can't parse, "silently sorting malformed run ids last rather than surfacing them".
- Do: Check structure first (field count, null, blank), then the discriminating field, then values, with messages naming the line and field. Validate every CLI argument (number format, range) and print a usage message with a non-zero exit code. Distinguish a timeout from a task failure. Guard every return value that could be null (prefer `Optional`). Reject or report a value that doesn't match its expected shape instead of falling back to a sentinel.
- Don't: Use runtime exceptions as control flow, pass raw CLI values to library calls, hide malformed data behind `MAX_VALUE`/`-1` defaults, or let one failure masquerade as another.
- Sources: 2026-12-04-cannery-lab-student-b-first-pass.md, 2026-12-04-loyalty-lab-student-b.md, psk, c3

### R25. Split god classes: one job per class, tooling out of production code (Level 2)
- Seen: 3 labs, 7 findings | Severity: high | Category: Structure & architecture | Last seen: 2026-12-06
- Grader said: one `BatchTally` class held CLI dispatch, parsing, the thread pool, merging, data generation and the stress harness, "split generation and stress into their own classes so the tally core is isolated" (Structure Level 2); `generate()` lived in the production class; `tally` mixed orchestration, timeout policy and aggregation; a request handler appended to the log file inline instead of through a `_log()` helper.
- Do: Give generation (`DataGenerator`), stress/load harnesses (`StressRunner`), CLI parsing and the core logic their own classes, even in a lab that started as one file. Extract aggregation, timeout handling, logging and orchestration into separate methods. Group remaining constants by the job that uses them.
- Don't: Keep test-harness or data-generation code in the class the grader is judging, or let one class grow past one clear job.
- Sources: 2026-12-04-cannery-lab-student-b-first-pass.md, psk

### R4. One output channel, injectable output, exit codes only in main
- Seen: 5 labs, 8 findings | Severity: high | Category: Error handling & observability, Readability & naming | Last seen: 2026-12-06
- Grader said: success via `System.out` but failures via Logger; a rejection both logged and printed; no logging, so refusals vanish; a service writes straight to `System.out`; `System.exit` inside `reportFailure` makes it untestable ("return an exit code to `main`"); `System.out` as the only observability in the codebase.
- Do: Use a logger for events and failures (WARN for expected rejections, ERROR for bugs). Write program output through an injected `PrintStream`/`Writer` that only `main` binds to `System.out`. Helpers return an exit code or throw; only `main` calls `System.exit`. Say in the README where the logging boundary is.
- Don't: Log and print the same message, hard-wire `System.out` in services, or exit from deep inside the program.
- Sources: 2026-12-04-loyalty-points-lab.md, 2026-12-04-pharmacy-lab.md, 2026-12-04-cannery-tally-lab.md, 2026-12-04-loyalty-lab-student-b.md, psk

### R20. Make tests independent, location-proof, deterministic and fast
- Seen: 4 labs, 12 findings | Severity: high | Category: Test hygiene | Last seen: 2026-12-06
- Grader said: tests read the committed `data/` by relative path; assertions depend on static global counters; `@RepeatedTest(20)` or `RUNS = 50` concurrent runs over real data make the suite slow; a test asserts `SAMPLE_FILES = 150`, hard-coding the data set size; 200 ms timing limits "can be flaky on loaded CI"; a test calls `Main.main` and swaps `System.out`.
- Do: Use `@TempDir` fixtures or test resources, and derive expected counts from the fixture you built. Avoid shared static state. Inject the output stream (R4). Keep one deterministic run plus a small repeat count where concurrency needs it; tag heavy runs as slow or make them opt-in. Give timing tests wide margins (seconds, not milliseconds) and say why in a comment (standards §9).
- Don't: Depend on the working directory, committed data, test order, static mutable state, `System.setOut`, tight timing, or large repeat counts in the default suite.
- Sources: 2026-12-04-cannery-tally-lab.md, 2026-12-04-cannery-lab-student-b-first-pass.md, 2026-11-27-realty-pharmacy-brightline-graded.md, 2026-12-04-cannery-lab-modular-java-advanced.txt, psk

### R2. Fix known weaknesses; don't just admit them
- Seen: 5 labs, 8 findings | Severity: high | Category: Correctness & robustness, Structure, Documentation | Last seen: 2026-12-06
- Grader said: README admits money is still `double`, "either fix it or state explicitly why it is out of scope"; an admitted overflow with no guard (Level 2); logging deferred, so an outage leaves no trace; a HANDOVER row with `–` under "Guarded by" while every other row cites a test; `shutdownNow()` only interrupts running tasks, "worth a comment on the residual risk".
- Do: Before writing a "limitations" line, try to fix it. If it truly stays, guard it in code, state the risk, why it's out of scope for this lab, and what you'd do next. Every row of a risk/handover table names its guard (a test, a policy item) or says "unguarded" with the reason.
- Don't: Write "acknowledged but left" or leave a blank guard cell.
- Sources: 2026-12-04-pharmacy-lab.md, 2026-12-04-loyalty-points-lab.md, 2026-12-04-loyalty-lab-student-b.md, psk

### R7. Wire dependencies in one place, inject configuration, keep policy out of the orchestrator
- Seen: 5 labs, 10 findings | Severity: high | Category: Structure & architecture, Configuration | Last seen: 2026-12-07
- Grader said: registry assembled in `main` and rebuilt in a test; a facade in `model/`; a static `DEFAULT_DATA_DIR = Path.of("data")` with no override (cited again for `data` and `output/held-runs.txt`, under Configuration); static factories as a hidden global while the README claims injection; the zone catalogue baked into a static factory on the repository; heavy-item threshold and surcharge hard-coded in the calculator instead of a `SurchargePolicy`.
- Do: Put wiring and catalogue data in one composition/config class that `main` and tests both use; keep repositories pure lookups. Put tunable business rules behind a policy object injected into the orchestrator. Pass paths and settings through constructors, with `main` taking overrides from arguments or properties.
- Don't: Duplicate wiring, reach for static paths or factories from services, or hard-code rules in the class that orchestrates them.
- Sources: 2026-12-04-loyalty-points-lab.md, 2026-12-04-pharmacy-lab.md, 2026-12-04-cannery-tally-lab.md, 2026-12-04-loyalty-lab-student-b.md, psk, c3

### R3. Never use double/float for money; keep numeric types honest (Level 2)
- Seen: 3 labs, 10 findings | Severity: high | Category: Correctness & robustness, Readability & naming | Last seen: 2026-12-06
- Grader said: `double` multipliers mixed with BigDecimal; `(int)(x * 1.5)` truncation; `int` multiply can overflow; `intValue()` silently truncates and the README admits it (Level 2); `merge(..., Long::sum)` can overflow; multipliers stored as strings (`"1.5"`) and parsed in the constructor, and money factories taking `String`, "so the type is honest" only with `new BigDecimal("1.5")`.
- Do: `BigDecimal` with explicit scale and `RoundingMode`, or integer minor units. Hold decimals as `BigDecimal` fields from the start; if a factory takes strings for exactness, say so in its Javadoc. Convert with `intValueExact()` or a range check. `Math.addExact`/`multiplyExact` where values grow. Break chained calculations into named locals.
- Don't: Mix `double` and `BigDecimal`, keep numbers as strings, or call `intValue()`/`longValue()` on a BigDecimal.
- Sources: 2026-12-04-loyalty-points-lab.md, 2026-12-04-pharmacy-lab.md, 2026-12-04-loyalty-lab-student-b.md, psk

### R5. Validate and normalise every entry point at construction
- Seen: 4 labs, 12 findings | Severity: high | Category: Security & data protection (3x), Correctness & robustness, Readability | Last seen: 2026-12-06
- Grader said: couldn't confirm every entry point rejects null/blank; a field validated only at use time; parsed fields not trimmed; ids with no length or character rule; an exception echoes the raw amount; a list constructor without `requireNonNull`; `baseCost(weightKg)` and `applyTo(cost)` with no null check, so a plug-in passing null gets an NPE "with no domain message".
- Do: Validate in every constructor, factory, parser and public method (`Objects.requireNonNull(value, "fieldName")` before use, blank checks alike, ranges, id length and pattern) so an invalid object can't exist and bad input fails with a domain message. State input format assumptions in a comment and the normalisation policy in the README.
- Don't: Validate only later, accept unbounded ids, or reflect raw input into logged messages.
- Sources: 2026-12-04-pharmacy-lab.md, 2026-12-04-cannery-tally-lab.md, 2026-12-04-loyalty-lab-student-b.md, psk

### R16. Use full-word names that say what they hold and do
- Seen: 5 labs, 9 findings | Severity: high | Category: Readability & naming | Last seen: 2026-12-07
- Grader said: `Path f`, `String[] p`, a Python loop `for i in items`; `expectedScalar` that holds held cases; switch cases binding pattern variables `d`/`e` that are never used ("use `case Domestic ignored ->`"); `StressCounts` also controls printing, so "the name hides that it also controls output"; a cryptic inline `(char) ('A' + (fileIndex % LINE_COUNT))`; a regex with no note on the input shape it expects.
- Do: Full-word names for every parameter and local (`file`, `item`); single letters only for loop counters (standards §3.1). Name unused pattern variables `ignored` (or `_` on Java 22+). Rename when meaning changes. A class name covers everything it does; if it can't, split the class (R25). Move cryptic expressions into small named helpers (`lineIdFor(index)`), and put an example of the expected input beside every regex.
- Don't: Let one short or stale name slip in among good ones.
- Sources: 2026-12-04-cannery-tally-lab.md, 2026-12-04-cannery-lab-student-b-first-pass.md, psk, c3

### R17. Keep one source of truth for shared formats and constants
- Seen: 6 labs, 10 findings | Severity: high | Category: Structure & architecture, Configuration | Last seen: 2026-12-07
- Grader said: one output format built in two classes; `FILES = 150` magic constants tied to sample data, sitting among runtime constants (cited again: "document them as fixed sample-data parameters"); `SPEND_PER_POINT` buried in a rule class; a timeout implied only by the README; `VERSION=1.2` duplicated in config, README and `/version`; business-tunable values compiled in (accepted, still noted).
- Do: Put shared formats, messages and magic values in one constant or formatter. Group constants by use (generation vs runtime) and comment those tied to sample data. Keep business numbers together in config and every limit as a named constant where it's enforced. Have one source for the version, or note the coupling.
- Sources: 2026-12-04-cannery-tally-lab.md, 2026-12-04-cannery-lab-student-b-first-pass.md, 2026-12-04-loyalty-lab-student-b.md, 2026-11-27-realty-pharmacy-brightline-graded.md, 2026-12-04-cannery-lab-modular-java-advanced.txt, psk, c3

### R11. Keep exactly one build path, preferably Maven, and pin it
- Seen: 4 labs, 7 findings | Severity: high | Category: Build & delivery, Configuration, Test hygiene | Last seen: 2026-12-06
- Grader said: no `pom.xml`, so tests aren't reproducible; README leads with a hand-written `javac` line; an unused pom beside raw `javac`, "either wire the build through Maven or remove the POM"; build instructions use raw `javac` while the tests need Maven.
- Do: Commit `pom.xml` with pinned versions and make README steps `mvn clean verify` / `mvn test`. A single-file starter run with `javac`/`java` and no tests may drop the pom; what matters is one path that builds and tests.
- Don't: Keep a build file nothing uses, or document a build that can't run the tests.
- Sources: 2026-12-04-pharmacy-lab.md, 2026-12-04-cannery-tally-lab.md, 2026-12-04-cannery-lab-student-b-first-pass.md, psk

### R12. Don't commit machine-specific artefacts
- Seen: 3 labs, 4 findings | Severity: high | Category: Configuration, Build & delivery | Last seen: 2026-12-06
- Grader said: committed build logs and evidence files contain absolute local paths (`C:\Users\<name>\Desktop\...`); a baseline file captured the IntelliJ command line.
- Do: Commit only program output (run from the terminal, or trim the header). Scan text artefacts for `C:\Users`, `/home/`, `/Users/` before committing; the scanner flags them.
- Sources: 2026-12-04-loyalty-points-lab.md, 2026-12-04-loyalty-lab-student-b.md, psk

### R19. Keep error messages null-safe, specific and complete
- Seen: 4 labs, 8 findings | Severity: high | Category: Error handling & observability, Readability | Last seen: 2026-12-07
- Grader said: `e.getCause().getMessage()` can NPE; a `describe` that yields "null (...)" and builds its text two different ways; a global default uncaught-exception handler installed and never restored; a catch with only a comment; an uncaught-exception handler that only counts; a stress failure printed with `ex.toString()`, losing the cause chain built elsewhere; a vague `"worker failed"` message.
- Do: Build messages null-safely (fall back to the cause's class name). Reuse one helper to render an exception with its cause chain everywhere. Name the cause class and the item (file, line) in every failure message. Every catch rethrows with context, returns a result, or logs. Avoid global handlers; if one is needed, save the previous handler, restore it in `finally`, and log what it receives.
- Sources: 2026-12-04-cannery-tally-lab.md, 2026-12-04-cannery-lab-student-b-first-pass.md, psk, c3

### R26. Assert your own contract precisely, and name tests for what they prove
- Seen: 4 labs, 10 findings | Severity: high | Category: Test hygiene | Last seen: 2026-12-06
- Grader said: failure tests assert only the exception type; a test relies on `HashMap.get(null)`; a test asserts behaviour the interface never promises; asserting `java.io.IOException: disk error` or `Objects.requireNonNull` messages couples tests to the implementation (cited in two more labs); one exception branch asserts a field but not its message; a test name claims a pricing rule when it only proves the seam.
- Do: For your own exceptions, assert your message or field (`var thrown = assertThrows(...)`). For wrapped JDK exceptions, assert your prefix and `getCause()` type; for JDK-generated ones, the type only. Document a contract before testing it. Name each test for exactly what its assertions prove.
- Don't: Leave bare `assertThrows` for your own exceptions, assert JDK text, or overstate in a test name.
- Sources: 2026-12-04-loyalty-lab-student-b.md, 2026-11-27-realty-pharmacy-brightline-graded.md, 2026-12-04-cannery-lab-modular-java-advanced.txt, psk

### R31. In scripts and web handlers, guard every destructive or failing step (Level 2)
- Seen: 2 labs, 12 findings | Severity: high | Category: Correctness & robustness, API & database hygiene, Configuration | Last seen: 2026-12-06
- Grader said: `find ... -delete` with no directory check; the access-log write after the response is sent isn't wrapped (both Python labs, Correctness Level 2 both times); `item['name']` assumed present; `/version` returns 200 with `"?"`; config loaded into module globals at import; `open()` with no encoding guard; `serve_forever()` on `0.0.0.0` with no graceful shutdown or comment; a test edits a script with `sed` without checking it took effect.
- Do: `set -euo pipefail` and existence checks before destructive commands. Wrap side-effect I/O and log failures to stderr. Skip and log malformed records. Return accurate status codes. Load config at startup, not import. Pass `encoding=` to `open()`. Handle shutdown (`KeyboardInterrupt`, `server_close()`), or comment why not. Assert that test setup took effect.
- Don't: Let one bad input or unwritable path turn into a traceback per request.
- Sources: 2026-11-27-realty-pharmacy-brightline-graded.md, psk

### R33. Make every deliverable render correctly
- Seen: 3 labs, 8 findings | Severity: high | Category: Readability, Documentation | Last seen: 2026-12-06
- Grader said: a pasted code snippet double-spaced with blank lines between every member; a comparison table that lost its pipes, so "the key design argument renders as an unreadable list"; a sentence hard-wrapped mid-line; two tables cut off mid-row; an assumptions list numbered 11, 13, 12.
- Do: Preview every markdown file rendered (GitHub or IDE preview) before submitting, and when pasting a deliverable into a form, paste the rendered text or check it after pasting. Keep tables with header and pipes, code in fenced blocks with normal spacing, paragraphs unwrapped or wrapped at sentence ends, numbered lists sequential.
- Don't: Submit a document you haven't seen rendered.
- Sources: 2026-11-27-realty-pharmacy-brightline-graded.md, psk

### R29. Make every rubric deliverable readable, explicit and verifiable
- Seen: 4 labs, 10 findings | Severity: high | Category: Rubric (final grade), Documentation, Test hygiene, Correctness, Build | Last seen: 2026-12-07
- Grader said: ANALYSIS.md "not provided" or "appears truncated", so marks were held back; the one improvement not explicitly designated; changed behaviour not flagged as deliberate; the original program not in the repo; claims like "21 tests" and "the diff runs on every build" asserted only in prose, "cite the test class or paste the `mvn test` summary"; the required order (diagnosis before code) only inferable, so "confirm the commit hash of DIAGNOSIS.md"; in another lab the grader misread the newest-first log and cited the diagnosis as coming after the fix.
- Do: Keep deliverables short, with key conclusions repeated in the README. Use the brief's wording as headings. List deliberate deviations. Keep the original program with a run command. Back each claim with pasted evidence (test summary, test class name, CI link). When the brief requires an order of work, list the commit hashes that show it in the README, oldest first, labelled as such.
- Don't: Rely on a long deliverable being read to the end, or on claims the reader can't check.
- Sources: 2026-11-27-realty-pharmacy-brightline-graded.md, 2026-12-04-cannery-lab-modular-java-advanced.txt, psk, c3

### R32. State what a service exposes and keep its config out of the repo path
- Seen: 1 lab, 3 findings | Severity: high | Category: Security & data protection (3x) | Last seen: 2026-12-06
- Grader said: the server binds `0.0.0.0` with no auth, "note in HANDOVER that only 8080 is exposed"; `UPSTREAM_URL=http://...` needs "a comment that this must never point off-host without TLS"; the config path falls back to a repo-relative file.
- Do: Document each listening port, its interface and whether it needs auth. Comment plain-HTTP URLs with why they're safe (loopback only). Require the config path from the environment in deployment (the unit file sets it) and fail clearly if it's missing.
- Don't: Bind every interface or fall back to repo files without saying why.
- Sources: psk

### R34. Keep hygiene files complete and version pinning consistent
- Seen: 2 labs, 3 findings | Severity: high | Category: Configuration & dependency hygiene | Last seen: 2026-12-06
- Grader said: `.gitignore` covers only `__pycache__/` and `*.pyc`, "add `*.tar.gz`, `.env`, and editor files"; the surefire version pinned inline while other plugins use properties; a default path built with `os.path.dirname(__file__)` and `..` is fragile.
- Do: `.gitignore` covers build output, archives, env files, IDE folders and OS files from the first commit. Pin every dependency and plugin version the same way (all in `<properties>`). Resolve default paths with `abspath`/`Path.resolve`, or require them from config.
- Sources: psk

### R28. Protect personal data, not just secrets
- Seen: 2 labs, 5 findings | Severity: high | Category: Security & data protection (3x) | Last seen: 2026-12-04
- Grader said: `toString()` prints a customer's full name; `getTransactions()` exposes full history; an exception echoes the raw amount; catalog data rendered into HTML unescaped; a deploy script copies whole directories.
- Do: Mask or omit personal fields in `toString()` and logs consistently. Return narrow queries. Escape output rendered into HTML. Deploy an explicit file list.
- Don't: Mask one personal field and print another, or hand out full records "for convenience".
- Sources: 2026-11-27-realty-pharmacy-brightline-graded.md, 2026-12-04-loyalty-lab-student-b.md

### R30. Keep whitespace and formatting consistent
- Seen: 2 labs, 7 findings | Severity: high | Category: Readability & naming | Last seen: 2026-12-06
- Grader said: trailing spaces; whitespace on blank lines; doubled blank lines; mis-indented Javadoc and continuation lines; five Python modules imported on one line ("one import per line per PEP 8").
- Do: Run the formatter on every file (PEP 8 for Python), strip trailing whitespace, end files with one newline, one blank line between members, one import per line. The scanner flags trailing whitespace, blank-line runs and multi-imports.
- Sources: 2026-11-27-realty-pharmacy-brightline-graded.md, psk

### R27. Make entities deterministic and class hierarchies consistent
- Seen: 3 labs, 5 findings | Severity: high | Category: Structure, Correctness, Readability | Last seen: 2026-12-06
- Grader said: an entity self-generates `UUID.randomUUID()`; one leaf class not `final` while its sibling is; bases not `sealed`; asymmetric switch cases with no comment; `UnknownServiceLevelException` requires a cause while sibling `UnknownZoneException` doesn't, an "inconsistent shape across the exception hierarchy".
- Do: Inject ids through constructors. Make leaves `final` and bases `sealed ... permits`. Give sibling classes the same constructor shapes and modifiers. Comment a case handled differently on purpose.
- Sources: 2026-11-27-realty-pharmacy-brightline-graded.md, 2026-12-04-cannery-lab-modular-java-advanced.txt, psk

### R18. Handle the failure path of every operation
- Seen: 3 labs, 6 findings | Severity: high | Category: Correctness & robustness | Last seen: 2026-12-07
- Grader said: on timeout, futures were never cancelled; `InterruptedException` from joining futures propagates and leaves the report unbuilt; futures joined after the try-with-resources pool closed were read as unsafe (wrongly, since `close()` waits, but cited); a counter recorded a close before `super.close()`; `shutdownNow()` cancels queued tasks but a task ignoring interrupts could still delay `close()`.
- Do: On timeout or error, cancel outstanding `Future`s and `shutdownNow()`, and comment what happens to a task that ignores interrupts. Update counters only after the operation succeeds. Join futures inside the pool's `try` block. Handle `InterruptedException` deliberately: restore the interrupt flag and report the run as incomplete. See R23 for reporting a timeout as a timeout.
- Sources: 2026-12-04-cannery-tally-lab.md, 2026-12-04-cannery-lab-modular-java-advanced.txt, psk, c3

### R15. Scope coverage and mutation tools to business code, and say so
- Seen: 2 labs, 2 findings | Severity: high | Category: Configuration, Documentation | Last seen: 2026-12-06
- Grader said: PIT `targetClasses` includes the demo class; the README states a 100% gate without mentioning the `Demo` exclusion.
- Do: Point PIT/JaCoCo at business packages, exclude `main`/demo/wiring, and list the exclusions beside the gate in the README.
- Sources: 2026-12-04-loyalty-points-lab.md, psk

### R22. Make every technical claim in analysis docs correct and confirmed (Level 2)
- Seen: 2 labs, 3 findings | Severity: high | Category: Correctness & robustness, Documentation | Last seen: 2026-12-04
- Grader said: ANALYSIS.md claims "NaN is silently accepted" for a BigDecimal, which is impossible; DIAGNOSIS.md admits an exception name was never confirmed.
- Do: Reproduce every behaviour you describe (a test, a run, the stack trace) before writing it down, and quote the real output. Mark inferences as inferences.
- Don't: Copy generic failure modes onto types where they can't happen.
- Sources: 2026-12-04-loyalty-lab-student-b.md, 2026-12-04-cannery-lab-student-b-first-pass.md

### R6. Prove "behaves the same" claims with an automated golden-output test
- Seen: 1 lab, 2 findings | Severity: high | Category: Correctness & robustness, Test hygiene | Last seen: 2026-12-04
- Grader said: parity checked by eyeballing output against a text file.
- Do: When behaviour must be preserved, add a test that runs the program through the injected stream (R4) and compares it to the committed expected-output file. Paste its name in the README (R29).
- Sources: 2026-12-04-pharmacy-lab.md

### R9. Test interactions, edges and contracts, not only easy values
- Seen: 2 labs, 5 findings | Severity: medium | Category: Test hygiene | Last seen: 2026-12-06
- Grader said: no test for a tier combined with a bonus; test values {0, 1, 25} too thin; scripts covered by only three checks; no tests for `/health`, `/version` or the 500 path.
- Do: Add combined cases for interacting features, null/invalid inputs on every contract, boundaries, parameterized tests. For a server, test each endpoint and the error path against a threaded server on an ephemeral port; test each script's exit codes.
- Sources: 2026-12-04-loyalty-points-lab.md, psk

### R8. Use polymorphism fully: no residual type checks
- Seen: 1 lab, 1 finding | Severity: medium | Category: Structure & architecture | Last seen: 2026-12-04
- Grader said: `dispense` still branches on `PRESCRIPTION` for one output detail.
- Do: Move type-specific behaviour into the subtype. Search for `instanceof`, type-enum switches and `getType() ==` after the refactor.
- Sources: 2026-12-04-pharmacy-lab.md

### R10. Make sure no custom exception can escape uncaught
- Seen: 1 lab, 1 finding | Severity: medium | Category: Error handling & observability | Last seen: 2026-12-04
- Do: Trace every throw site of each custom exception to its catch; catch at one boundary named in the README; test the failure path.
- Sources: 2026-12-04-pharmacy-lab.md

### R14. Root packages in the project, never bare generic names
- Seen: 1 lab, 1 finding | Severity: low | Category: Readability & naming | Last seen: 2026-12-04
- Do: `com.<org>.<project>.<layer>` (standards §3.5, §11.1), not top-level `enums`/`exception`. A default-package starter the brief keeps was accepted.
- Sources: 2026-12-04-pharmacy-lab.md

<!-- RULES END -->
