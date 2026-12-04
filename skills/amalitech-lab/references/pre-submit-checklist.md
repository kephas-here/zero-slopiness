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
