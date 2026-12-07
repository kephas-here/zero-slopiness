# Pre-Submit Checklist

Check each item against the actual files, not your memory of them. Mark each one pass, fail, or couldn't verify.
The grader gives one pass only, so this checklist is the real final review.

## Requirements
- [ ] Every item in the requirements map has a matching file, function, or section, and you can name it
- [ ] Names, paths, ports, and formats match what the brief specifies exactly, including file-name case
- [ ] Every required deliverable (e.g. DIAGNOSIS.md, design sketch, AI-usage doc, expected output) exists and is linked by path from the README
- [ ] Nothing the brief asked for was swapped for "something similar"

## Leftovers
- [ ] No TODO / FIXME / placeholder / "lorem ipsum" / "your-name-here"
- [ ] No commented-out code, journal comments, or banner markers
- [ ] No unused files, imports, dependencies, or boilerplate from templates
- [ ] No debug prints or stray log statements

## Docs (the grader reads the README as evidence)
- [ ] README describes this project specifically: what it does, how to build, run, and test it
- [ ] Build/test commands use the committed build tool (`mvn test`, etc.) and work from a clean clone
- [ ] Layout tree regenerated from the real file system; every package and the build file appear
- [ ] Every number (tests, classes, coverage) matches the latest real run
- [ ] Every table or figure appears, in the same form, in the evidence file it cites; no "see git log" without a CHANGELOG or SHAs
- [ ] Each shell gets its own labelled code block (no PowerShell hidden in a bash block)
- [ ] No claim the code doesn't back up; no two statements contradict each other
- [ ] No "known issue" left unfixed without risk and justification
- [ ] Says where validation happens, where errors are caught and logged

## Code
- [ ] Follows the coding standards for the language (Java: `coding-standards-java.md`)
- [ ] Comments explain why, not what
- [ ] Consistent naming and formatting; packages rooted in the project (`com.<org>.<project>...`)
- [ ] No over-engineering beyond the brief's scope
- [ ] Money/points use BigDecimal or integer units; no double/float; arithmetic that can grow is guarded
- [ ] One output channel: logger for events and failures, required output through an injected PrintStream, nothing logged and printed twice
- [ ] Every constructor, parser and public mutator validates its inputs; whitespace/case policy decided and stated
- [ ] No type-switching left after a polymorphism refactor (`instanceof`, switch on type enum)
- [ ] Wiring lives in one composition root that main and tests share; paths and settings injected, not static; services separate from model
- [ ] Full-word names for every parameter and local, no exceptions
- [ ] Formats and messages used in more than one class come from one place
- [ ] Timeouts cancel outstanding futures; counters and state change only after success
- [ ] Error messages are null-safe; every catch rethrows, returns a result, or logs with the offending value

## Tests
- [ ] Tests run green with the build tool; coverage and mutation tools scoped to business packages
- [ ] Feature interactions, null/invalid inputs, boundaries and large values are covered
- [ ] "Behaves the same" requirements have an automated golden-output test
- [ ] Tests pass from any working directory (`@TempDir` / resolved paths), in any order (no shared static state), quickly (no big repeat counts)

## Repo and history
- [ ] Build file committed with pinned versions
- [ ] No committed artefacts with absolute local paths (`C:\Users`, `/home/`, `/Users/`)
- [ ] No noise commits (duplicate "refresh output", rename-only, "fix typo"); squashed before pushing
- [ ] Zero AI attribution in commits, PR text, code, or docs (no Co-Authored-By AI trailers, no "Generated with"); AI use appears only in AI-USAGE.md
- [ ] Every commit has a conventional prefix (`feat:`, `fix:`, `docs:` ...) and a subject of 72 characters or fewer

## Verification
- [ ] Code was run; tests pass. If not run, say so plainly
- [ ] No invented output, screenshots, or numbers

## Grader rules
- [ ] Every rule in `grader-rules.md` with severity high was checked explicitly

<!-- Trainer appends checks below this line when new high-frequency rules appear -->

## Level 2 traps (each one costs a category double; see grader-profile.md)
- [ ] Every number, version and setting in README, analysis docs and commit messages matches the file that defines it (pom thresholds, Java release, test counts) (R21)
- [ ] Every technical claim in DIAGNOSIS/ANALYSIS was reproduced; nothing impossible for the type (NaN on BigDecimal), nothing "not confirmed" (R22)
- [ ] Every weakness the README admits is either fixed or guarded in code with a named exception (R2, R3)
- [ ] Input is validated before use (field count, then type, then values); no runtime exceptions caught as control flow; timeouts reported as timeouts (R23)
- [ ] No narrowing `intValue()`/`longValue()`; sums that can grow use `Math.addExact` (R3)
- [ ] Catches are narrow, log the cause once, and domain exceptions have their own base class (R24)
- [ ] No god class: generation, stress/load harness, CLI parsing and core logic each in their own class (R25)
- [ ] Python servers: `except` keeps the message and logs the traceback to stderr; `log_message` not silenced; log writes wrapped; config loaded at startup (R24, R31)
- [ ] `mvn verify` ran before every commit; no "fix malformed pom" / "fix syntax" commits; prefixes accurate (`docs:` for README, `chore:` for .gitignore); one concern per commit (R13)

## Emptying categories (Level 0 = the category is left out)
- [ ] Formatter run on every file; no trailing whitespace, doubled blank lines, or blank lines at end of file; sibling classes have consistent modifiers (`final`/`sealed`) (R27, R30)
- [ ] Entities take their ids from outside; no `UUID.randomUUID()` in the model (R27)
- [ ] Paths and limits are named constants with an override (argument or property); business numbers live together in config (R7, R17)
- [ ] Failure tests assert your own messages and fields; JDK exceptions by type only; no test of behaviour the interface doesn't promise; no `System.setOut`; no test reading committed `data/` (R20, R26)
- [ ] Personal fields masked in `toString()` and logs; no getter hands out a whole history (R28)
- [ ] CLI arguments validated with a usage message; only `main` calls `System.exit` (R4, R23)
- [ ] Tests derive expected counts from their own fixture; timing limits in seconds; heavy runs tagged or opt-in (R20)
- [ ] Sibling exceptions and classes share constructor shapes and modifiers; no no-op `catch { throw e; }`; decimals held as `BigDecimal`, not strings (R3, R24, R27)
- [ ] `.gitignore` covers build output, archives, `.env`, IDE files; plugin versions pinned the same way (R34)
- [ ] Servers: each port, interface and auth need documented; plain-HTTP URLs commented; config path required from the environment (R32)
- [ ] One build path only: Maven wired into the README, or no pom; commands portable (no Windows `;` classpath) (R1, R11)

## Rubric (final grade = rubric − sloppiness)
- [ ] Each deliverable is short enough to be read whole, and its key conclusions are repeated in the README (R29)
- [ ] "The one improvement beyond the brief" has its own heading and business justification (R29)
- [ ] Deliberate behaviour deviations are listed; the original program is in the repo with a run command (R29)
- [ ] Every markdown deliverable previewed rendered: tables with pipes, fenced code with normal spacing, no mid-sentence wraps, numbered lists in order (R33)
- [ ] Claims (test counts, "runs on every build", work order) backed by pasted output, test class names or commit hashes; evidence files indexed in the README; prerequisites with versions (R1, R29)
- [ ] Every risk/handover table row names its guard (R2)
- [ ] When the brief requires an order of work, the README lists the commit hashes oldest first, labelled as such; no run of vague `chore:`/"updates to X" commits on docs (R13, R29)
- [ ] Evidence files have the command and date; no template placeholders; every referenced image is committed (R1)
