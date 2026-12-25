// Both styles use the same parts. The three panes form a strip or wrap around the light source.
const patterns = {
  flood_lamp: ["GGG", "ILI", " I "],
  round_flood_lamp: [" G ", "GLG", "III"],
};

/** Match the recipe and inventory predicate formats shipped with each game. */
export function crafting(format, id, result) {
  const pattern = patterns[id];
  if (!pattern) throw new Error(`Missing lamp recipe for ${id}`);
  const oldest = format === "1.20.1";
  const ingredient = (item) => oldest || format === "1.21.1" ? { item } : item;
  const lamp = "minecraft:redstone_lamp";
  const recipe = {
    type: "minecraft:crafting_shaped",
    category: "redstone",
    pattern,
    key: { G: ingredient("minecraft:glass_pane"), I: ingredient("minecraft:iron_ingot"), L: ingredient(lamp) },
    result: oldest ? { item: result } : { id: result, count: 1 },
  };
  const unlock = {
    parent: "minecraft:recipes/root",
    criteria: {
      has_lamp: {
        trigger: "minecraft:inventory_changed",
        conditions: { items: [{ items: oldest ? [lamp] : lamp }] },
      },
    },
    rewards: { recipes: [result] },
  };
  return { recipe, unlock };
}
