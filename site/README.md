# zero-slopiness site

The landing page for the `amalitech-lab` skill: install commands, the command list, how the skill learns, and how to contribute. Next.js (App Router), Tailwind CSS v4 and shadcn/ui.

## Run it

```bash
cd site
npm ci
npm run dev
```

Open http://localhost:3000. `npm run build` makes the production build; `npm run lint` checks the code.

## Layout

- `src/app/page.tsx`: every section of the page.
- `src/components/logo.tsx`: the slashed-zero mark and the wordmark. `src/app/icon.svg` is the same mark for the browser tab.
- `src/components/grade-frame.tsx`: the mock grade shown on the first screen, the skill's real output for one lab.
- `src/components/copy-command.tsx`: a shell command with a copy button.
- `src/app/globals.css`: colour tokens and the small motion classes (`enter`, `lift`, `press`, `draw`).

## Design skill

The page follows [taste-skill](https://github.com/Leonxlnx/taste-skill). It is installed locally and git-ignored, so `npx skills add kephas-here/zero-slopiness` offers only `amalitech-lab`. To use it while editing the page:

```bash
cd site
npx skills add Leonxlnx/taste-skill
```

Check the copy after a build with `node .agents/skills/design-taste-frontend/scripts/copy-lint.mjs .next/server/app/index.html --kind software`.
