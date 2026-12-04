"use client";

import { useState } from "react";
import { Check, Copy } from "lucide-react";

type CopyCommandProps = {
  command: string;
  label: string;
};

// A shell command in a mono box with a copy button. The button says "Copied" for two
// seconds after a successful copy.
export function CopyCommand({ command, label }: CopyCommandProps) {
  const [copied, setCopied] = useState(false);

  async function copy() {
    await navigator.clipboard.writeText(command);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  }

  return (
    <div className="flex items-center gap-2 rounded-md border bg-muted py-1.5 pl-4 pr-1.5 font-mono text-sm">
      <span aria-hidden className="select-none text-muted-foreground">
        $
      </span>
      <code className="min-w-0 flex-1 overflow-x-auto whitespace-nowrap">{command}</code>
      <button
        type="button"
        onClick={copy}
        aria-label={copied ? `Copied: ${label}` : `Copy ${label}`}
        className="press inline-flex min-h-11 min-w-11 items-center justify-center gap-1.5 rounded-sm px-3 text-xs font-medium text-foreground hover:bg-background"
      >
        {copied ? <Check className="size-4 text-primary" /> : <Copy className="size-4" />}
        <span className="hidden sm:inline">{copied ? "Copied" : "Copy"}</span>
      </button>
    </div>
  );
}
