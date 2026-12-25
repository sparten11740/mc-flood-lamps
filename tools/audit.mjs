#!/usr/bin/env node
// Audits the jars a build made, before anyone plays them: every node has its jar, and each jar holds
// only what its own loader and game version should load. It carries its loader's metadata and no other's, that
// metadata pins the node's Minecraft versions, and it holds none of the other loaders' classes, no GameTests, nothing
// of Blockpilot's and none of Luminel's API, which Flood Lamps compiles against and never bundles.
//
//   node tools/audit.mjs
//
// Reads build/libs as ./gradlew assemble leaves it. The exit code is 0 when every jar holds up and 1 when one does not.
import { spawnSync } from "node:child_process";
import { existsSync, readdirSync } from "node:fs";
import { basename, join } from "node:path";
import { jarOf, loaderOf, nodeProperties, nodes, ROOT, supportedReleases, treeProperties } from "./nodes.mjs";

const LIBS = join(ROOT, "build", "libs");

// Each loader's metadata file, how it names the Minecraft versions the jar accepts, and the halves of
// dev/floodlamps/platform its jar must not hold: the other loaders', and forgelike/ outside NeoForge and Forge.
const METADATA = {
  fabric: {
    file: "fabric.mod.json", pins: (text, range) => JSON.parse(text).depends?.minecraft === range,
    foreign: ["neoforge", "forge", "forgelike"],
  },
  neoforge: {
    file: "META-INF/neoforge.mods.toml", pins: (text, range) => dependencyRange(text, "minecraft") === range,
    foreign: ["fabric", "forge"],
  },
  forge: {
    file: "META-INF/mods.toml", pins: (text, range) => dependencyRange(text, "minecraft") === range,
    foreign: ["fabric", "neoforge"],
  },
};
// The most output an unzip may give, in bytes: far more than a jar's listing or any one entry of it.
const UNZIP_OUTPUT = 1 << 26;

// Keep test fixtures, optional dependencies and nested jars out of the distribution.
const NEVER = [/^dev\/floodlamps\/gametest\//, /FloodLampsGameTests/, /\/structures?\/empty\.nbt$/,
  /^dev\/blockpilot\//, /^dan200\/computercraft\//, /\.jar$/i, /^dev\/luminel\//];

const failures = [];

/** Records a jar's fault. */
function fault(jar, what) {
  failures.push(`${jar}: ${what}`);
}

/** Read a loader dependency without matching the jar's own mod declaration. */
function dependencyRange(toml, id) {
  const block = toml.split("[[dependencies.").slice(1).find((part) => part.match(/modId\s*=\s*"([^"]*)"/)?.[1] === id);
  return block?.match(/versionRange\s*=\s*"([^"]*)"/)?.[1];
}

/** A shared jar must admit the oldest tested runtime as well as the version it was built against. */
function auditShared(name, loader, properties, text) {
  const releases = supportedReleases(properties);
  if (releases.length < 2) return;
  const first = releases[0];
  const from = first.minecraft_version;
  const to = releases.at(-1).minecraft_version;
  const fabric = loader === "fabric";
  const range = fabric ? `>=${from} <=${to}` : `[${from},${to}]`;
  if (properties.minecraft_version_range !== range) {
    fault(name, `expected Minecraft ${range} for the advertised versions`);
  }
  const metadata = fabric ? JSON.parse(text) : null;
  const required = fabric ? metadata.depends?.["fabric-api"] : dependencyRange(text, "neoforge");
  const expected = fabric ? `>=${first.fabric_api_version.split("+")[0]}` : `[${first.neo_version},)`;
  if (required !== expected) {
    fault(name, `expected ${fabric ? "Fabric API" : "NeoForge"} ${expected} for Minecraft ${from}, found ${required}`);
  }
}

/** Validate the optional client library on every loader, including the fixed Fabric 26.4 line. */
function auditLuminel(name, loader, properties, text) {
  const fabric = loader === "fabric";
  const metadata = fabric ? JSON.parse(text) : null;
  const minimum = properties.luminel_min_version ?? treeProperties().luminel_min_version;
  if (!minimum || (fabric
    ? metadata.suggests?.luminel !== `>=${minimum} <2.0.0-` || !metadata.breaks?.luminel?.includes(`<${minimum}`)
    : dependencyRange(text, "luminel") !== `[${minimum},2-alpha)`)) {
    fault(name, `expected Luminel 1.x from ${minimum} on Minecraft ${properties.minecraft_version}`);
  }
}

/** The icon the mod list shows, under the one key its loader reads: NeoForge 26.2 and later warn about logoFile. */
function auditIcon(name, loader, properties, text) {
  const [major, minor] = properties.minecraft_version.split(".").map(Number);
  const key = loader === "neoforge" && (major > 26 || (major === 26 && minor >= 2)) ? "iconFile" : "logoFile";
  const found = loader === "fabric" ? `icon=${JSON.parse(text).icon}`
    : [...text.matchAll(/^(logoFile|iconFile)="([^"]+)"/gm)].map(([, field, path]) => `${field}=${path}`).join(", ");
  const expected = `${loader === "fabric" ? "icon" : key}=assets/floodlamps/icon.png`;
  if (found !== expected) fault(name, `expected ${expected}, found ${found || "no icon"}`);
}

/** Entry points, fixture, lens and data format in each distributed jar. */
function auditItem(jar, name, paths, loader, format) {
  const adapters = {
    fabric: ["fabric/FabricEntrypoint", "fabric/client/FabricClientEntrypoint"],
    neoforge: ["neoforge/NeoForgeEntrypoint", "neoforge/NeoForgeEntrypoint$Client", "forgelike/ForgeRegistration",
      "forgelike/client/KeyModifiers"],
    forge: ["forge/ForgeEntrypoint", "forge/ForgeEntrypoint$Client", "forgelike/ForgeRegistration",
      "forgelike/client/KeyModifiers"],
  };
  const classes = ["FloodLamps", "LampEffect", "Optics", "Optics$Vector", "client/Beam", "client/LampClient",
    "client/MaskPicker", "client/LensFace", "client/SpotStencil", "client/FarSpot", "client/AirBeam",
    "LampSettings", "Stencil", "mc/LampControls", "Aim", "mc/AimMessage", "mc/AimStorage",
    "client/LampCommands", "mc/client/ControlScreen", "client/AimScreen", "client/AimHud", "client/AimView",
    "mc/client/FixtureRenderer", "mc/FloodLampBlock", "mc/LampEntity", "mc/compat/LampPeripheral",
    ...adapters[loader].map((path) => `platform/${path}`)];
  const sources = new Set(classes.map((path) => path.split("$")[0]));
  for (const path of paths) {
    const type = /^dev\/floodlamps\/(.+)\.class$/.exec(path)?.[1];
    if (type && !sources.has(type.split("$")[0])) fault(name, `unexpected class ${type}`);
  }
  const fixtures = ["flood_lamp", "round_flood_lamp"];
  const assets = ["icon.png", "textures/block/frame.png", "lang/en_us.json", "lang/de_de.json"];
  for (const id of ["flight", "star", "heart"]) {
    assets.push(`textures/masks/${id}.png`, `textures/lens_stencils/${id}.png`);
  }
  const data = [];
  const suffix = format === "1.20.1" ? "s" : "";
  for (const id of fixtures) {
    assets.push(`blockstates/${id}.json`, `models/item/${id}.json`);
    if (["1.21.4", "26.1"].includes(format)) assets.push(`items/${id}.json`);
    data.push(`data/floodlamps/loot_table${suffix}/blocks/${id}.json`,
      `data/floodlamps/recipe${suffix}/${id}.json`,
      `data/floodlamps/advancement${suffix}/recipes/redstone/${id}.json`);
  }
  const required = [...classes.map((path) => `dev/floodlamps/${path}.class`),
    ...assets.map((path) => `assets/floodlamps/${path}`), ...data,
    "LICENSE-APACHE_floodlamps", "LICENSE-MIT_floodlamps"];
  required.filter((entry) => !paths.includes(entry)).forEach((entry) => fault(name, `missing ${entry}`));
  const used = new Set();
  function visit(model) {
    const file = model.replace("floodlamps:", "assets/floodlamps/models/") + ".json";
    if (used.has(file)) return;
    used.add(file);
    if (!paths.includes(file)) return fault(name, `missing model ${file}`);
    const { parent, textures } = JSON.parse(entryText(jar, file));
    for (const texture of Object.values(textures ?? {})) {
      if (!texture.startsWith("floodlamps:")) continue;
      const png = texture.replace("floodlamps:", "assets/floodlamps/textures/") + ".png";
      if (!paths.includes(png)) fault(name, `missing texture ${png}`);
    }
    if (parent?.startsWith("floodlamps:")) visit(parent);
  }
  for (const id of fixtures) {
    const states = entryText(jar, `assets/floodlamps/blockstates/${id}.json`);
    if (states) {
      for (const { apply } of JSON.parse(states).multipart) visit(apply.model);
    }
  }
  for (const file of paths.filter((path) => /^assets\/floodlamps\/models\/block\/.*\.json$/.test(path))) {
    if (!used.has(file)) fault(name, `unreferenced model ${file}`);
  }
}

function auditIdentity(name, loader, text) {
  const { mod_version: version, mod_id: id, mod_name: title } = treeProperties();
  if (text.includes("${")) fault(name, "unexpanded metadata");
  if (loader === "fabric") {
    const json = JSON.parse(text);
    if (json.id !== id || json.version !== version || json.name !== title || json.depends.luminel
      || json.depends.blockpilot || json.suggests?.blockpilot !== "*"
      || json.depends.computercraft || json.suggests?.computercraft !== "*"
      || !json.breaks?.luminel?.includes(">=2.0.0-")) fault(name, "wrong identity or optional dependency");
  } else {
    const mod = text.split("[[dependencies.")[0];
    const dependency = text.split("[[dependencies.").find((part) => part.includes('modId="luminel"'));
    const flag = loader === "forge" ? "mandatory=false" : 'type="optional"';
    if (!mod.includes(`modId="${id}"`) || !mod.includes(`version="${version}"`) ||
      !mod.includes(`displayName="${title}"`)) fault(name, "wrong identity");
    const computercraft = text.split("[[dependencies.").find((part) => part.includes('modId="computercraft"'));
    if (!computercraft?.includes(flag) || !computercraft.includes('side="BOTH"')) {
      fault(name, "check optional computercraft");
    }
    const blockpilot = text.split("[[dependencies.").find((part) => part.includes('modId="blockpilot"'));
    if (!blockpilot?.includes(flag) || !blockpilot.includes('side="CLIENT"')) {
      fault(name, "check optional blockpilot");
    }
    if (!dependency?.includes(flag) || !dependency.includes('side="CLIENT"')) fault(name, "check optional Luminel");
  }
}

/** The paths of the entries in a jar. */
function entries(jar) {
  const listing = spawnSync("unzip", ["-Z1", jar], { encoding: "utf8", maxBuffer: UNZIP_OUTPUT });
  return listing.stdout.split("\n").filter(Boolean);
}

/** One entry of a jar, as text. */
function entryText(jar, path) {
  return spawnSync("unzip", ["-p", jar, path], { encoding: "utf8", maxBuffer: UNZIP_OUTPUT }).stdout;
}

/** Audits one node's jar against its node's loader and Minecraft versions. */
function audit(node) {
  const jar = jarOf(node);
  const name = basename(jar);
  if (!existsSync(jar)) {
    fault(name, "missing");
    return;
  }
  const loader = loaderOf(node);
  const properties = nodeProperties(node);
  const range = properties.minecraft_version_range;
  const paths = entries(jar);
  auditItem(jar, name, paths, loader, properties.data_format);
  const own = METADATA[loader];
  if (!paths.includes(own.file)) {
    fault(name, `no ${own.file}`);
  } else {
    const text = entryText(jar, own.file);
    if (!own.pins(text, range)) fault(name, `${own.file} does not pin Minecraft ${range}`);
    auditIdentity(name, loader, text);
    auditShared(name, loader, properties, text);
    auditLuminel(name, loader, properties, text);
    auditIcon(name, loader, properties, text);
  }
  const othersMetadata = Object.entries(METADATA).filter(([other]) => other !== loader).map(([, meta]) => meta.file);
  const strays = paths.filter((path) => othersMetadata.includes(path)
    || own.foreign.some((half) => path.startsWith(`dev/floodlamps/platform/${half}/`))
    || NEVER.some((pattern) => pattern.test(path)));
  strays.forEach((path) => fault(name, `holds ${path}`));
}

function main() {
  const every = nodes();
  every.forEach(audit);
  const expected = new Set(every.map((node) => basename(jarOf(node))));
  const built = existsSync(LIBS) ? readdirSync(LIBS) : [];
  const ofThisVersion = built.filter((name) => name.startsWith(`floodlamps-${treeProperties().mod_version}+`));
  ofThisVersion.filter((name) => !expected.has(name)).forEach((name) => fault(name, "belongs to no node"));
  console.log(failures.length === 0
    ? `Every jar holds up: ${every.length} nodes.`
    : `${failures.length} faults:\n  ${failures.join("\n  ")}`);
  return failures.length === 0 ? 0 : 1;
}

process.exit(main());
