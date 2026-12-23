// node --test tools/*.test.mjs
// The language files naming the same things, each key the code asks for among them.

import assert from "node:assert/strict";
import { readdirSync, readFileSync } from "node:fs";
import { join } from "node:path";
import { test } from "node:test";
import { TREE } from "./nodes.mjs";

const LANG = join(TREE, "src/generated/common/assets/floodlamps/lang");
const CODE = join(TREE, "src/main/java");
const read = (name) => JSON.parse(readFileSync(join(LANG, name), "utf8"));

test("every language names what English does, with the same placeholders", () => {
  const english = read("en_us.json");
  for (const file of readdirSync(LANG)) {
    const other = read(file);
    assert.deepEqual(Object.keys(other).sort(), Object.keys(english).sort(), file);
    for (const [key, text] of Object.entries(other)) {
      assert.equal(text.split("%s").length, english[key].split("%s").length, `${file} ${key}`);
    }
  }
});

test("English names every key the code asks for", () => {
  const english = read("en_us.json");
  const sources = readdirSync(CODE, { recursive: true }).filter((file) => file.endsWith(".java"))
    .map((file) => readFileSync(join(CODE, file), "utf8")).join("\n");
  const asked = [...sources.matchAll(/"((?:key|item|message)\.floodlamps\.[a-z_.]+)"/g)].map((match) => match[1]);
  assert.ok(english["block.floodlamps.flood_lamp"]);
  asked.forEach((key) => assert.ok(key in english, key));
});

test("every mount, tilt, dye and switch state selects one housing and one lens", () => {
  const assets = join(LANG, "..");
  const parts = JSON.parse(readFileSync(join(assets, "blockstates/flood_lamp.json"))).multipart;
  const colors = new Set(parts.filter(({ when }) => when.color).map(({ when }) => when.color));
  assert.equal(colors.size, 16);
  const models = new Set(readdirSync(join(assets, "models/block")).map((file) => file.replace(/\.json$/, "")));
  const expected = (values) => parts.filter(({ when }) =>
    Object.entries(when).every(([key, value]) => values[key] === value)).map(({ apply }) => apply.model.split("/")[1]);
  for (const facing of ["north", "south", "up", "down", "east", "west"]) {
    for (const tilt of ["0", "1", "2"]) {
      for (const color of colors) {
        for (const lit of ["true", "false"]) {
          const names = expected({ facing, tilt, color, lit });
          assert.deepEqual(names, [`head_${tilt}`, `lens_${tilt}_${lit === "true" ? color : "off"}`]);
          names.forEach((name) => assert(models.has(name), name));
        }
      }
    }
  }
});
