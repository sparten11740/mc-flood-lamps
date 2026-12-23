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

const formats = ["1.20.1", "1.21.1", "1.21.4", "26.1"];

function blockModel(name, format = "common") {
  return JSON.parse(readFileSync(join(TREE, "src/generated", format,
    "assets/floodlamps/models/block", name + ".json"), "utf8"));
}

test("only powered lenses have full brightness, using the target format's emission settings", () => {
  for (const tilt of [0, 1, 2]) {
    const off = blockModel(`lens_${tilt}_off`);
    for (const part of [...off.elements, ...blockModel(`head_${tilt}`).elements]) {
      assert(!part.light_emission && !part.forge_data && !part.neoforge_data);
    }
    for (const file of readdirSync(join(LANG, "../models/block"))) {
      if (!file.startsWith(`lens_${tilt}_`) || file.endsWith("_off.json")) continue;
      const lens = blockModel(file.slice(0, -5));
      assert.equal(lens.parent, `floodlamps:block/lit_${tilt}`);
      assert.equal(lens.textures.lens, "floodlamps:block/" + file.slice(7, -5));
    }
    for (const format of formats) {
      const lit = blockModel(`lit_${tilt}`, format);
      assert.equal(lit.ambientocclusion, false);
      assert.equal(lit.elements.length, off.elements.length);
      for (const [i, part] of lit.elements.entries()) {
        const { shade, light_emission, shade_direction_override, forge_data, neoforge_data, ...shape } = part;
        assert.deepEqual(shape, off.elements[i]);
        assert.equal(shade, false);
        const light = { block_light: 15, sky_light: 15, ambient_occlusion: false };
        assert.deepEqual(forge_data, format === "1.20.1" ? light : undefined);
        assert.deepEqual(neoforge_data, format === "1.21.1" ? light : undefined);
        if (!forge_data && !neoforge_data) {
          assert.equal(light_emission, 15);
          assert.equal(shade_direction_override, "up");
        }
      }
    }
  }
});
