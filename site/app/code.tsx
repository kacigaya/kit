"use client";

import { useState } from "react";

export function Code({ code, label }: { code: string; label: string }) {
  const [state, setState] = useState("Copy");

  async function copy() {
    try {
      await navigator.clipboard.writeText(code);
      setState("Copied");
    } catch {
      setState("Copy failed");
    }
    setTimeout(() => setState("Copy"), 2000);
  }

  return (
    <div className={code.includes("\n") ? "code" : "code line"}>
      <pre tabIndex={0} role="region" aria-label={`Code: ${label}`}>
        <code>{code}</code>
      </pre>
      <button type="button" className="copy" onClick={copy} aria-label={`${state}: ${label}`}>
        <span aria-live="polite">{state}</span>
      </button>
    </div>
  );
}
