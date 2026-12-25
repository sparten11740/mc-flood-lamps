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
  for (const id of ["flood_lamp", "round_flood_lamp"]) {
    assert.ok(english[`block.floodlamps.${id}`]);
    assert.ok(english[`item.floodlamps.${id}`]);
  }
  asked.forEach((key) => assert.ok(key in english, key));
});

const fixtures = [["flood_lamp", ""], ["round_flood_lamp", "round_"]];
for (const [id, prefix] of fixtures) {
  test(`${id} separates the base, housing and lens for every combination of mount, tilt, dye and power`, () => {
    const assets = join(LANG, "..");
    const parts = JSON.parse(readFileSync(join(assets, `blockstates/${id}.json`))).multipart;
    const colors = new Set(parts.filter(({ when }) => when.color).map(({ when }) => when.color));
    assert.equal(colors.size, 16);
    const models = new Set(readdirSync(join(assets, "models/block")).map((file) => file.replace(/\.json$/, "")));
    const expected = (values) => parts.filter(({ when }) =>
      Object.entries(when).every(([key, value]) => values[key] === value))
      .map(({ apply }) => apply.model.split("/")[1]);
    for (const facing of ["north", "south", "up", "down", "east", "west"]) {
      for (const tilt of ["0", "1", "2"]) {
        for (const color of colors) {
          for (const lit of ["true", "false"]) {
            const values = { facing, tilt, color, lit };
            const lens = `lens_${prefix}0_${lit === "true" ? color : "off"}`;
            const names = [`base_${prefix}mount`, `head_${prefix}0`, lens];
            names.forEach((name, index) => {
              assert.deepEqual(expected({ ...values, part: String(index) }), [name]);
              assert(models.has(name), name);
            });
          }
        }
      }
    }
  });
}

const formats = ["1.20.1", "1.21.1", "1.21.4", "26.1"];

for (const format of formats) {
  test(`both survival recipes unlock with a redstone lamp on ${format}`, () => {
    const data = join(TREE, "src/generated", format, "data/floodlamps");
    const oldest = format === "1.20.1";
    const suffix = oldest ? "s" : "";
    const ingredient = (item) => oldest || format === "1.21.1" ? { item } : item;
    for (const [id] of fixtures) {
      const file = (folder) => JSON.parse(readFileSync(join(data, folder, id + ".json"), "utf8"));
      const recipe = file(`recipe${suffix}`);
      assert.equal(recipe.type, "minecraft:crafting_shaped");
      assert.deepEqual(recipe.pattern, id === "flood_lamp" ? ["GGG", "ILI", " I "] : [" G ", "GLG", "III"]);
      assert.deepEqual(recipe.key, { G: ingredient("minecraft:glass_pane"), I: ingredient("minecraft:iron_ingot"),
        L: ingredient("minecraft:redstone_lamp") });
      const lamp = `floodlamps:${id}`;
      assert.deepEqual(recipe.result, oldest ? { item: lamp } : { id: lamp, count: 1 });
      const unlock = file(`advancement${suffix}/recipes/redstone`);
      assert.deepEqual(unlock.rewards.recipes, [lamp]);
      assert.equal(unlock.criteria.has_lamp.trigger, "minecraft:inventory_changed");
      const input = unlock.criteria.has_lamp.conditions.items;
      assert.deepEqual(input, [{ items: oldest ? ["minecraft:redstone_lamp"] : "minecraft:redstone_lamp" }]);
    }
  });
}

function blockModel(name, format = "common") {
  return JSON.parse(readFileSync(join(TREE, "src/generated", format,
    "assets/floodlamps/models/block", name + ".json"), "utf8"));
}

for (const [id, prefix] of fixtures) {
  test(`only powered ${id} lenses have full brightness in each format`, () => {
    const off = blockModel(`lens_${prefix}0_off`);
    for (const part of [...off.elements, ...blockModel(`head_${prefix}0`).elements]) {
      assert(!part.light_emission && !part.forge_data && !part.neoforge_data);
    }
    for (const file of readdirSync(join(LANG, "../models/block"))) {
      if (!file.startsWith(`lens_${prefix}0_`) || file.endsWith("_off.json")) continue;
      const lens = blockModel(file.slice(0, -5));
      assert.equal(lens.parent, `floodlamps:block/lit_${prefix}0`);
      const color = file.slice(`lens_${prefix}0_`.length, -5);
      assert.equal(lens.textures.lens, `floodlamps:block/${prefix}${color}`);
    }
    for (const format of formats) {
      const lit = blockModel(`lit_${prefix}0`, format);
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
  });
}

test("the round lens tiles one continuous disk in front of the pivot", () => {
  const { elements } = blockModel("lens_round_0_off");
  let edge = 13;
  for (const { from, to, rotation, faces } of elements) {
    assert.equal(rotation?.angle ?? 0, 0);
    if (rotation) assert.deepEqual(rotation.origin, [8, 8, 8]);
    assert.equal(to[1], edge);
    assert.equal(from[2], 4.5);
    assert.equal(from[0] + to[0], 16);
    const uv = [from[0], 16 - to[1], to[0], 16 - from[1]].map((v) => (v - 3) * 1.6);
    assert.deepEqual(faces.north.uv, uv);
    const radius = Math.hypot(to[0] - 8, (to[1] + from[1]) / 2 - 8);
    assert(Math.abs(radius - 5) < .35);
    edge = from[1];
  }
  assert.equal(edge, 3);
});

for (const [id, prefix] of fixtures) {
  test(`${id} clears the backplate through the allowed range of motion`, () => {
    const [plate] = blockModel(`base_${prefix}mount`).elements;
    const clearance = plate.from[2] - 8;
    const head = blockModel(`head_${prefix}0`), glass = blockModel(`lens_${prefix}0_off`);
    for (const { from, to } of [...head.elements, ...glass.elements]) {
      const extents = from.map((value, axis) => Math.max(Math.abs(value - 8), Math.abs(to[axis] - 8)));
      // The lamp always points out from the mount. Only positive local Z can reach behind the pivot.
      extents[2] = Math.max(0, to[2] - 8);
      assert(Math.hypot(...extents) < clearance, `${id} part at ${from} reaches the mounting plate`);
    }
  });
}
