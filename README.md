# AmaliTech Lab Skill

A skill for coding agents (Claude Code, Codex, Cursor, and others that read Agent Skills) that helps you do AmaliTech labs that pass the Professional Hygiene Check (sloppiness checker). It gets better as it's fed grader logs and AmaliTech documents.

## Install

One command, any OS (needs Node.js 18+). From any terminal:

```bash
npx skills add kephas-here/zero-slopiness -g
```

It finds the skill in `skills/amalitech-lab/`, asks which agents you use, and installs it for them. `-g` installs it for your user so it works in every lab; leave it out to install into the current project only. Add `-a claude-code -y` to skip the questions.

**Update** when new rules land:

```bash
npx skills update
```

**Private repo?** Same command, as long as you can clone it: it uses your existing git or GitHub CLI login. The repo owner adds you under Settings → Collaborators.

**Alternatives**

- GitHub CLI: `gh skill install kephas-here/zero-slopiness`
- No Node: clone the repo and run `.\install.ps1` (Windows) or `./install.sh` (macOS/Linux).

| What | Bash | PowerShell |
|---|---|---|
| All agents (default) | `./install.sh` | `.\install.ps1` |
| Only some agents | `./install.sh claude codex` | `.\install.ps1 -Agents claude,codex` |
| Into one lab repo | `./install.sh --project <repo>` | `.\install.ps1 -Project <repo>` |
| Any other agent's skills folder | `./install.sh --dir <folder>` | `.\install.ps1 -Dir <folder>` |
| Uninstall | `./install.sh --uninstall` | `.\install.ps1 -Uninstall` |

If scripts are blocked on Windows: `powershell -ExecutionPolicy Bypass -File .\install.ps1`. The scripts install to `~/.claude/skills`, `~/.codex/skills` and `~/.agents/skills`.

**Scanner requirement:** JDK 21 or newer (`java -version`), which Java labs already need.

## Commands

Call the skill with a command: `/amalitech-lab scan` in Claude Code, or ask your agent "use amalitech-lab to scan this repo".

| Command | What it does |
|---|---|
| *(none)* | Full workflow: plan, build, fix, README, AI log, checklist, mock grade |
| `plan` | Read the brief, list every requirement and deliverable |
| `scan` | Automated sloppiness scan plus review against grader rules (no changes) |
| `fix` | Scan, then fix what it finds |
| `trace` | Map each requirement to the file/line that meets it |
| `standards` | Review against AmaliTech coding standards, citing § numbers |
| `grade` | Mock hygiene check in the grader's own format and categories |
| `readme` | Write the README from the actual project |
| `ai-log` | Draft AI-USAGE.md from what really happened, rated against the official rubric |
| `help` | List commands |

Run the scanner on its own:

```bash
java ~/.claude/skills/amalitech-lab/scripts/Scan.java path/to/lab-repo
```

## Training (maintainer)

1. Drop new files into `inbox/grader-logs/` or `inbox/docs/`, or paste a grader report into Claude Code in this folder. `inbox/` is git-ignored, so raw logs and AmaliTech documents never leave your machine.
2. Say **"process the new logs"**. Claude Code follows [TRAINING.md](TRAINING.md) (pointed to from `CLAUDE.md`).
3. Review the changes to `skills/amalitech-lab/references/`.
4. Commit and push. Everyone else runs `npx skills update`.

## Layout

```
skills/amalitech-lab/             the shared skill
  SKILL.md                        commands and workflow
  scripts/Scan.java               sloppiness scanner (JDK 21+, any OS)
  references/
    grader-profile.md             how the hygiene check scores, its categories
    grader-rules.md               rules learned from real deductions
    scan-patterns.json            scanner patterns (grows with training)
    coding-standards-java.md      AmaliTech Coding Standards, Java edition (condensed)
    lab-standards.md              cross-lab conventions
    ai-usage-log.md               AI usage statement template, rubric, example
    pre-submit-checklist.md       final self-review
TRAINING.md                       how the skill is updated from logs and docs
CLAUDE.md                         points Claude Code at TRAINING.md in this repo
inbox/                            local only: new grader logs and docs
install.ps1, install.sh           installers for people without Node
CHANGELOG.md                      what each training round changed
site/                             the landing page (Next.js); see site/README.md
```
