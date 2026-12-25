# Contributing

Use Node 24 and the Gradle wrapper, which needs a JDK to start. Stonecutter checks in the 1.21.1 NeoForge view. Keep the loader entry points and event wiring in `platform/`, Minecraft API differences in `mc/`, and rendering in `client/`. Forge and NeoForge share deferred registration. Server code must load without Luminel.

- `./gradlew build` runs unit tests and headless fixture tests across all 15 targets. Jars land in `build/libs/`.
- `node tools/generate_resources.mjs` generates the fixture, lenses, icon, translations, four data formats and empty test structures.
- `node --test tools/*.test.mjs` checks the tooling. `node tools/audit.mjs` checks the jars and their metadata.
- `node tools/boot.mjs` starts the packaged jars on all 20 dedicated server combinations. It downloads server files and writes `eula=true` to the isolated test servers. Run it only if you accept the Minecraft EULA.
- Gradle activates the Git hooks. They lint staged code and commit messages and run `node tools/gate.mjs` on push.

## Architecture

Keep `Aim`, `Optics`, `LampEffect` and the shared constants free of Minecraft, loader and renderer types. Angles in `Aim` are degrees. Width spans the whole outer cone. `client/Beam` converts width to half-angles and keeps one level-bound, ten-tick lease. The preview isolates Luminel 1.6 calls in `client/SpotStencil` and `client/LensFace`. Check the API version before loading those classes, then check the active renderer’s capabilities before offering masks.

The fixtures share a pivot, lens plane and palette. The generated multipart definition has three parts. The world holds the base (0). The client renderer rotates the head (1) and glass (2) about the pivot, applying full brightness only to powered glass. The legacy tilt state supplies the starting angle for lamps without a saved orientation.

`mc/FloodLampBlock` opens a local preview on empty-hand interaction. The same interaction on the server authorizes a single edit of that block entity. Escape in the picker restores the selection from before the hover. Escape in Aim Mode sends one update if the player changed the aim, beam width or mask. Interrupted edits send nothing. `mc/AimMessage` checks reach, permission, bounds, original settings, expiry and lamp identity. `mc/AimStorage` shares saved data with chunk loads and block entity updates. While waiting for the server, the local lamp holds the submitted pose for up to 40 client ticks. Only the server can change the stored pose.

Keep loader-specific packet and renderer registration in `platform/`, version-specific input and drawing in `mc/client/`, and camera and interaction logic in `client/`.

Use Conventional Commits and keep each change focused. Include tests and regenerated resources with the behavior they cover.

## Client review

On `main`, use the real **1.4.1** mod jar for the matching loader and game. The compile-only API and test kit on that branch remain at 1.0.0.

The **local mask preview** on `feature/mask-picker` compiles against the 1.6.0 API. Supply a local API jar when building before publication. Keep the 1.0.0 test kit for compatibility checks. Never bundle either library.

```sh
./gradlew build -Pfloodlamps.maskApi=/absolute/path/to/luminel-api-1.6.0.jar
```

Pair the preview with a matching 1.6 client mod for the picker. Repeat with 1.4.1 for fallback behavior. Keep the preview jars separate from `main` and install the same branch on both ends. The aim packet changed even though the two builds have the same mod version. Keep this branch local.

The client entry point checks for Luminel and installs the effect factory. The block state holds facing, physical dye and effective power. The block entity synchronizes confirmed angles, script power and the optional tint.

Both [scripting adapters](docs/scripting.md) compile against external jars. Keep the two loader checks independent. Only the peripheral adapter imports the Lua API, and only the client command adapter imports the Blockpilot API. Keep both out of distribution jars. Test an attached computer on each lamp shape, then test the client commands with and without a computer installed. Check that the ordinary headless fixture passes with neither adapter active.

On the shared workstation, always run through the GPU queue. The harness writes `soundCategory_master:0.0` to the node's `run/options.txt` before launch. Set `GPU_QUEUE_LABEL` to the workstation’s assigned queue label and `LUMINEL_JARS` to the directory holding the runtime jars.

The playtest harness starts a fresh Gradle process. When using the local preview API, pass the path again in the same shell before running the harness.

```sh
export GRADLE_OPTS="${GRADLE_OPTS:-} '-Dorg.gradle.project.floodlamps.maskApi=/absolute/path/to/luminel-api-1.6.0.jar'"
```

For the preview, first run with the matching 1.6 client jar. Then check both fallbacks below.

```sh
../luminel/build/transparency/turn.sh "${GPU_QUEUE_LABEL:?Set the assigned queue label}" node tools/playtest.mjs --node 26.4.1-fabric \
  --mods "$LUMINEL_JARS/luminel-1.4.1+26.4.1-fabric.jar"
../luminel/build/transparency/turn.sh "${GPU_QUEUE_LABEL:?Set the assigned queue label}" node tools/playtest.mjs --node 26.4.1-fabric
```

The harness uses Blockpilot in a fresh flat world. It checks local block light and, with Luminel, `/luminel owners`. Look at the screenshots for the cyan panel, red round lamp, overlap, pillar shadow and shaded housings. Repeat on older loaders and check for model warnings. One powered lamp should have one placed and drawn light after shadows settle. Look at the lit surface with the source behind you. Switch off, remove the lamp and leave the chunk. After returning, only powered fixtures should reappear.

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
