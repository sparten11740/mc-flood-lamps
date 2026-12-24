// Both fixtures pivot around the block center. The lens at z=4.5 sits 1/32 block behind the spot origin.
function box(from, to, texture, angle = 0) {
  const sides = ["north", "east", "south", "west", "up", "down"];
  const faces = Object.fromEntries(sides.map((side) => [side, { texture: "#" + texture, uv: [0, 0, 16, 16] }]));
  const rotation = { origin: [8, 8, 8], axis: "x", angle };
  return { from, to, ...(angle ? { rotation } : {}), faces };
}

// A short ball joint stays behind the pivot, leaving room for both axes to move.
export function mount() {
  return [box([3, 5, 15.875], [13, 11, 16], "frame"), box([7, 7, 9.75], [9, 9, 15.875], "metal"),
    box([6.125, 6.125, 8.25], [9.875, 9.875, 10.85], "brass")];
}

function pivots() {
  return [box([1.2, 7, 7], [2, 9, 9], "brass"), box([14, 7, 7], [14.8, 9, 9], "brass")];
}

function panel(angle) {
  const parts = [box([2, 3.5, 5], [14, 12.5, 10], "frame", angle),
    box([2.5, 4, 4.65], [13.5, 12, 5], "metal", angle)];
  for (let x = 3; x < 14; x += 2) parts.push(box([x, 4, 10], [x + .75, 12, 11], "metal", angle));
  return parts;
}

/** Adjacent horizontal chords sample a single reflector. No transparency or overlapping front faces. */
function disk(radius, front, back, texture, angle) {
  const bands = [[3, 0, 1], [5, 1, 2], [6, 2, 3], [7, 3, 5], [8, 5, 11],
    [7, 11, 13], [6, 13, 14], [5, 14, 15], [3, 15, 16]];
  const position = (pixel) => 8 + (pixel - 8) * radius / 8;
  return bands.map(([width, top, bottom]) => {
    const from = [position(8 - width), position(16 - bottom), front];
    const to = [position(8 + width), position(16 - top), back];
    const slice = box(from, to, texture, angle);
    slice.faces.north.uv = [8 - width, top, 8 + width, bottom];
    slice.faces.south.uv = [8 - width, top, 8 + width, bottom];
    if (bottom < 8) delete slice.faces.down;
    if (top > 8) delete slice.faces.up;
    return slice;
  });
}

function drum(angle) {
  const parts = [...disk(6, 5.3, 10, "frame", angle), ...disk(6, 4.65, 5.3, "metal", angle)];
  for (const x of [4, 6, 8, 10, 12]) {
    const height = Math.abs(x - 8) === 4 ? 3 : 4;
    parts.push(box([x - .5, 8 - height, 10], [x + .5, 8 + height, 10.75], "metal", angle));
  }
  return parts;
}

export const fixtures = [
  {
    id: "flood_lamp", prefix: "", en_us: "Flood Lamp", de_de: "Flutlicht",
    housing: (angle) => [...pivots(), ...panel(angle)],
    lens: (angle) => [box([3, 4.5, 4.5], [13, 11.5, 4.65], "lens", angle)],
  },
  {
    id: "round_flood_lamp", prefix: "round_", en_us: "Round Flood Lamp", de_de: "Rundes Flutlicht",
    housing: (angle) => [...pivots(), ...drum(angle)],
    lens: (angle) => disk(5, 4.5, 4.65, "lens", angle),
  },
];
