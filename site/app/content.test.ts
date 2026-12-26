import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { test } from "node:test";
import * as c from "./content.ts";
import { highlight } from "./highlight.ts";

const read = (path: string) => readFileSync(new URL(path, import.meta.url), "utf8");
const api = ["theme", "ui", "update"].map((m) => read(`../../${m}/api.txt`)).join("\n");
const css = read("./tokens.css");
const inApi = (name: string) => new RegExp(`\\b${name}\\b`).test(api);

test("every component on the page is in kit's public API", () => {
  for (const e of c.entries) for (const n of e.names) assert.ok(inApi(n), `${e.title}: ${n}`);
  for (const [n] of [...c.tokens, ...c.helpers]) {
    const name = n.match(/^(?:Space\.)?(\w+)/)![1];
    assert.ok(inApi(name), n);
  }
});

test("the code samples use only parameters that kit has", () => {
  const calls = [...c.entries.map((e) => e.code), c.theme, c.updateCode].join("\n");
  for (const fn of ["SettingsRow", "ThemePicker", "DynamicColorRow", "ChoiceButtons", "AdaptiveNavigation", "SelectionToolbar", "SplitButton", "DateDialog", "AboutScreen", "AboutLinkRow", "LicensesScreen", "StatusMessage", "SliderRow", "NumberField", "ChoiceMenu", "ActionSheet", "NameDialog", "Skeleton", "KitTheme", "UpdateController", "UpdateSheet"]) {
    const signature = api.match(new RegExp(`\\b${fn}\\((.*)\\);`))?.[1];
    assert.ok(signature, `${fn} is not in the API`);
    const blocks = [...calls.matchAll(new RegExp(`^( *)(?:val \\w+ = )?${fn}\\(\\n((?:\\1    .*\\n)+)`, "gm"))];
    for (const [, indent, body] of blocks) {
      for (const [, name] of body.matchAll(new RegExp(`^${indent}    (\\w+) = `, "gm"))) {
        assert.match(signature, new RegExp(`\\b${name}\\b`), `${fn}(${name} = ...)`);
      }
    }
  }
});

test("highlighting keeps the code unchanged and finds each kind", () => {
  const samples = [...c.entries.map((e) => e.code), c.theme, c.nightMode, c.updateCode, c.dependency("1.0.0")];
  for (const code of samples) assert.equal(highlight(code, "kotlin").map((t) => t.text).join(""), code);
  for (const code of [c.brand, c.skill]) assert.equal(highlight(code, "shell").map((t) => t.text).join(""), code);
  const kinds = (code: string) => highlight(code, "kotlin").filter((t) => t.kind).map((t) => `${t.kind}:${t.text}`);
  assert.deepEqual(kinds('val a = Row(title = "x = (1)", index = 0, on = true) { Icon(b) }'), [
    "keyword:val", "call:Row", "name:title", 'literal:"x = (1)"', "name:index", "literal:0", "name:on", "literal:true", "call:Icon",
  ]);
});

test("every component has a demo, and every demo has colors", () => {
  const demos = read("./demos.tsx").match(/const DEMOS.* = {([^}]*)}/)![1];
  assert.deepEqual([...demos.matchAll(/(\w+):/g)].map((m) => m[1]).sort(), [...c.entries.map((e) => e.id), "update"].sort());
  const styles = read("./demos.css");
  const themes = read("./demo-themes.css");
  const used = new Set([...styles.matchAll(/--(?:md-sys-color|shape)-[a-z-]+/g)].map((m) => m[0]));
  for (const name of used) assert.ok(themes.includes(`${name}:`), name);
  for (const { repo } of c.apps) assert.ok(themes.includes(`.t-${repo} {`), repo);
});

const PAIRS = [
  ["on-primary", "primary"],
  ["on-primary-container", "primary-container"],
  ["on-secondary-container", "secondary-container"],
  ["on-surface", "surface"],
  ["on-surface", "surface-container"],
  ["on-surface-variant", "surface"],
  ["on-surface-variant", "surface-container"],
  ["on-surface-variant", "surface-container-low"],
  ["on-surface", "surface-container-highest"],
  ["primary", "surface-container"],
  ["tertiary", "surface-container"],
  ["primary", "surface"],
  ["primary", "surface-container-low"],
];

const dark = css.indexOf("@media (prefers-color-scheme: dark)");
const roles = (block: string) => new Map([...block.matchAll(/--md-sys-color-([a-z-]+):\s*(#[0-9a-f]{6})/gi)].map(([, k, v]) => [k, v]));
const themes = { light: roles(css.slice(0, dark)), dark: roles(css.slice(dark)) };

function luminance(hex: string) {
  const [r, g, b] = [1, 3, 5].map((i) => {
    const v = parseInt(hex.slice(i, i + 2), 16) / 255;
    return v <= 0.04045 ? v / 12.92 : ((v + 0.055) / 1.055) ** 2.4;
  });
  return 0.2126 * r + 0.7152 * g + 0.0722 * b;
}

test("text keeps 4.5:1 contrast in both themes", () => {
  for (const [name, colors] of Object.entries(themes)) {
    for (const [fg, bg] of PAIRS) {
      const [hi, lo] = [luminance(colors.get(fg)!), luminance(colors.get(bg)!)].sort((a, b) => b - a);
      assert.ok((hi + 0.05) / (lo + 0.05) >= 4.5, `${name}: ${fg} on ${bg}`);
    }
  }
});

test("themeColor is the surface color of each scheme", () => {
  assert.equal(c.site.themeColor.light, themes.light.get("surface"));
  assert.equal(c.site.themeColor.dark, themes.dark.get("surface"));
});
