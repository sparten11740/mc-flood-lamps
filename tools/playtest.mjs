#!/usr/bin/env node
// Run inside the shared GPU queue. Use an isolated, muted dev client and a fresh disposable world.
import assert from "node:assert/strict";
import { spawn, spawnSync } from "node:child_process";
import { existsSync, mkdirSync, readFileSync, writeFileSync } from "node:fs";
import { join, resolve } from "node:path";
import { setTimeout as sleep } from "node:timers/promises";
import { parseArgs } from "node:util";
import { floodLampCounts } from "./owners.mjs";
import {
  checkedIn, LOADED_ON, LOADER_NAMES, loaderOf, nodeDir, nodes, ROOT,
} from "./nodes.mjs";

const { values } = parseArgs({ options: {
  node: { type: "string", default: checkedIn() },
  "blockpilot-jar": { type: "string" },
  mods: { type: "string" },
} });
const node = values.node;
assert(nodes().includes(node), `Unknown node ${node}`);
const run = join(nodeDir(node), "run");
const launcher = join(run, "blockpilot/blockpilot");
const world = `floodlamps-test-${Date.now()}`;
const mods = values.mods?.split(",").map((file) => resolve(file)) ?? [];
const blockpilot = values["blockpilot-jar"];
for (const jar of [...mods, ...(blockpilot ? [blockpilot] : [])]) {
  assert(jar.endsWith(".jar") && existsSync(jar), `Missing jar ${jar}`);
}

// Inspect the jar itself so a renamed renderer still gets its owner checks in a mixed test.
const luminel = mods.some((file) => {
  const listing = spawnSync("unzip", ["-Z1", file, "dev/luminel/api/LuminelApi.class"]);
  assert(listing.status === 0 || listing.status === 11, `Could not inspect ${file}`);
  return listing.status === 0;
});

function ready() {
  return existsSync(launcher) && spawnSync(launcher, ["--json", "status"], { timeout: 5000 }).status === 0;
}

function play(script) {
  const result = spawnSync(launcher, ["--json", "--timeout", "120", script], { encoding: "utf8", timeout: 130000 });
  assert.equal(result.status, 0, `${script}\n${result.stderr}\n${result.stdout}`);
  const replies = JSON.parse(result.stdout).results;
  assert(replies.every((reply) => reply.ok !== false), result.stdout);
  return replies.at(-1);
}

function picture(label) {
  const shot = play("wait 15t; settle; screenshot 1280 hud=off");
  console.log(label, JSON.stringify(shot).match(/[^"]+\.png/)?.[0] ?? shot);
}

function checkLight(count) {
  const fixture = JSON.stringify(play("wait 35t; block 0,-55,0 light"));
  const value = Number(fixture.match(/block_light\W+(\d+)/)?.[1]);
  assert.equal(value, count ? 8 : 0, fixture);
  checkOwners(count);
}

function checkOwners(count) {
  if (!luminel) return;
  const since = play("messages limit=1").tick;
  play("cmd luminel owners; wait 5t");
  const messages = play(`messages since=${since}`);
  assert.deepEqual(floodLampCounts(messages.rows ?? []), [count, count], JSON.stringify(messages));
}

function scriptLamp() {
  const pos = "0,-55,0";
  play(`floodlamps:set ${pos} pan=14.5 tilt=-6 aperture=37 color=red power=true`);
  play(`wait floodlamps:get ${pos} until lit==true timeout=3s`);
  checkLight(1);
  play(`floodlamps:set ${pos} pan=0 tilt=0 aperture=84 color=default power=false`);
  play(`wait floodlamps:get ${pos} until lit==false timeout=3s`);
  checkLight(0);
}

function set(x, z, block) {
  play(`server setblock ${x} -55 ${z} ${block}; wait 5t`);
}

function lamp(x, color, id = "flood_lamp") {
  set(x, 0, `floodlamps:${id}[facing=south,color=${color}]`);
  set(x, -1, "redstone_block");
}

assert(!ready(), "Close the existing client for this node first");
mkdirSync(run, { recursive: true });
const file = join(run, "options.txt");
const options = existsSync(file) ? readFileSync(file, "utf8") : "";
const kept = options.split("\n").filter((line) => line && !line.startsWith("soundCategory_master:"));
writeFileSync(file, [...kept, "soundCategory_master:0.0", ""].join("\n"));
const args = [`:floodlamps:${node}:runClient`, "--console=plain", blockpilot
  ? `-Pfloodlamps.blockpilotJar=${resolve(blockpilot)}` : "-Pfloodlamps.blockpilot=1.10.0"];
if (mods.length) args.push(`-Pfloodlamps.runMods=${mods.join(",")}`);
const client = spawn("./gradlew", args, { cwd: ROOT, stdio: "inherit" });
const deadline = Date.now() + 600000;
try {
  while (!ready()) {
    assert(client.exitCode === null && client.signalCode === null, "Client exited during startup");
    assert(Date.now() < deadline, "Client startup timed out");
    await sleep(2000);
  }
  const log = readFileSync(join(run, "logs/latest.log"), "utf8");
  assert(log.includes(`${LOADED_ON} ${LOADER_NAMES[loaderOf(node)]}`));
  play(`create world ${world} flat peaceful; wait 40t`);
  play("?server time set midnight; server tp @p 0.5 -60 3.5 0 -12");
  play("server fill -12 -60 12 12 -46 12 white_concrete");
  lamp(0, "cyan");
  checkLight(1);
  picture("Cyan flood lamp, fixture behind player");
  set(0, -1, "air");
  checkLight(0);
  scriptLamp();
  set(0, -1, "redstone_block");
  lamp(4, "red", "round_flood_lamp");
  checkLight(2);
  picture("Overlap");
  play("server fill -1 -60 7 0 -51 7 stone");
  play("camera at 6,-54,5 look 0,-55,12 fov=65");
  picture("Pillar occlusion");
  play("camera at -5,-52,5 look 0,-55,0 fov=50");
  picture("Rectangular lamp on");
  play("camera at 3.5,-54.5,2 look 4.5,-54.5,0.5 fov=35");
  picture("Round lamp on");
  set(4, -1, "air");
  checkLight(1);
  picture("Round lamp off");
  set(4, -1, "redstone_block");
  checkLight(2);
  play("camera reset");
  set(4, 0, "air");
  checkLight(1);
  play("server tp @p 1024 -60 1024; wait 120t");
  checkOwners(0);
  play("server tp @p 0.5 -60 3.5 0 -12; wait 80t");
  checkLight(1);
  play("server execute as @p in minecraft:the_end run tp @s 20.5 200 20.5; wait 80t");
  checkOwners(0);
  play("server execute as @p in minecraft:overworld run tp @s 0.5 -60 3.5 0 -12; wait 80t");
  checkLight(1);
  set(0, 0, "air");
  checkLight(0);
  play(`leave; delete world ${world}`);
  console.log(`Passed ${node} with${luminel ? "" : "out"} Luminel`);
} finally {
  if (ready()) spawnSync(launcher, ["quit"], { timeout: 15000 });
  else if (client.exitCode === null) client.kill();
}
