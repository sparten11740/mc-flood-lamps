# Flood Lamps

A local prototype for lighting a yard, a quarry or a large interior. Choose a rectangular LED panel or a round searchlight. Both lamps tilt in their brackets and have dyeable lenses. Switch a lamp on with a lever or another redstone source.

## Try a lamp

Install Flood Lamps on the server and each client, plus Fabric API on Fabric. CurseForge releases require **Luminel** for directional lighting. For manual testing, add the matching **Luminel 1.6.0** jar on the client. Dedicated servers can run without it. In Creative, find both lamps in **Functional Blocks**.

```mcfunction
/give @s floodlamps:flood_lamp
/give @s floodlamps:round_flood_lamp
```

## Craft a lamp

Pick up a **redstone lamp** to unlock both recipes. On a crafting table, combine three glass panes (G), one redstone lamp (L) and three iron ingots (I). Leave the dots empty. Each recipe makes one fixture.

```text
Flood Lamp     Round Flood Lamp
 G G G              . G .
 I L I              G L G
 . I .              I I I
```

## Place and aim

1. Place the lamp on a wall, floor or ceiling. It points out from the clicked face.
2. Power it with redstone. The lens glows while the housing stays shaded. Try a white wall 8–12 blocks away at night.
3. Right-click with an empty hand to enter **Aim Mode**. Move the mouse to pan and tilt. Scroll forward to narrow the beam or back to widen it. The wheel indicator and light circle show the direction and width.
4. Press **Esc** or your **Sneak** key (default **Left Shift**) to save and return to your player. The lamp keeps its direction and beam width automatically. If you lose window focus, move out of reach or another player changes the aim first, the interrupted edit is discarded.
5. Right-click with dye to recolor the lens and spot. White dye restores the warm white. A new color costs one dye in survival.

The beam starts at 84° across and adjusts from 12° to 110°. Wall mounts pan and tilt up to 78° each way. Floor and ceiling mounts can swivel all the way around. Only the player aiming sees the preview. Everyone sees the new settings when the player saves.

The camera stays at the lens while you aim. Your hands and ordinary HUD return to their previous state when you leave. Stand to one side when you start aiming so your character leaves the target in view.

## Focus the beam

To see the beam in the air, enable **Light Beams** in Luminel 1.6 and stand to one side of the lamp at night. Looking along the beam from the lens shows mainly the lit surface. When using a shader pack, the airborne effect is unavailable.

Scroll forward to concentrate the light on a distant target. Scroll back to cover more ground nearby. Brightness changes continuously, even after the beam reaches its maximum distance. Masks shrink and grow with the beam.

| Beam width | Approximate reach with Luminel 1.6 and shadows |
| --- | --- |
| 12° to 64° | 96 blocks |
| 84° (default) | 77.7 blocks |
| 110° | 64.4 blocks |

Light fades to zero at the listed distance. Aim well inside that limit for a bright spot. Solid obstructions cast shadows. Each lamp uses one spotlight. Several wide beams can exhaust the renderer’s shadow budget. If a lamp stays dark, try narrowing the beams or using fewer lights.

Older Luminel versions, shader packs and clients with shadows disabled keep the 32-block range where supported. Without a renderer, the powered fixture still emits ordinary level-8 block light. Only that local game light can affect light-dependent spawning. The projected area gives no spawn protection. The powered lens draws at full brightness. A halo depends on the renderer.

[Script either lamp](docs/scripting.md) with an attached CC computer or with Blockpilot in a local cheats-enabled world. Both integrations are optional. A single update can change pan, tilt, aperture, color and power.

## Try a mask

Both lamp shapes support masks. On the client, use a matching Luminel 1.6 build with mask and lens drawing support. Power the lamp to see your changes.

1. In **Aim Mode**, look for the mouse icon with the right button highlighted. Right-click to open **Masks**.
2. Hover over **Bat**, **Star** or **Heart** to preview the pattern in your lamp’s color. **None** restores a plain beam. The mouse wheel and aim stay fixed while you browse.
3. Left-click to select and return to aiming, or press **Esc** or **Sneak** for **Back** to discard the hover. The glowing lens shows a sharp silhouette and the projection has soft edges.
4. In Aim Mode, press **Esc** or **Sneak** for **Done**. This saves the selected mask, aim and width together.

Clients without the required rendering support hide the Masks hint and preserve the saved choice when aiming. Older Luminel clients show an ordinary spot. Without a renderer, the fixture keeps its local block light.

See [local verification](docs/verification.md) and [contributing and playtesting](CONTRIBUTING.md).
