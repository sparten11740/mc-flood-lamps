import assert from "node:assert/strict";
import { execFileSync } from "node:child_process";
import { readFileSync } from "node:fs";
import { test } from "node:test";
import { fileURLToPath } from "node:url";
import { nodes } from "./nodes.mjs";

test("the release matrix covers every jar with a required renderer on CurseForge", () => {
  const script = fileURLToPath(new URL("./release-matrix.mjs", import.meta.url));
  const { include } = JSON.parse(execFileSync(process.execPath, [script], { encoding: "utf8" }));
  assert.deepEqual(include.map(({ minecraft, loader }) => `${minecraft}-${loader}`).sort(), nodes().sort());

  // A literal entry in this upload step applies to every row, including both shared 26.1.2 jars.
  const path = new URL("../.github/workflows/release.yml", import.meta.url);
  const steps = readFileSync(path, "utf8").split(/^ +- uses: /m);
  const uploads = steps.filter((step) => /^[^\n]+\/curseforge\/upload@/.test(step));
  assert.equal(uploads.length, 1);
  assert.doesNotMatch(uploads[0], /^ +if:/m, "All release targets must reach the CurseForge step");
  const dependencies = uploads[0].match(/^( +)dependencies: \|\r?\n((?:\1 +[^\n]+(?:\n|$))+)/m)?.[2];
  assert.ok(dependencies, "Missing CurseForge dependency list");
  const entries = dependencies.trim().split(/\r?\n/).map((line) => line.trim());
  const renderer = entries.filter((entry) => /luminel/i.test(entry));
  assert.deepEqual(renderer, ["luminel:required"]);
});
