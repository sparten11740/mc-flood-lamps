# Flood Lamps

A local prototype for lighting a yard, a quarry or a large interior. Choose a rectangular LED panel or a round searchlight. Both lamps tilt in their brackets and have dyeable lenses. A lever or other redstone source switches it on.

## Try a lamp

Install Flood Lamps on the server and each client, plus Fabric API on Fabric. CurseForge releases require **Luminel** for directional lighting. For manual testing, add the matching **Luminel 1.4.1** jar on the client. Dedicated servers can run without it. Find **Flood Lamp** and **Round Flood Lamp** in Functional Blocks. There is no survival recipe yet.

```mcfunction
/give @s floodlamps:flood_lamp
/give @s floodlamps:round_flood_lamp
```

1. Place it on a wall, floor or ceiling. It points out from the clicked face.
2. Power it with redstone. The lens glows while the housing stays shaded. Try a white wall 8–12 blocks away at night.
3. Use an empty hand to cycle between straight and the two 45° tilts. Use dye to recolor the lens and spot. White dye restores the warm white.

These controls are provisional. Floor and ceiling mounts tilt north and south. A new color costs one dye in survival.

With Luminel’s built-in renderer, one soft-edged spot lights surfaces up to 32 blocks away. Solid obstructions cast shadows. Shader packs can change the effect or omit shadows. Without the renderer, the powered fixture still emits ordinary level-8 block light. Only that local game light can affect light-dependent spawning. The projected area gives no spawn protection. There is no visible cone in air. The lens glow uses the full brightness of the texture. A halo depends on the renderer. Older Fabric clients without a Fabric rendering backend still show the powered texture at ordinary brightness.

Projected patterns are deferred. The [mask proposal](docs/luminel-mask.md) documents a possible future integration.

See [local verification](docs/verification.md) and [contributing and playtesting](CONTRIBUTING.md).
