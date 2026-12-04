# Changelog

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
