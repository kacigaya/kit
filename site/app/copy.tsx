"use client";

import { useState } from "react";

export function CopyButton({ code, label }: { code: string; label: string }) {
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
    <button type="button" className="copy" onClick={copy} aria-label={`${state}: ${label}`}>
      <span aria-live="polite">{state}</span>
    </button>
  );
}
