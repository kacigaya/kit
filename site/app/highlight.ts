export type Token = { text: string; kind?: "keyword" | "call" | "literal" | "name" };

const KOTLIN =
  /(?<literal>"(?:\\.|[^"\\])*"|\b(?:true|false|null)\b|\b\d+(?:\.\d+)?f?\b)|(?<keyword>\b(?:val|fun|override|super|this)\b)|(?<name>(?<!val )\b\w+(?= = ))|(?<call>\b\w+(?=\(| \{|<\w+> \{))/g;
const SHELL = /(?<literal>"[^"]*")|(?<call>^\w+)|(?<name>(?<=\s)--?[\w-]+)/g;

export function highlight(code: string, lang: "kotlin" | "shell"): Token[] {
  const tokens: Token[] = [];
  let end = 0;
  for (const match of code.matchAll(lang === "kotlin" ? KOTLIN : SHELL)) {
    if (match.index > end) tokens.push({ text: code.slice(end, match.index) });
    const kind = Object.entries(match.groups!).find(([, text]) => text !== undefined)![0] as Token["kind"];
    tokens.push({ text: match[0], kind });
    end = match.index + match[0].length;
  }
  if (end < code.length) tokens.push({ text: code.slice(end) });
  return tokens;
}
