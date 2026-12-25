#!/usr/bin/env node
// Rebuild the fixture, matching lenses from the Java palette, plus the four data formats.
import { execFileSync } from "node:child_process";
import { mkdirSync, readFileSync, rmSync, writeFileSync } from "node:fs";
import { dirname, join } from "node:path";
import { crc32, deflateSync, gzipSync } from "node:zlib";
import { fixtures, mount } from "./lamp_shapes.mjs";
import { crafting } from "./lamp_recipes.mjs";
import { TREE, treeProperties } from "./nodes.mjs";

const { mod_id: mod } = treeProperties();
const root = join(TREE, "src");
const optics = readFileSync(join(root, "main/java/dev/floodlamps/Optics.java"), "utf8");
const dyes = [...optics.matchAll(/Map.entry\("(\w+)", (0x\w+)\)/g)].map(([, dye, rgb]) => [dye, Number(rgb)]);
if (dyes.length !== 16) throw new Error("Check the fixture palette");
const assets = `assets/${mod}`;
const common = join(root, "generated/common", assets);
const rotations = { north: {}, east: { y: 90 }, south: { y: 180 }, west: { y: 270 }, up: { x: 270 }, down: { x: 90 } };
const formats = { "1.20.1": 3465, "1.21.1": 3955, "1.21.4": 4189, "26.1": 4189 };

function write(folder, name, data) {
  const file = join(folder, name);
  mkdirSync(dirname(file), { recursive: true });
  writeFileSync(file, Buffer.isBuffer(data) ? data : JSON.stringify(data, null, 2) + "\n");
}

function word(n) {
  const b = Buffer.alloc(4);
  b.writeUInt32BE(n);
  return b;
}

function chunk(name, data) {
  const bytes = Buffer.concat([Buffer.from(name), data]);
  return Buffer.concat([word(data.length), bytes, word(crc32(bytes))]);
}

/** A square opaque RGB texture. */
function png(size, color) {
  const data = Buffer.alloc(size * (size * 3 + 1));
  for (let y = 0; y < size; y++) {
    for (let x = 0; x < size; x++) data.writeUIntBE(color(x, y), y * (size * 3 + 1) + 1 + x * 3, 3);
  }
  const header = Buffer.concat([word(size), word(size), Buffer.from([8, 2, 0, 0, 0])]);
  return Buffer.concat([Buffer.from("89504e470d0a1a0a", "hex"), chunk("IHDR", header),
    chunk("IDAT", deflateSync(data)), chunk("IEND", Buffer.alloc(0))]);
}

function brightness(rgb, factor) {
  return [16, 8, 0].reduce((n, bit) => n * 256 + Math.min(255, Math.round(((rgb >> bit) & 255) * factor)), 0);
}

/** Keep the lens bright even when a dark dye colors the glass. */
function highlight(rgb, strength) {
  return [16, 8, 0].reduce((n, bit) =>
    n * 256 + Math.round(((rgb >> bit) & 255) * (1 - strength) + 255 * strength), 0);
}

function model(elements, lens = "off") {
  return { parent: "minecraft:block/block", textures: { particle: `${mod}:block/frame`, frame: `${mod}:block/frame`,
    metal: `${mod}:block/metal`, brass: `${mod}:block/brass`, lens: `${mod}:block/${lens}` }, elements };
}

function part(multipart, name, when, contents) {
  write(common, `models/block/${name}.json`, contents);
  for (const [facing, rotate] of Object.entries(rotations)) {
    multipart.push({ when: { facing, ...when }, apply: { model: `${mod}:block/${name}`, ...rotate } });
  }
}

rmSync(join(root, "generated"), { recursive: true, force: true });
rmSync(join(root, "gametest/generated"), { recursive: true, force: true });
for (const [name, rgb] of [["frame", 0x273342], ["metal", 0x516374], ["brass", 0xE08B32]]) {
  write(common, `textures/block/${name}.png`, png(16, (x, y) =>
    brightness(rgb, y === 0 || x === 0 ? 1.26 : y === 15 || x === 15 ? .72 : 1 - ((x * 3 + y * 5) % 7) * .013)));
}
const lenses = [...dyes, ["off", 0x35485B]];
for (const [name, rgb] of lenses) {
  write(common, `textures/block/${name}.png`, png(16, (x, y) => {
    const core = x % 4 === 2 && y % 4 === 2;
    if (name === "off") return brightness(rgb, x % 4 === 0 || y % 4 === 0 ? .68 : core ? 1.4 : 1);
    if (core) return highlight(rgb, .8);
    return x % 4 === 0 || y % 4 === 0 ? brightness(rgb, .7) : highlight(rgb, .18);
  }));
  write(common, `textures/block/round_${name}.png`, png(16, (x, y) => {
    const radius = Math.hypot(x - 7.5, y - 7.5);
    const glint = x + y >= 7 && x + y <= 8 && x < 7;
    if (name === "off") {
      if (glint) return 0x829BAE;
      return brightness(rgb, radius < 2 ? 1.6 : radius > 7 ? .52 : Math.floor(radius) % 2 ? .82 : 1);
    }
    const ridge = Math.floor(radius) % 2 ? .09 : 0;
    return highlight(rgb, Math.min(.95, .09 + .84 * (1 - radius / 8) ** 2 + ridge + (glint ? .4 : 0)));
  }));
}
write(common, "icon.png", png(64, (x, y) => {
  const dx = Math.abs(x - 31.5), dy = Math.abs(y - 28.5);
  if (dx < 21 && dy < 13) return (x + 1) % 7 < 2 || (y + 1) % 7 < 2 ? 0xFFBD5C : 0xFFF6CF;
  if (dx < 25 && dy < 17) return 0x455973;
  if ((dx < 30 && dy < 4) || (dx < 12 && y >= 54 && y < 59)) return 0xF5A134;
  if ((dx > 25 && dx < 29 && y >= 28 && y < 51) || (dx < 29 && y >= 48 && y < 52)
    || (dx < 5 && y >= 48 && y < 56)) return 0x7F95AB;
  return 0x111C2E;
}));

/** Only the powered glass gets maximum vertex light. Each dye inherits the same geometry for this tilt. */
function poweredLens(name, elements) {
  for (const format of Object.keys(formats)) {
    const key = { "1.20.1": "forge_data", "1.21.1": "neoforge_data" }[format];
    const emission = key ? { [key]: { block_light: 15, sky_light: 15, ambient_occlusion: false } }
      : { light_emission: 15, shade_direction_override: "up" };
    const glass = elements.map((element) => ({ ...element, shade: false, ...emission }));
    write(join(root, "generated", format, assets), `models/block/${name}.json`,
      { parent: "minecraft:block/block", ambientocclusion: false, elements: glass });
  }
}

for (const { id, prefix, housing, lens } of fixtures) {
  const multipart = [];
  part(multipart, `base_${prefix}mount`, { part: "0" }, model(mount()));
  part(multipart, `head_${prefix}0`, { part: "1" }, model(housing(0)));
  const glass = lens(0);
  poweredLens(`lit_${prefix}0`, glass);
  part(multipart, `lens_${prefix}0_off`, { part: "2", lit: "false" }, model(glass, prefix + "off"));
  for (const [color] of dyes) {
    part(multipart, `lens_${prefix}0_${color}`, { part: "2", lit: "true", color }, {
      parent: `${mod}:block/lit_${prefix}0`,
      textures: { particle: `${mod}:block/frame`, lens: `${mod}:block/${prefix}${color}` },
    });
  }
  write(common, `blockstates/${id}.json`, { multipart });
  write(common, `models/item/${id}.json`, model([...mount(), ...housing(0), ...lens(0)], prefix + "white"));
}
execFileSync("java", ["-Djava.awt.headless=true", join(TREE, "../tools/Stencils.java"),
  join(common, "textures/masks")]);

for (const lang of ["en_us", "de_de"]) {
  const labels = {
    "message.floodlamps.aim": lang === "en_us" ? "Aim lamp" : "Lampe ausrichten",
    "message.floodlamps.move": lang === "en_us" ? "Aim" : "Zielen",
    "message.floodlamps.exit": lang === "en_us" ? "Done" : "Fertig",
    "message.floodlamps.masks": lang === "en_us" ? "Masks" : "Masken",
    "message.floodlamps.back": lang === "en_us" ? "Back" : "Zurück",
    "message.floodlamps.select": lang === "en_us" ? "Select" : "Auswählen",
    "message.floodlamps.none": lang === "en_us" ? "None" : "Keine",
    "message.floodlamps.flight": lang === "en_us" ? "Bat" : "Fledermaus",
    "message.floodlamps.star": lang === "en_us" ? "Star" : "Stern",
    "message.floodlamps.heart": lang === "en_us" ? "Heart" : "Herz",
  };
  for (const fixture of fixtures) {
    for (const type of ["block", "item"]) labels[`${type}.${mod}.${fixture.id}`] = fixture[lang];
  }
  write(common, `lang/${lang}.json`, labels);
}

/** Minimal 6 × 6 × 6 GameTest structure, with no blocks or entities. */
function emptySite(version) {
  const tag = (type, name) => Buffer.concat([Buffer.from([type, 0, name.length]), Buffer.from(name)]);
  const empty = (key) => Buffer.concat([tag(9, key), Buffer.alloc(5)]);
  const compressed = gzipSync(Buffer.concat([tag(10, ""), tag(3, "DataVersion"), word(version), tag(9, "size"),
    Buffer.of(3), word(3), word(6), word(6), word(6), empty("palette"), empty("blocks"), empty("entities"),
    Buffer.of(0)]));
  compressed[9] = 255; // Unspecified OS, the same on macOS and Linux CI.
  return compressed;
}

for (const [format, version] of Object.entries(formats)) {
  const out = join(root, "generated", format);
  const suffix = format === "1.20.1" ? "s" : "";
  for (const { id } of fixtures) {
    const { recipe, unlock } = crafting(format, id, `${mod}:${id}`);
    write(out, `data/${mod}/recipe${suffix}/${id}.json`, recipe);
    write(out, `data/${mod}/advancement${suffix}/recipes/redstone/${id}.json`, unlock);
    write(out, `data/${mod}/loot_table${suffix}/blocks/${id}.json`, { type: "minecraft:block",
      pools: [{ rolls: 1, entries: [{ type: "minecraft:item", name: `${mod}:${id}` }] }] });
    if (format === "1.21.4" || format === "26.1") {
      write(out, `${assets}/items/${id}.json`,
        { model: { type: "minecraft:model", model: `${mod}:item/${id}` } });
    }
  }
  write(join(root, "gametest/generated", format), `data/${mod}/structure${suffix}/empty.nbt`, emptySite(version));
}
