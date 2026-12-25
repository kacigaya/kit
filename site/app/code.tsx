import { CopyButton } from "./copy";
import { highlight } from "./highlight";

export function Code({ code, label, lang = "kotlin" }: { code: string; label: string; lang?: "kotlin" | "shell" }) {
  return (
    <div className={code.includes("\n") ? "code" : "code line"}>
      <pre tabIndex={0} role="region" aria-label={`Code: ${label}`}>
        <code>
          {highlight(code, lang).map((t, i) =>
            t.kind ? (
              <span key={i} className={t.kind}>
                {t.text}
              </span>
            ) : (
              t.text
            ),
          )}
        </code>
      </pre>
      <CopyButton code={code} label={label} />
    </div>
  );
}
