import { cn } from "@/lib/utils";

// A slashed zero, the way code fonts tell 0 from O, on the brand-blue tile.
// src/app/icon.svg draws the same mark for the browser tab.
export function LogoMark({ className }: { className?: string }) {
  return (
    <svg viewBox="0 0 32 32" aria-hidden className={cn("size-7 shrink-0", className)}>
      <rect width="32" height="32" rx="8" fill="var(--primary)" />
      <ellipse cx="16" cy="16" rx="6.25" ry="9" fill="none" stroke="#fff" strokeWidth="3" />
      <path d="M11.75 21.5 20.25 10.5" stroke="#fff" strokeWidth="3" strokeLinecap="round" />
    </svg>
  );
}

export function Logo({ className, markClassName }: { className?: string; markClassName?: string }) {
  return (
    <span className={cn("inline-flex items-center gap-2.5 text-[15px] leading-none tracking-[-0.02em]", className)}>
      <LogoMark className={markClassName} />
      <span>
        <span className="font-semibold">zero</span>
        <span className="font-semibold text-primary">-</span>
        <span className="text-muted-foreground">slopiness</span>
      </span>
    </span>
  );
}
