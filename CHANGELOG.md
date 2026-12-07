# Changelog

## 2026-12-07 (round 5: skim pass)
- Processed 1 report: a well-packaged cannery rescue, actual −3.76 (8 units), which the skill had predicted at −6.59 (14 units).
- `grade` now runs two passes and reports two numbers: a **skim pass** that reads like the grader (each file once, README, commit subjects; 2–3 most visible findings per category) sets **Expected**, and the existing deep pass (scan, standards, running the code) sets **Worst case**. Ready when neither pass has a Level 2 left.
- `grader-profile.md`: 15 reports. Test hygiene can be Level 0, so only Readability and Correctness are always present. New behaviours: it skims and doesn't run code; it misreads (newest-first commit list read as oldest-first, a wrong JDK claim) and the misreadings count. New Build Level 2 trigger: a run of `chore:` WIP commits on docs with wrong prefixes.
- Rules updated: R7, R13, R16, R17, R18, R19, R23, R29. Checklist: commit order listed oldest first; no vague `chore:` runs.

## 2026-12-06 (round 4: four new labs)
- Processed 4 reports from one file: a Java batch-job rescue (−6.12), a Python storefront "read it before you touch it" lab (−8.94), an AI-code standards clean-up (−5.18) and an inherited-codebase rescue graded from pasted documents (−3.76). All four fit the 0.4706-pt unit (13, 19, 11 and 8 units).
- `grader-profile.md`: 14 reports across 8 labs. Configuration can now be Level 0 too, so the floor is Readability, Correctness and Test hygiene. New Level 2 trigger: a god class (CLI, parsing, pool, generation and stress in one class) put Structure at Level 2. A doc-vs-doc contradiction alone stayed at Level 1. New behaviours: grading pasted documents (rendering counts, claims need pasted evidence) and checking numbering and blank cells in logs and tables.
- New rules R32 (state what a service exposes; config out of the repo path), R33 (deliverables must render), R34 (complete `.gitignore`, consistent version pinning). R25 is now Level 2 and high. Updated R1, R2, R3, R4, R5, R7, R9, R11, R12, R13, R15, R16, R17, R18, R19, R20, R21, R23, R24, R26, R27, R29, R30, R31. The rules file is now 250 lines; nothing qualified for cutting (all rules seen within 3 months).
- Scanner: `system-exit`, `cli-arg-parse`, `noop-rethrow`, `python-silenced-log`, `python-open-no-encoding`.
- Checklist: god class, Python error handling, CLI validation, test fixtures and timing, consistent sibling shapes, `.gitignore`, service exposure, rendered deliverables, evidence-backed claims, guarded handover rows.
- Site: report and rule counts updated (14 reports, 8 labs, 34 rules).

## 2026-12-04 (round 3: Level 0 and Level 2)
- Processed 6 more reports: two from a second student (cannery first pass −6.59, loyalty −9.41), a modular cannery rebuild (−3.29), and a collected file with the realty DevOps lab (−9.88), pharmacy (88.47 final, −7.53) and Brightline loyalty (80.44 final, −3.76).
- `grader-profile.md` rewritten: 10 reports, all fit the 0.4706-pt unit. Level 0 exists (clean categories are left out; two reports had only 5 categories), Level 2 triggers recorded (contradictions between docs/config/commits, false technical claims, admitted unguarded defects, wrong-error paths, broken builds in history, coarse error handling). New category API & database hygiene (2x). Final grade = rubric − sloppiness; the rubric grader holds marks back for files it can't read.
- `grade`: levels 0/1/2 per category; fixes ranked Level 2 triggers first, then categories close to Level 0; rubric-side checks.
- New rules R21–R31 (doc/config agreement, correct analysis claims, validate before use, narrow catches, one job per method, precise failure tests, deterministic entities, personal data, rubric deliverables, formatting, scripts and handlers). Updated R1, R2, R3, R5, R7, R11, R12, R13, R16, R17, R18, R19, R20.
- Scanner: pom-vs-docs contradiction (high), two build paths, broken-build / mislabelled-prefix / merge commits, doubled and trailing blank lines, plus patterns for exceptions as control flow, broad catches (Java and Python), narrowing conversions, Windows classpath, truncated table rows, bare assertThrows, trailing whitespace, random ids, System.setOut, Python multi-imports, template dates. `no-build-file` lowered to medium.
- Checklist: Level 2 traps, emptying categories, rubric sections.

## 2026-12-04 (calibration)
- `grade` now predicts the penalty calibrated to real reports (Level 1 by default, level above 1 only for severe failures and marked as an estimate) and keeps a strict findings list: likely citations first, then other risks.
- `grader-profile.md`: scoring model (unit 0.4706 pts; -5.18 / -5.65 / -6.59 by category mix), the grader is consistent on unchanged code, and it samples findings.

## 2026-12-04 (zero attribution)
- Zero AI attribution rule in SKILL.md: no AI trailers, "Generated with" lines or AI mentions in commits, PRs, code or docs; AI use is disclosed only in AI-USAGE.md.
- Scanner: `ai-attribution` file pattern (AI-USAGE.md exempt) and a full commit-message check for attribution trailers.
- Checklist: zero-attribution check.

## 2026-12-04 (round 2)
- Processed grader log: `2026-12-04-cannery-tally-lab.md`.
- `grader-profile.md`: third report fits the inferred weights; the grader checks internal consistency, testability, and README vs. evidence files.
- New rules R16 (full-word names), R17 (one source for shared formats), R18 (failure paths), R19 (null-safe errors, no silent catch), R20 (independent, location-proof, fast tests).
- Updated R1, R4, R5, R7, R11, R13 with new evidence; R7, R11, R13 raised to high.
- Scanner: 4 new patterns (single-letter names, null-unsafe cause message, relative file paths, large repeat counts) and 2 git checks (subject length, conventional prefixes).
- Checklist: 10 new checks.

## 2026-12-04 (sharing)
- Moved the skill to `skills/amalitech-lab/` so `npx skills add <owner>/<repo>` finds it.
- Trainer moved from `.claude/skills/` to `TRAINING.md` (+ `CLAUDE.md` pointer) so it is not installed for other people.
- `inbox/` is git-ignored.

## 2026-12-04 (round 1)
- Processed grader logs: `2026-12-04-loyalty-points-lab.md`, `2026-12-04-pharmacy-lab.md`.
- Processed docs: `AmaliTech Coding Standards Java Edition.pdf`, `AI-Usage-Statement-template.docx`, plus a sample AI-USAGE.md (anonymised excerpt).
- Added `grader-profile.md`: report format, 9 categories, Level-1 point values, how the grader reads the README and git history.
- Added rules R1–R15 to `grader-rules.md`.
- Added `coding-standards-java.md` (condensed, § numbers kept) and `ai-usage-log.md` (template, official rubric, example).
- Replaced the Python scanner with `scripts/Scan.java` (JDK 21, no dependencies); 24 patterns plus git-history, build-file and README checks.
- Added commands: plan, scan, fix, trace, standards, grade, readme, ai-log, help. `grade` uses the grader's own format.
- Added `install.sh` for macOS/Linux; `install.ps1` gained `-Dir` and `-Uninstall`.

## 2026-12-04
- Initial skill scaffold.
