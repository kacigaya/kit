import { readFileSync } from "node:fs";
import { join } from "node:path";

export function kitVersion() {
  const version = readFileSync(join(process.cwd(), "../gradle.properties"), "utf8").match(/^VERSION_NAME=(\S+)$/m)?.[1];
  if (!version) throw new Error("gradle.properties has no VERSION_NAME");
  return version;
}
