# How the Sloppiness Checker Grades

What we know about the AmaliTech "Professional Hygiene Check" from real reports. Maintained by the trainer; update it when a new log shows something different.
Evidence so far: 3 reports (Java labs, 2026-12-04).

## Report format
- Titled "Professional Hygiene Check", with a total **sloppiness penalty** (seen: −5.64, −6.59, −5.17).
- One entry per category: a sloppiness level, a points deduction, a one-line summary, then 2–3 specific findings with `file:line`.
- **You get one pass.** The report ends with "this pass has now been used". Self-grade thoroughly before using it.

## Categories and Level-1 deductions seen

| Category | Level 1 deduction | Inferred weight |
|---|---|---|
| Readability & naming | −0.47 | 1x |
| Structure & architecture | −0.94 | 2x |
| Correctness & robustness | −0.94 | 2x |
| Error handling & observability | −0.94 | 2x |
| Security & data protection | −1.41 | 3x |
| Test hygiene | −0.94 | 2x |
| Configuration & dependency hygiene | −0.47 | 1x |
| Build, delivery & version control | −0.47 | 1x |
| Documentation & completeness | −0.47 | 1x |

Weights are inferred (multiples of 0.47), not confirmed; all three reports fit them. The categories present vary per lab: the seven non-optional ones appeared every time, Security in one report, Configuration in another.

## How it behaves
- **It always finds something in each category**, even on strong work (every report praises the work and still deducts in every category). It will even list something it calls "acceptable" or "fine". The goal is to get each category to the lowest level and leave it nothing real to cite.
- **It checks consistency inside the code, not just against standards.** One `Path f` among full-word names, or one format string duplicated in two classes, gets cited because it breaks the code's own pattern.
- **It looks at testability.** Hard-wired `System.out`, static paths, and static global counters get flagged because they make the code hard to test.
- **It cross-checks the README against evidence files** (e.g. `evidence/*.txt`): tables and numbers must appear in the files they cite, and claims like "see git log" must be verifiable offline.
- **It reads the README as evidence and cross-examines every claim.** Most findings cite `README.md:<line>`. If the README claims something (validation everywhere, behaves the same, no class changes), the grader checks it, and deducts when it can't confirm it or the README contradicts itself.
- **It may see truncated source files** ("cannot verify subclass bodies"). When it can't see the code, it falls back on the README. So the README should explicitly state the things it can't verify from code: where validation happens, where the logging boundary is, where each deliverable file lives.
- **It deducts for admitted weaknesses.** Anything the README says was "acknowledged but left" or "still does X" becomes a finding. Fix it, or give the risk and why it's acceptable for this lab.
- **It reads git history** (about the last 18 commits) and judges message quality, atomicity, and noise.
- **It reads committed artefacts** (test output logs, expected-output files) and checks them for consistency with the README and for machine-specific paths.
- **It checks required deliverables** from the brief (e.g. DIAGNOSIS.md, design sketch, AI-usage doc) and wants each one explicitly linked.

## Deliverables seen in labs so far
README with run/test steps and design rationale, DIAGNOSIS.md / analysis doc, design sketch, AI-usage doc, before/after expected-output files, unit tests, `pom.xml` (with PIT mutation testing in one lab).
