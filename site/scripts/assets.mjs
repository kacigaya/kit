import { readFileSync, writeFileSync } from "node:fs";

const root = new URL("../../", import.meta.url);
const pub = new URL("../public/", import.meta.url);

const primary = readFileSync(new URL("../app/tokens.css", import.meta.url), "utf8").match(/--md-sys-color-primary: (#[0-9a-f]{6})/)[1];
const mark = readFileSync(new URL("assets/icons/kit.svg", root), "utf8").match(/<svg[^>]*>(.*)<\/svg>/s)[1].replaceAll("currentColor", "#ffffff");
writeFileSync(
  new URL("logo.svg", pub),
  `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24"><rect width="24" height="24" rx="6" fill="${primary}"/><g transform="translate(4 4) scale(.6667)">${mark}</g></svg>\n`,
);
