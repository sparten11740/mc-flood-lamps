#!/usr/bin/env node
// Rebuild the fixture, matching lenses from the Java palette, plus the four data formats.
import { mkdirSync, readFileSync, rmSync, writeFileSync } from "node:fs";
import { dirname, join } from "node:path";
import { crc32, deflateSync, gzipSync } from "node:zlib";
import { TREE, treeProperties } from "./nodes.mjs";

const { mod_id: mod } = treeProperties();
const id = `${mod}:flood_lamp`;
const root = join(TREE, "src");
const optics = readFileSync(join(root, "main/java/dev/floodlamps/Optics.java"), "utf8");
const dyes = [...optics.matchAll(/Map.entry\("(\w+)", (0x\w+)\)/g)].map(([, dye, rgb]) => [dye, Number(rgb)]);
if (dyes.length !== 16) throw new Error("Check the fixture palette");
const assets = `assets/${mod}`;
const common = join(root, "generated/common", assets);
const rotations = { north: {}, east: { y: 90 }, south: { y: 180 }, west: { y: 270 }, up: { x: 270 }, down: { x: 90 } };
const formats = { "1.20.1": 3465, "1.21.1": 3955, "1.21.4": 4189, "26.1": 4189 };
const multipart = [];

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

/** A ribbed lamp head, amber pivots, and a wide mounting shoe. The lens sits at z=4.5, just behind the light. */
function box(from, to, texture, angle = 0) {
  const sides = Object.keys(rotations);
  const faces = Object.fromEntries(sides.map((side) => [side, { texture: "#" + texture, uv: [0, 0, 16, 16] }]));
  const rotation = { origin: [8, 8, 8], axis: "x", angle };
  return { from, to, ...(angle ? { rotation } : {}), faces };
}

function housing(angle) {
  const parts = [box([3, 5, 14], [13, 11, 16], "frame"), box([5, 6, 12], [11, 10, 14], "metal"),
    box([2, 7, 11], [14, 9, 13], "metal"), box([2, 3.5, 5], [14, 12.5, 10], "frame", angle),
    box([2.5, 4, 4.65], [13.5, 12, 5], "metal", angle)];
  for (const x of [1, 14]) {
    parts.push(box([x, 7, 7], [x + 1, 9, 13], "metal"), box([x - .1, 6.9, 6.9], [x + 1.1, 9.1, 9.1], "brass"));
  }
  for (let x = 3; x < 14; x += 2) parts.push(box([x, 4, 10], [x + .75, 12, 11], "metal", angle));
  return parts;
}

function model(elements, lens = "off") {
  return { parent: "minecraft:block/block", textures: { particle: `${mod}:block/frame`, frame: `${mod}:block/frame`,
    metal: `${mod}:block/metal`, brass: `${mod}:block/brass`, lens: `${mod}:block/${lens}` }, elements };
}

function part(name, when, contents) {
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

for (const [index, angle] of [0, -45, 45].entries()) {
  const tilt = String(index);
  part(`head_${tilt}`, { tilt }, model(housing(angle)));
  const glass = [box([3, 4.5, 4.5], [13, 11.5, 4.65], "lens", angle)];
  poweredLens(`lit_${tilt}`, glass);
  part(`lens_${tilt}_off`, { tilt, lit: "false" }, model(glass));
  for (const [color] of dyes) {
    part(`lens_${tilt}_${color}`, { tilt, lit: "true", color }, {
      parent: `${mod}:block/lit_${tilt}`, textures: { particle: `${mod}:block/frame`, lens: `${mod}:block/${color}` },
    });
  }
}
write(common, "blockstates/flood_lamp.json", { multipart });
write(common, "models/item/flood_lamp.json", model([...housing(0),
  box([3, 4.5, 4.5], [13, 11.5, 4.65], "lens")], "white"));
for (const [lang, label] of [["en_us", "Flood Lamp"], ["de_de", "Flutlicht"]]) {
  write(common, `lang/${lang}.json`, { [`block.${mod}.flood_lamp`]: label, [`item.${mod}.flood_lamp`]: label });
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
  write(out, `data/${mod}/loot_table${suffix}/blocks/flood_lamp.json`, { type: "minecraft:block",
    pools: [{ rolls: 1, entries: [{ type: "minecraft:item", name: id }] }] });
  if (format === "1.21.4" || format === "26.1") {
    write(out, `${assets}/items/flood_lamp.json`,
      { model: { type: "minecraft:model", model: `${mod}:item/flood_lamp` } });
  }
  write(join(root, "gametest/generated", format), `data/${mod}/structure${suffix}/empty.nbt`, emptySite(version));
}
