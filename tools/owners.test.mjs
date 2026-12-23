import assert from "node:assert/strict";
import { test } from "node:test";
import { floodLampCounts } from "./owners.mjs";

test("distinguish missing reports from an empty registry or expired lights", () => {
  assert.equal(floodLampCounts([]), null);
  assert.equal(floodLampCounts([{ text: "other: 1 placed, 1 drawn" }]), null);
  assert.deepEqual(floodLampCounts([{ text: "No owner has lights placed" }]), [0, 0]);
  assert.deepEqual(floodLampCounts([{ text: "floodlamps: 0 placed, 0 drawn, 2 leased out" }]), [0, 0]);
});

test("read both integers from the fixture's own row", () => {
  assert.deepEqual(floodLampCounts([{ text: "other: 1 placed, 1 drawn" },
    { text: "floodlamps: 11 placed, 10 drawn, 1 waiting for shadows" }]), [11, 10]);
});
