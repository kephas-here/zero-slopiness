# AI Usage Log (AI-USAGE.md)

AmaliTech labs require an AI usage statement, usually `AI-USAGE.md` at the repo root (check the brief for the exact name and case). The grader reads it with the other deliverables and checks it against the repo, so it follows the same rules: specific, true, and consistent with the README and git history.

## Honesty rules (non-negotiable)

- **Record, don't invent.** Only write what actually happened. The agent drafts from the session: commands it ran and their real results, changes it made, and corrections the student actually gave. It never makes up rejections, verifications or numbers to make the student look good.
- **The student owns it.** Anything only the student knows (what they did themselves before involving AI, what they learned, the ownership statement) is left as a clearly marked question for them, not guessed. Remove every marker before submitting.
- **Numbers must match artefacts.** Test counts, mutation scores and coverage figures must equal the committed output files and the README.
- **Don't overclaim.** Say exactly what was checked ("three purchases compared"), never more ("matches for every purchase").

## Keep notes while working

From the start of a lab, keep a running log in your working notes (not a repo file) of:
- each task the student gave the AI, and what the AI produced
- each verification run: command, result, date
- each time the student rejected, corrected, or narrowed an AI suggestion, and their reason
- each concept the student asked to have explained

The `ai-log` command turns these notes into the statement.

## How it's marked (official AmaliTech rubric)

Source: AI-Usage-Statement-template.docx. Aim for Level 4.

| Level | What it looks like |
|---|---|
| **4: Exemplary** | Specific about which parts were AI-assisted. Verification described with method and result. At least one thing rejected or corrected, with reasoning. |
| 3: Proficient (expected standard) | Clear and specific on tools and use. Verification described but thin on evidence. Something rejected, lightly reasoned. |
| 2: Developing | Generic about use. Verification asserted but not described. Nothing rejected. |
| 1: Insufficient | Missing, a single line, or claims no AI use in work that plainly shows it. Returned for resubmission. |

Points from the template:
- **Section 4 (rejected or corrected) is the one the lead reads first.** If nothing was rejected, say plainly whether that's because everything was verified and held (and how), never leave it ambiguous.
- Section 2 must name which parts were AI-assisted and which the student did, e.g. "Generated the initial schema and the test fixtures; wrote the transformation logic myself", not "used AI for assistance".
- Section 3 names the method for each check: ran it, checked official docs, redid the calculation, went to the primary source, and the result.
- "Half a page is plenty." Keep it tight; a longer statement is fine only if every line carries evidence.
- The template's italic guidance must be deleted from the final document.

## Structure (follows the official template)

```markdown
# AI Usage Statement

**Name:** <student name>
**Lab / deliverable:** <lab title, project name>
**Date:** <date>

## 1. Tools
<Tool and model, and how it was allowed to act: read the repo, run the build, edit only after approval.>

## 2. What I used it for
- **Analysis:** <what the student did vs. what the AI did>
- **Implementation / refactoring:** <specific changes, by class or concept>
- **Tests:** <what was written and which tools were run>
- **Documents and commits:** <what was drafted, and that the student reviewed it>
- **Learning:** <concepts explained, named specifically>

## 3. What I verified, and how
- **Behaviour:** <command, when it was run, final result with numbers, and the artefact file>
- **Behaviour unchanged:** <the exact inputs and outputs compared>
- **Tests catch bugs:** <mutation/coverage figures and what was excluded and why>
- **Docs match code:** <what was checked: run commands, layout tree, counts>

## 4. What I rejected or corrected
- **<Short label>.** <What the AI proposed, why the student rejected it (cite a standards § where relevant), and what was done instead.>
<If nothing was rejected: say so, and that it's because each output was verified and held, pointing to section 3.>

## 5. Ownership
<One line, in the student's words, confirming they can explain and defend every part of the submission.>
```

Before finishing, rate the draft against the rubric and tell the student its level and what would lift it to Level 4.

## What makes a strong one (from a real submission)

The example below scored well. Its strengths: each section is concrete; verification lists real commands, numbers and artefact files; rejections give reasons tied to standards sections; it admits and corrects AI overclaims; it separates what the student did from what the AI did.

> **2. What I used it for**
> - **Analysis:** I did the analysis of the code and tests and identified the smells, SOLID violations and hollow tests. The assistant cross-checked my findings against the AmaliTech standard's section numbers and helped me write them up as `ANALYSIS.md`.
> - **Refactoring:** it wrote the code for each step I decided on: constructor injection, the `Tier` enum and `Member` record, the exception hierarchy, the `TierRule` classes and registry, the `BigDecimal` change, input validation and logging.
>
> **3. What I verified, and how**
> - **Behaviour:** I ran `mvn test` after every change and before every commit. The final run is 73 tests, 0 failures (`after-refactor.txt`, against 3 tests in `before-refactor.txt`).
> - **The tests catch bugs:** PIT killed 30 of 30 mutants in the business code and covered all 77 lines, including `>` changed to `>=` on the bonus. `Demo` is excluded because it only logs.
>
> **4. What I rejected or corrected**
> - **Method name.** It named the tier rule method `applyTo`. I rejected that because it does not say what the method returns (§3.1), and renamed it `calculateTierPoints`.
> - **Leaving `double` for money.** It suggested the `double` amounts could stay and be listed as follow-up work. I made it fix them, because my analysis had flagged this as a problem.
> - **Overstated claims.** Its first drafts said the demo matched "for every valid purchase" (only three purchases were compared). Corrected to say exactly what was checked.

## Weak patterns to avoid
- "I used AI to help with the code." (Says nothing.)
- Verification without commands, numbers or files.
- A rejections section that's empty or generic ("I reviewed all suggestions").
- Figures that differ from the README or committed test output.
- AI-sounding prose (see `ai-tell-phrase` in the scanner).
