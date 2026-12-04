// The skill's real output for one lab: the mock grade it gave a loyalty-points
// refactor, in the grader's own categories and points. Live HTML, not a picture.
const rows = [
  { category: "Readability & naming", level: 1, points: "−0.47" },
  { category: "Structure & architecture", level: 0, points: "0.00" },
  { category: "Correctness & robustness", level: 1, points: "−0.94" },
  { category: "Error handling & observability", level: 0, points: "0.00" },
  { category: "Configuration & dependency hygiene", level: 1, points: "−0.47" },
  { category: "Test hygiene", level: 1, points: "−0.94" },
  { category: "Build, delivery & version control", level: 1, points: "−0.47" },
  { category: "Documentation & completeness", level: 1, points: "−0.47" },
];

export function GradeFrame() {
  return (
    <figure className="overflow-hidden rounded-md border bg-background shadow-[0_24px_60px_-30px_rgba(17,17,17,0.35)]">
      <div className="flex items-center gap-2 border-b bg-muted px-4 py-2.5">
        <span className="size-2.5 rounded-full bg-[#e4e4e4]" />
        <span className="size-2.5 rounded-full bg-[#e4e4e4]" />
        <span className="size-2.5 rounded-full bg-[#e4e4e4]" />
        <span className="ml-2 font-mono text-xs text-muted-foreground">/amalitech-lab grade</span>
      </div>
      <div className="p-5 font-mono text-[13px] leading-relaxed">
        <p className="text-muted-foreground">Mock Professional Hygiene Check · brightline-loyalty</p>
        <p className="mt-3 text-base">
          Predicted penalty <span className="font-semibold text-primary">−3.76 pts</span>
          <span className="text-muted-foreground"> · 8 units</span>
        </p>
        <table className="mt-4 w-full border-collapse text-left">
          <thead className="sr-only">
            <tr>
              <th>Category</th>
              <th>Level</th>
              <th>Points</th>
            </tr>
          </thead>
          <tbody>
            {rows.map((row) => (
              <tr key={row.category} className="border-t border-dashed">
                <td className="py-1.5 pr-3">{row.category}</td>
                <td className={`py-1.5 pr-3 ${row.level === 0 ? "text-primary" : "text-muted-foreground"}`}>
                  L{row.level}
                </td>
                <td className="py-1.5 text-right tabular-nums">{row.points}</td>
              </tr>
            ))}
          </tbody>
        </table>
        <p className="mt-4 border-t pt-3 text-muted-foreground">
          Fix first: ANALYSIS.md:63 promises a NaN test that BigDecimal cannot have (R22)
        </p>
      </div>
    </figure>
  );
}
