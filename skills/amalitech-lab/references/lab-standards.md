# AmaliTech Lab Standards

Conventions taken from AmaliTech documents (lab briefs, guidelines, rubrics).
This file is maintained by the training workflow (TRAINING.md in the source repo). Each item lists its source document.
Language-specific coding standards live in their own files; read the one for the lab's language.

<!-- STANDARDS START -->

## Coding standards by language
- **Java:** [coding-standards-java.md](coding-standards-java.md) (source: AmaliTech Coding Standards Java Edition.pdf)
- **Other languages:** no edition yet. Apply the language-agnostic sections of the Java file (§2–4, §6–10, §12) plus the language's dominant style guide (PEP 8, Airbnb/StandardJS, Effective Go, etc.).

## Non-negotiables across all labs
- KISS, DRY, YAGNI; readability over cleverness; one way of doing each thing per project. (source: Coding Standards §2.2)
- Tests: 100% statement and branch coverage, with assertions that would fail if the code were wrong; one concept per test. Mutation testing (PIT) is the suggested proof. (source: Coding Standards §9)
- Errors: never swallow exceptions, and never log-and-continue as if it worked. Rethrow with context and cause, or return an explicit result. (source: Coding Standards §6)
- Comments: why, not what. No journal comments, commented-out code, or banner markers. (source: Coding Standards §10)
- SOLID, especially dependency injection through constructors and extension by adding classes. (source: Coding Standards §12)
- Team-agreed conventions are documented in the project and applied consistently. (source: Coding Standards §1)

<!-- STANDARDS END -->
