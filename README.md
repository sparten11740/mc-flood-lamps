# Flood Lamps

Mount a flood lamp on a wall, floor or ceiling and power it with redstone.
With [Luminel 1.6](https://github.com/sparten11740/mc-luminel) and shadows enabled, a focused beam reaches up to 96 blocks.

![A round flood lamp casts a cyan beam across a courtyard and projects a star onto the wall](docs/images/volumetric-lighting.jpg)

For **volumetric lighting**, turn on **Light Beams** in Luminel and view the lamp from the side.
Shader packs disable this effect. Projected light won't stop mobs from spawning.

## Crafting

Pick up a **redstone lamp** to unlock both recipes. Each uses 3 glass panes, 3 iron ingots and 1 redstone lamp.

<img src="docs/images/flood-lamp.png" width="352" alt="Flood Lamp. Three panes across the top, iron on either side of the lamp and one ingot below it.">
<img src="docs/images/round-flood-lamp.png" width="352" alt="Round Flood Lamp. Panes above and on either side of the lamp, three iron ingots across the bottom.">

## Controls

- **Right-click** with an empty hand to enter Aim Mode. Move the mouse to aim and scroll to change the beam width.
- **Right-click again** to open Masks. Hover to preview a bat, star or heart. Left-click to select a shape or **None** to clear it.
- Press **Esc** or **Sneak** (default **Left Shift**) to leave Masks. In Aim Mode, either key saves and exits.
- **Right-click with dye** to change the color. White dye restores the original light.

## Installation

Install Flood Lamps on the server and each client. Clients need Luminel 1.6 for volumetric lighting and masks.
Fabric also requires Fabric API.

[ComputerCraft and Blockpilot](docs/scripting.md) · [Contributing](CONTRIBUTING.md) · [Apache 2.0](LICENSE-APACHE) or [MIT](LICENSE-MIT)
