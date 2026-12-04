import { ArrowRight, ArrowUpRight } from "lucide-react";

import { CopyCommand } from "@/components/copy-command";
import { GradeFrame } from "@/components/grade-frame";
import { Logo, LogoMark } from "@/components/logo";
import { Badge } from "@/components/ui/badge";
import { buttonVariants } from "@/components/ui/button";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { cn } from "@/lib/utils";

const REPO = "https://github.com/kephas-here/zero-slopiness";
const INSTALL = "npx skills add kephas-here/zero-slopiness -g";

const primaryButton = cn(buttonVariants({ size: "lg" }), "press h-11 px-5 text-sm");
const secondaryButton = cn(buttonVariants({ variant: "outline", size: "lg" }), "press h-11 px-5 text-sm");

const installMethods = [
  {
    id: "npx",
    tab: "npx",
    command: INSTALL,
    note: "Asks which agents you use and installs for each. Leave out -g to install into one project.",
  },
  {
    id: "gh",
    tab: "GitHub CLI",
    command: "gh skill install kephas-here/zero-slopiness",
    note: "Uses your GitHub CLI login, so it also works for a private fork.",
  },
  {
    id: "powershell",
    tab: "PowerShell",
    command: ".\\install.ps1",
    note: "No Node needed. Run it from a clone of the repo to install for Claude Code, Codex and other agents.",
  },
  {
    id: "bash",
    tab: "Bash",
    command: "./install.sh",
    note: "No Node needed. Run it from a clone on macOS or Linux.",
  },
];

const commands = [
  { name: "plan", title: "Lists every requirement in the brief" },
  { name: "scan", title: "Flags what the grader deducts for" },
  { name: "fix", title: "Fixes what the scan finds" },
  { name: "trace", title: "Maps each requirement to a file and line" },
  { name: "standards", title: "Checks code against the coding standards" },
  { name: "grade", title: "Predicts your hygiene-check penalty" },
  { name: "readme", title: "Writes the README from the real project" },
  { name: "ai-log", title: "Drafts AI-USAGE.md from what happened" },
  { name: "help", title: "Lists the commands" },
];

const learningSteps = [
  { step: "01", title: "A trainee shares a grader report", detail: "Pasted into Claude Code in the repo folder." },
  { step: "02", title: "The report becomes rules", detail: "Rules, scanner checks and the scoring model are updated." },
  { step: "03", title: "Everyone runs one update", detail: "npx skills update pulls the new rules." },
];

const contributeSteps = [
  "Fork the repo and clone it.",
  "Paste your hygiene-check report into Claude Code in that folder.",
  "Say “process the new logs” and review the changed rules.",
  "Open a pull request with the rule changes.",
];

export default function Home() {
  return (
    <>
      <a
        href="#main"
        className="sr-only focus:not-sr-only focus:fixed focus:left-4 focus:top-4 focus:z-50 focus:rounded-sm focus:bg-primary focus:px-4 focus:py-2 focus:text-primary-foreground"
      >
        Skip to content
      </a>

      <header className="sticky top-0 z-40 border-b bg-background/90 backdrop-blur">
        <nav aria-label="Main" className="mx-auto flex h-16 max-w-6xl items-center justify-between gap-6 px-6">
          <a href="#top" aria-label="zero-slopiness, back to top" className="press">
            <Logo />
          </a>
          <div className="hidden items-center gap-7 text-sm text-muted-foreground md:flex">
            <a href="#install" className="draw hover:text-foreground">Install</a>
            <a href="#commands" className="draw hover:text-foreground">Commands</a>
            <a href="#learning" className="draw hover:text-foreground">How it learns</a>
            <a href="#contribute" className="draw hover:text-foreground">Contribute</a>
          </div>
          <a href="#install" className={cn(buttonVariants(), "press h-11 px-4")}>
            Install the skill
          </a>
        </nav>
      </header>

      <main id="main">
        <section id="top" className="flex min-h-[calc(100svh-4rem)] items-center py-16">
          <div className="mx-auto grid max-w-6xl items-center gap-12 px-6 lg:grid-cols-[1.05fr_1fr]">
            <div className="enter">
              <Badge variant="outline" className="rounded-sm font-mono">
                Agent skill for Claude Code, Codex and Cursor
              </Badge>
              <h1 className="mt-6 text-4xl leading-[1.05] sm:text-5xl lg:text-6xl">
                Coding-agent skill for AmaliTech lab submissions
              </h1>
              <p className="mt-6 max-w-xl text-lg text-muted-foreground">
                It scans your lab repo, mock-grades it in the Professional Hygiene Check&apos;s own
                categories, and fixes what the grader would cite before you spend your one pass.
              </p>
              <p className="mt-4 text-sm font-medium">
                Calibrated on 10 real hygiene-check reports from 4 labs.
              </p>
              <div className="mt-8 flex flex-col gap-3 sm:flex-row">
                <a href="#install" className={primaryButton}>
                  Install the skill <ArrowRight className="size-4" />
                </a>
                <a href={REPO} className={secondaryButton}>
                  See the repo on GitHub <ArrowUpRight className="size-4" />
                </a>
              </div>
            </div>
            <div className="enter enter-late min-w-0">
              <GradeFrame />
            </div>
          </div>
        </section>

        <section id="install" className="flex min-h-svh items-center border-t bg-muted/60 py-24">
          <div className="mx-auto grid w-full max-w-6xl gap-12 px-6 lg:grid-cols-[0.9fr_1.1fr]">
            <div>
              <h2 className="text-3xl leading-tight sm:text-4xl">
                Install in one command. <span className="text-muted-foreground">Any OS, Node 18 or newer.</span>
              </h2>
              <p className="mt-5 max-w-md text-muted-foreground">
                The skill lands in every agent you pick. The scanner runs on JDK 21, which Java labs
                already need.
              </p>
            </div>
            <div className="min-w-0 space-y-8">
              <Tabs defaultValue="npx">
                <TabsList className="h-auto flex-wrap">
                  {installMethods.map((method) => (
                    <TabsTrigger key={method.id} value={method.id}>
                      {method.tab}
                    </TabsTrigger>
                  ))}
                </TabsList>
                {installMethods.map((method) => (
                  <TabsContent key={method.id} value={method.id} className="mt-4 space-y-3">
                    <CopyCommand command={method.command} label={`the ${method.tab} install command`} />
                    <p className="text-sm text-muted-foreground">{method.note}</p>
                  </TabsContent>
                ))}
              </Tabs>
              <div className="space-y-3">
                <h3 className="text-lg">Update when new rules land</h3>
                <CopyCommand command="npx skills update" label="the update command" />
              </div>
            </div>
          </div>
        </section>

        <section id="commands" className="flex min-h-svh items-center border-t py-24">
          <div className="mx-auto w-full max-w-6xl px-6">
            <h2 className="max-w-2xl text-3xl leading-tight sm:text-4xl">Nine commands for every stage of a lab</h2>
            <p className="mt-5 max-w-xl text-muted-foreground">
              Type <code className="font-mono text-foreground">/amalitech-lab scan</code> in Claude Code,
              or ask any agent to use amalitech-lab. With no command it runs the whole workflow.
            </p>
            <ul className="mt-12 grid gap-px overflow-hidden rounded-md border bg-border sm:grid-cols-2 lg:grid-cols-3">
              {commands.map((command) => (
                <li key={command.name} className="bg-background p-6">
                  <p className="font-mono text-sm text-primary">{command.name}</p>
                  <p className="mt-2 font-medium">{command.title}</p>
                </li>
              ))}
            </ul>
          </div>
        </section>

        <section id="learning" className="flex min-h-svh items-center border-t bg-[#111111] py-24 text-white">
          <div className="mx-auto w-full max-w-6xl px-6">
            <h2 className="max-w-2xl text-3xl leading-tight sm:text-4xl">Rules learned from real grader reports</h2>
            <p className="mt-5 max-w-xl text-[#b5b5b5]">
              31 rules so far, each tied to the reports that cited it. All 10 reports fit one scoring
              model, so the grade command predicts the penalty as well as the findings.
            </p>
            <ol className="mt-12 grid gap-6 md:grid-cols-3">
              {learningSteps.map((item) => (
                <li key={item.step} className="rounded-md border border-white/15 p-6">
                  <p className="font-mono text-sm text-[#7d9cff]">{item.step}</p>
                  <p className="mt-6 text-lg font-medium">{item.title}</p>
                  <p className="mt-2 text-sm text-[#b5b5b5]">{item.detail}</p>
                </li>
              ))}
            </ol>
          </div>
        </section>

        <section id="contribute" className="flex min-h-svh items-center border-t py-24">
          <div className="mx-auto grid w-full max-w-6xl gap-12 px-6 lg:grid-cols-2">
            <div>
              <h2 className="text-3xl leading-tight sm:text-4xl">Contribute your grader reports</h2>
              <p className="mt-5 max-w-md text-muted-foreground">
                Every report makes the next prediction closer. Raw reports stay in a git-ignored inbox
                on your machine; only the rules they produce are shared.
              </p>
              <div className="mt-8 flex flex-col gap-3 sm:flex-row sm:flex-wrap">
                <a href={`${REPO}/fork`} className={primaryButton}>
                  Fork the repo <ArrowUpRight className="size-4" />
                </a>
                <a href={REPO} className={secondaryButton}>
                  Star it on GitHub <ArrowUpRight className="size-4" />
                </a>
                <a href={`${REPO}/blob/main/TRAINING.md`} className={secondaryButton}>
                  Read the training guide <ArrowUpRight className="size-4" />
                </a>
              </div>
            </div>
            <ol className="space-y-3">
              {contributeSteps.map((step, index) => (
                <li key={step} className="flex gap-4 rounded-md border p-5">
                  <span className="font-mono text-sm text-primary">{String(index + 1).padStart(2, "0")}</span>
                  <span>{step}</span>
                </li>
              ))}
            </ol>
          </div>
        </section>

        <section id="close" className="flex min-h-[70svh] items-center border-t bg-muted/60 py-24">
          <div className="mx-auto w-full max-w-3xl px-6 text-center">
            <LogoMark className="mx-auto mb-8 size-14" />
            <h2 className="text-4xl leading-tight sm:text-5xl">Check your lab before the grader does</h2>
            <div className="mx-auto mt-10 max-w-xl text-left">
              <CopyCommand command={INSTALL} label="the install command" />
            </div>
            <a href={REPO} className={cn(secondaryButton, "mt-8")}>
              See the repo on GitHub <ArrowUpRight className="size-4" />
            </a>
          </div>
        </section>
      </main>

      <footer className="border-t">
        <div className="mx-auto flex max-w-6xl flex-col gap-4 px-6 py-10 text-sm text-muted-foreground md:flex-row md:items-center md:justify-between">
          <Logo className="text-foreground" />
          <div className="flex gap-6">
            <a href={REPO} className="draw inline-flex min-h-11 items-center hover:text-foreground">GitHub</a>
            <a href={`${REPO}/blob/main/CHANGELOG.md`} className="draw inline-flex min-h-11 items-center hover:text-foreground">
              Changelog
            </a>
          </div>
          <p>Built by a trainee. Independent of AmaliTech.</p>
        </div>
      </footer>
    </>
  );
}
