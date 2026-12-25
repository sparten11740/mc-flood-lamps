# Contributing

Use Node 24 and the Gradle wrapper, which needs a JDK to start. Stonecutter checks in the 1.21.1 NeoForge view. Keep the loader entry points and event wiring in `platform/`, Minecraft API differences in `mc/`, and rendering in `client/`. Forge and NeoForge share deferred registration. Server code must load without Luminel.

- `./gradlew build` runs unit tests and headless fixture tests across all 15 targets. Jars land in `build/libs/`.
- `node tools/generate_resources.mjs` generates the fixture, lenses, icon, translations, four data formats and empty test structures.
- `node --test tools/*.test.mjs` checks the tooling. `node tools/audit.mjs` checks the jars and their metadata.
- `node tools/boot.mjs` starts the packaged jars on all 20 dedicated server combinations. It downloads server files and writes `eula=true` to the isolated test servers. Run it only if you accept the Minecraft EULA.
- Gradle activates the Git hooks. They lint staged code and commit messages and run `node tools/gate.mjs` on push.

## Architecture

Keep `Aim`, `Optics`, `LampEffect` and the shared constants free of Minecraft, loader and renderer types. Angles in `Aim` are degrees. Width spans the whole outer cone. `Optics` derives strength from width, including scripted changes. `client/Beam` converts width to half-angles and keeps one level-bound, ten-tick lease. Keep client-tick renewal independent of the immediate updates for a local preview. Check the API version before loading `client/AirBeam`, `client/FarSpot`, `client/SpotStencil` or `client/LensFace`. Beam visibility in air, long reach and mask support are independent.

The fixtures share a pivot, lens plane and palette. The generated multipart definition has three parts. The world holds the base (0). The client renderer rotates the head (1) and glass (2) about the pivot, applying full brightness only to powered glass. The legacy tilt state supplies the starting angle for lamps without a saved orientation.

`mc/FloodLampBlock` opens a local preview on empty-hand interaction. The same interaction on the server authorizes a single edit of that block entity. Escape or the bound Sneak key in the picker restores the selection from before the hover. Either key in Aim Mode sends one update if the player changed the aim, beam width or mask. Interrupted edits send nothing. `mc/AimMessage` checks reach, permission, bounds, original settings, expiry and lamp identity. `mc/AimStorage` shares saved data with chunk loads and block entity updates. While waiting for the server, the local lamp holds the submitted pose for up to 40 client ticks. Only the server can change the stored pose.

Keep loader-specific packet and renderer registration in `platform/`, version-specific input and drawing in `mc/client/`, and camera and interaction logic in `client/`.

Use Conventional Commits and keep each change focused. Include tests and regenerated resources with the behavior they cover.

## Client review

Compile against the Luminel **1.6.0** API and use the matching test kit from Maven Central. Keep both out of distribution jars. The optional runtime minimum is independent of the compile version. Test the matching 1.6.0 client mod, repeat with 1.4.1 for compatibility and run once without Luminel. Install the same Flood Lamps build on client and server because the mask picker extends the aim packet.

The client entry point checks for Luminel and installs the effect factory. The block state holds facing, physical dye and effective power. The block entity synchronizes confirmed angles, script power and the optional tint.

Both [scripting adapters](docs/scripting.md) compile against external jars. Keep the two loader checks independent. Only the peripheral adapter imports the Lua API, and only the client command adapter imports the Blockpilot API. Keep both out of distribution jars. Test an attached computer on each lamp shape, then test the client commands with and without a computer installed. Check that the ordinary headless fixture passes with neither adapter active.

On the shared workstation, always run through the GPU queue. The harness writes `soundCategory_master:0.0` to the node's `run/options.txt` before launch. Set `GPU_QUEUE_LABEL` to the workstation’s assigned queue label and `LUMINEL_JARS` to the directory holding the runtime jars.

Test with a matching client jar, then check both fallbacks.

```sh
../luminel/build/transparency/turn.sh "${GPU_QUEUE_LABEL:?Set the assigned queue label}" node tools/playtest.mjs --node 26.4.1-fabric \
  --mods "$LUMINEL_JARS/luminel-1.6.0+26.4.1-fabric.jar"
../luminel/build/transparency/turn.sh "${GPU_QUEUE_LABEL:?Set the assigned queue label}" node tools/playtest.mjs --node 26.4.1-fabric \
  --mods "$LUMINEL_JARS/luminel-1.4.1+26.4.1-fabric.jar"
../luminel/build/transparency/turn.sh "${GPU_QUEUE_LABEL:?Set the assigned queue label}" node tools/playtest.mjs --node 26.4.1-fabric
```

The harness uses Blockpilot in a fresh flat world. It checks local block light and, with Luminel, `/luminel owners`. Look at the screenshots for the cyan panel, red round lamp, overlap, pillar shadow and shaded housings. Repeat on older loaders and check for model warnings. One powered lamp should have one placed and drawn light after shadows settle. Look at the lit surface with the source behind you. Switch off, remove the lamp and leave the chunk. After returning, only powered fixtures should reappear.

Check the Survival recipe book by collecting a redstone lamp and crafting each shape. The headless tests assemble both grids using the server's recipe manager. Keep the four formats in `tools/lamp_recipes.mjs` in sync with generated data.

Test both fixtures with the HUD visible and hidden. Check that the player's hands stay out of Aim Mode and that the previous HUD state returns on save and interruption. Aim across a near edge and a distant wall. The viewpoint should stay at the lens and the beam should track the reticle between ticks. Hold Sneak while backing out of the picker to verify that repeat events never save. Test a remapped key and the default binding.

Look at the lamp from the side in darkness with Light Beams enabled. Disable that setting and confirm the surface lighting, lens and mask remain. Repeat with a lever and check that switching off removes both the beam and lit patch.

For long reach, place a white wall 48 blocks from a powered lamp. Check `/luminel lights` at 110°, 84°, 64° and 12°. The center should brighten as you narrow the beam. At 72 blocks a narrow beam should still reach the wall. Place a solid pillar between the lens and the wall, then walk past it to check its shadow. Switch off and check for residual light. Repeat with the older renderer to check the 32-block limit.

For multiplayer, use a separate muted client on another machine and a server with Flood Lamps and no Luminel. Join after placement and verify the same settings on both clients. Preview pan, tilt and beam width. Verify that only the editor sees the preview. On a compatible client, right-click to open Masks. Hover a tile and press Escape to return to aiming without changing the selection. Reopen, select a pattern with a left-click and check that other players still see the saved lamp. Escape from Aim Mode should restore the player camera and update both clients. Reopen and check the saved angles. Interrupt another edit by switching windows and check that the lamp retains the last saved aim.

Change dye from each side. Rejoin without Luminel on one client to compare the fallback. Change dimensions and check for stale lights. Verify a pillar blocks the beam, that a plain spot still works with a different supported renderer and that counts remain stable while fixtures overlap.

## Release workflow

Every CurseForge upload declares `luminel:required`. Fabric uploads also require Fabric API. Keep the loader dependency optional and client-only so dedicated servers can start without the renderer. The local block light remains available to clients without an active renderer.

The manual build runs the checks and dedicated server boots. A matching version tag builds the release described in [CHANGELOG.md](CHANGELOG.md). Alphas stay on GitHub. Non-alpha releases target CurseForge and optionally Modrinth for the two 26.1.x jars. Configure the `release` environment with `CURSEFORGE_PROJECT_ID` and `CURSEFORGE_TOKEN` before a non-alpha release. To enable the Modrinth uploads add `MODRINTH_PROJECT_ID` and `MODRINTH_TOKEN`. Project IDs are variables and tokens are secrets.

## Supported versions

| Minecraft | Jars | Java | Minimum Luminel for the beam |
| --- | --- | --- | --- |
| 1.20.1 | Fabric, Forge (also NeoForge 47.1) | 17 | 1.2.2 |
| 1.21.1, 1.21.11 | Fabric, NeoForge | 21 | 1.0.0 |
| 26.1, 26.1.1, 26.1.2 | One 26.1.2 jar per loader for Fabric and NeoForge | 25 | 1.2.5 |
| 26.2, 26.3 | Fabric, NeoForge | 25 | 1.0.0 |
| 26.4 | Fabric, NeoForge | 25 | 1.2.6 |
| 26.4.1 | Fabric | 25 | 1.2.6 |
