# How the Sloppiness Checker Grades

What we know about the AmaliTech "Professional Hygiene Check" from real reports. Maintained by the trainer; update it when a new log shows something different.
Evidence so far: 15 reports (2026-11-26 to 2026-12-07) across 8 labs: Java (cannery tally, loyalty points, pharmacy, a batch-job rescue, an AI-code standards clean-up, an inherited-codebase rescue) and Python/shell DevOps (two storefront-server labs). One submission was graded twice with identical findings. 7 reports have Level 2 categories; 7 omit categories entirely.

## The final grade
- **Final = rubric subtotal − sloppiness penalty** (seen: 96.00 − 7.53 = 88.47; 84.20 − 3.76 = 80.44). The rubric is out of 100, with criteria taken from the brief's deliverables (diagnosis/analysis, structure/refactoring, design reasoning, behaviour preservation, tests, "one improvement beyond the brief"). So sloppiness costs real marks, typically 3–10.
- **The rubric grader marks only what it can read.** It said several times that a file "was not provided" or "appears truncated in the supplied artifact" (ANALYSIS.md, DESIGN_NOTES.md, the tail of a test class) and held marks back ("grade should be set after reading ANALYSIS.md"). Keep deliverable files short and focused, put the essential reasoning in the README as well (it is always read), and link every deliverable from the README.
- **It wants required items named explicitly.** "Does not explicitly designate and justify one of these as 'the one improvement'" cost 40% of that criterion. Give each required item its own heading using the brief's wording.
- **"Behaves exactly as before" is read literally.** Added validation that changes behaviour cost marks unless flagged as a deliberate deviation. List every deviation, and keep the original program in the repo (e.g. `docs/original/`, or a tag), so a reviewer can run old and new side by side. A `git worktree add <sha>` instruction was cited as not reproducible.

## Sloppiness report format
- Titled "Professional Hygiene Check" / "Sloppiness penalty", with a total (seen: −3.29, −3.76 three times, −5.18 three times, −5.64, −6.12, −6.59 twice, −7.53, −8.94, −9.41, −9.88).
- One entry per category *with findings*: a level, a points deduction, a one-line summary, then 2–4 specific findings with `file:line` or "Recent commits".
- **You get one pass.** The report ends with "this pass has now been used". Self-grade thoroughly before using it.

## Categories and weights

| Category | Level 1 deduction | Weight |
|---|---|---|
| Readability & naming | −0.47 | 1x |
| Structure & architecture | −0.94 | 2x |
| Correctness & robustness | −0.94 | 2x |
| Error handling & observability | −0.94 | 2x |
| Security & data protection | −1.41 | 3x |
| API & database hygiene | −0.94 | 2x |
| Test hygiene | −0.94 | 2x |
| Configuration & dependency hygiene | −0.47 | 1x |
| Build, delivery & version control | −0.47 | 1x |
| Documentation & completeness | −0.47 | 1x |

Weights are inferred (multiples of 0.4706) and fit all 15 reports; Level 2 costs exactly twice Level 1. Security appears when the code handles external input, personal or financial data, or deployment (seen at Level 1 for a server binding `0.0.0.0` with no auth and a plain-HTTP upstream URL); API & database hygiene appears when the project serves HTTP endpoints or uses a database (seen once, in the web/DevOps lab).

## Scoring model (use for predictions)

- **Unit ≈ 0.4706 pts.** Each category costs `level × weight` units; the total is units × 0.4706, rounded to two decimals. Checked against every report: 7 units = 3.29, 8 = 3.76, 11 = 5.18, 12 = 5.65, 13 = 6.12, 14 = 6.59, 16 = 7.53, 19 = 8.94, 20 = 9.41, 21 = 9.88.
- **Level 0 exists: a category with nothing worth citing is left out of the report.** Two well-built Java submissions listed only 5 categories:
  - −3.29: a modular, packaged cannery rebuild (packages per layer, `@TempDir` tests, one composition root, conventional commits). It had no Structure, Error handling or Documentation entry.
  - −3.76: a loyalty refactor (injected policies, single composition root, BigDecimal, parameterised tests). It had no Structure, Build or Documentation entry.
  - Later: an AI-code standards clean-up (−5.18) had no Build entry; an inherited-codebase rescue (−3.76) had no Structure or Error handling entry; a batch-job rescue (−6.12) had no Configuration entry; a well-packaged cannery rescue (−3.76) had no Structure, Test hygiene or Documentation entry, even with `@RepeatedTest(20)` over committed data and bare `assertThrows` in its tests.
  So **clean work does lower the number**, and Structure, Error handling, Configuration, Build and Documentation can all be cleared. Only Readability and Correctness were present in all 15 reports; treat them as the floor (2 categories, 3 units, −1.41).
- **Level 1** is the usual level for a category with ordinary lapses (style, a missing null message, a magic constant), however many there are.
- **Level 2 needs something provably wrong**, not just untidy. Triggers seen:
  - **A verifiable contradiction** between files: `pom.xml` `mutationThreshold` 80 vs README 90 vs a commit claiming it was set. That one put **Configuration, Build and Documentation all at Level 2**.
  - **A false technical claim** in an analysis doc ("BigDecimal NaN is silently accepted"), cited under Correctness and Documentation.
  - **An admitted but unguarded defect:** the README admitted `intValue()` overflows, and the code had no guard (Correctness).
  - **Error paths that report the wrong error:** runtime exceptions as control flow, parse before type check, timeout reported as a generic failure (Correctness).
  - **Broken builds in the history:** "fix: correct malformed pom.xml", "fix: remove extra braces" (a syntax error reached a commit), plus mislabelled prefixes (`refactor:` for README and .gitignore changes). This put **Build at Level 2**.
  - **Coarse error handling:** `except Exception` that swallows the error into a bare 500, a silenced logger, no distinction between failure kinds (Error handling, Python lab).
  - **Unguarded failure paths in scripts and handlers:** a `find -delete` with no directory guard, a log write after the response is sent, a dict key assumed present (Correctness, Python lab).
  - **Noisy, mislabelled commit runs:** three `chore:` commits that were WIP updates to DIAGNOSIS.md ("squash into one"), `chore:` where `docs:` belonged, and a claimed order violation put **Build at Level 2** with no broken build in the history. The order claim was a misreading (see "It skims").
  - **A god class:** one Java class holding CLI dispatch, parsing, the thread pool, merging, data generation and the stress harness put **Structure at Level 2**, with "split generation and stress into their own classes". The same single-file shape in an earlier cannery lab was "acceptable for this lab" at Level 1, so the trigger is how many unrelated jobs share the class, not the file count.
  - A truncated README table row sat alongside the contradictions in one Level 2 Documentation entry.
  - Not every contradiction is Level 2: a README release note that contradicted HANDOVER.md stayed at Level 1 in Build and Documentation. The Level 2 case set config, README and a commit message against each other.
- **Predicting:** use a skim like the grader's for the expected level (see SKILL.md `grade`); keep deep findings for the worst case. List the categories that apply. Put a category at **0** when you can't find anything specific to cite in it after a real look, at **1** for ordinary lapses, and at **2** when it has a trigger above. Sum `level × weight` units.
  - Reference points: an excellent Java lab is about 7–8 units (−3.3 to −3.8); a typical decent one is 11–12 (−5.2 to −5.7); add 3 for Security; each Level 2 adds that category's weight again.
- **It's consistent.** The same unchanged code graded twice gave identical findings, wording and penalty. So a mock grade can be compared with a real one meaningfully.
- **Fixes move the score** when they clear a Level 2 or empty a category entirely. One student's cannery lab went from −6.59 (Correctness Level 2) to about −5.6 after fixing the parse and timeout paths (user's recollection; −5.59 isn't a whole number of units, so probably −5.65). The modular rebuild of the same lab scored −3.29.
- **It samples.** It cites 2–4 findings per category; real issues it skipped once can be cited next time. It will also cite things it calls "acceptable for a lab" or "correct", so a category is only safe when nothing is left to say.

## How it behaves
- **It skims.** It reads each file once, the README and the commit subjects, and cites the 2–3 most visible problems per category. It does not run code. In one cannery rescue the skill predicted −6.59 from a deep review and the grader gave −3.76: it never cited a partial-read miscount or a swallowed crash that only showed when the program was run, nor UTF-16 evidence files or a README claim that only running could disprove. Instead it cited surface details a top-to-bottom read shows: a cryptic `(char) ('A' + i % n)` cast, a regex with no note on the input shape, a message built two different ways, an `Integer.MAX_VALUE` fallback that hides malformed ids.
- **It misreads, and the misreadings count.** It read a newest-first commit list as oldest-first and cited the diagnosis as committed after the fix. It also claimed `task.get()` after a try-with-resources pool could throw `CancellationException`, though `close()` waits for every task. When the brief requires an order of work, list the commit hashes oldest-first in the README, and write code whose correctness doesn't depend on a JDK guarantee the reader must know (join futures inside the `try`).
- **It checks consistency inside the code, not just against standards.** One `Path f` among full-word names, one sibling class not `final` while the other is, one format string duplicated in two classes, a mis-indented continuation line: each gets cited because it breaks the code's own pattern. Whitespace counts too: trailing spaces, doubled blank lines, blank lines at end of file.
- **It looks at testability.** Hard-wired `System.out`, static paths, static global counters, config loaded at import time, and entities generating `UUID.randomUUID()` get flagged because they make the code hard to test or non-deterministic.
- **It reads tests critically both ways.** It wants failure tests to check your own message or fields, but it calls asserting JDK-generated text (an `Objects.requireNonNull` message, `java.io.IOException: disk error`) over-specified. It flags tests that read the committed `data/` folder instead of a fixture, tests that swap global `System.out`, and tests asserting behaviour the interface never promises.
- **It cross-checks the README against evidence files and the code**: tables and numbers must appear in the files they cite, test counts must match, "see git log" must be verifiable offline, and documented setup must use the build tool (it flagged "download JUnit jars manually" and a personal clone URL).
- **It reads the README as evidence and cross-examines every claim.** If the README claims something (validation everywhere, behaves the same, rules are injected), the grader checks it, and deducts when it can't confirm it or the README contradicts itself.
- **It may see truncated source files.** When it can't see the code, it falls back on the README. So the README should explicitly state what it can't verify from code: where validation happens, where the logging boundary is, where each deliverable lives.
- **It deducts for admitted weaknesses.** Anything the README says was "acknowledged but left", "deferred", or "a known next step" becomes a finding, even when it calls it acceptable. Fix it, or guard it in code and give the risk.
- **It reads git history** (about the last 18 commits): message quality, accurate prefixes, atomicity (a "fix: address review findings on robustness, naming and documentation" commit was cited as bundling unrelated concerns), duplicates, merge commits without a rationale, and whether messages match the files.
- **It reads committed artefacts** (test output logs, expected-output files, evidence files, incident notes) for consistency with the README, machine-specific paths, missing command/date headers, and leftover template placeholders (`YYYY-MM-DD HH:MM`).
- **It respects the lab's starter scope.** It called a single-file, default-package design "acceptable for this lab" and still cited what was tangled inside it. Don't restructure a starter the brief didn't ask you to restructure.
- **It accepts either build path, as long as there is one.** For an unused `pom.xml` beside raw `javac` commands it said "either wire the build through Maven or remove the POM".
- **It checks portability of documented commands**, e.g. a Windows-only `;` classpath separator.
- **It checks privacy as well as secrets** when Security applies: `toString()` printing a customer's full name, getters handing out the whole transaction history, raw input echoed into messages, unescaped data rendered into HTML.
- **It may grade pasted documents instead of the repo.** One report cited "artifact 1, lines 59-81" instead of file paths. There it penalised rendering: a code snippet pasted double-spaced, a markdown table that lost its pipes, a sentence hard-wrapped mid-line, two tables cut off mid-row. It also flagged claims it couldn't check without the source ("21 tests", "the diff runs on every build") and asked for the `mvn test` summary or the test class to be pasted. Preview every deliverable rendered before submitting, and back every claim with pasted output.
- **It checks numbering and completeness of logs and tables**: an assumptions list numbered 11, 13, 12; a HANDOVER row with `–` in the "Guarded by" column while every other row cites a test.
- **It checks required deliverables** from the brief (e.g. DIAGNOSIS.md, design sketch, AI-usage doc) and wants each one explicitly linked, and a referenced image actually committed.

## Deliverables seen in labs so far
README with run/test steps and design rationale, DIAGNOSIS.md / ANALYSIS.md, DESIGN_NOTES.md, design sketch (image), AI-usage doc, before/after expected-output files, evidence files, incident note, HANDOVER.md, CONTRIBUTING.md and docs/ASSUMPTIONS.md (DevOps labs), unit tests, `pom.xml` (with PIT mutation testing and JaCoCo gates in two labs), shell test scripts.
