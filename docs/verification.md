# Local verification · 25 December 2026

The review build is `0.1.0-alpha.1`. The controls are provisional. This is a local engineering check. No publishing or release workflow ran.

## Survival crafting and Aim Mode · 25 December

Both recipe grids were assembled through the game's recipe manager on 19 server configurations. The 15 jars passed the metadata and contents audit, including each recipe and its recipe-book unlock. Each of four classpaths per target passed 20 unit tests, totaling 1,200 results. All 49 tooling tests passed. Regenerating the resources left the checkout clean. The full 1.6.0 registry checks and the compatibility checks for the earlier local 1.6 build passed on all 15 targets.

These local checks used Stonecutter's source transformer, the matching cached Minecraft development classpaths and Java 17, 21 or 25. An isolated build harness compiled, remapped and packaged the jars. The Gradle release workflow was not run.

A muted 1.21.1 NeoForge 21.1.248 client with Luminel 1.6.0 on NVIDIA OpenGL unlocked both recipes by picking up a redstone lamp in Survival. Both crafting-table layouts yielded one matching item and consumed the seven ingredients. A lever switched the round lamp and the panel. Cyan dye changed the light, and the saved star matched on the client and integrated server at 0° pan, 15° tilt and 42° width.

The first motion probe compared the mathematical spotlight vector with Minecraft's lookup-table approximation of the camera direction. At 0.25° pan and 0.125° tilt, the approximation alone reproduced the measured difference of 0.0000874554 in vector length. That run stopped at the first comparison. The revised probe derives the reference axis from the actual camera yaw and pitch and checks the rendered camera on the following frame.

A second muted run on the Mac used the same game, loader and Luminel versions. All 24 checks passed. Over 32 consecutive frames spanning 12 game ticks, the maximum difference between the aim and spotlight unit vectors was 3.0 × 10⁻¹⁶. The maximum difference between the expected and rendered camera directions was 2.4 × 10⁻⁷. The driver called the input handlers directly. This checks frame timing and direction. Physical mouse feel still needs a hands-on check.

The panel hid the player's hand in Aim Mode and in the mask picker. Holding Shift backed out of the picker once. A fresh press saved one edit at 8° pan, 4° tilt and 24° width with no mask. The client and integrated server agreed, and the camera and hand returned. Esc on the round lamp restored the player's previously hidden HUD. Side views showed the beam disappear and return with the Light Beams setting while the wall stayed lit.

## Beam focus and reach · 25 December

Local `main` includes the mask picker. The API and test kit are now 1.6.0. The optional runtime minimum in each loader’s metadata stayed unchanged. All 15 runtime jars used for the long-range checks matched the checksums accompanying Luminel’s 1.6.0 tag at `b7b2c2b5`.

The isolated toolchain below built and audited all 15 jars. Nineteen JVM tests per target passed against each of four classpaths, for 1,140 results. The 1.0.0 API and 1.4.1 mod used the 1.0.0 test kit. The 1.6.0 API and 1.6.0 mod used the matching kit. All 45 tooling tests and all 19 headless configurations passed. A separate check on all 15 targets with an early local 1.6 binary missing `farReach` preserved the mask and 32-block beam.

A separate probe paired every packaged jar with the matching 1.6.0 mod and exercised the real light registry without the test kit. A simulated camera saw a single cyan lamp, first plain and then masked. All 15 pairs reported the same distances and strengths. The strength column is Luminel’s `countsAs` setting. It scales that single light’s contribution before surface shading.

| Full beam width | Effective reach in blocks | Strength |
| --- | --- | --- |
| 110° | 64.388 | 3.224 |
| 84° | 77.736 | 5.000 |
| 64° | 96 | 6.898 |
| 32° | 96 | 10.898 |
| 12° | 96 | 14.000 |

Disabling shadows reduced the range to 32 blocks while keeping the mask. Disabling only masks left the narrow spot at 96. Simulating a shader pack reduced the range to 32. Restoring the original renderer settings brought back the masked 96-block beam. Clearing the lamp left no light.

### In-game focus check

The muted Minecraft 1.21.1 client on NeoForge 21.1.248 used Luminel 1.6.0 with its built-in renderer. The disposable driver called the normal Aim Mode input handlers and saved 2880 × 1800 screenshots. A round lamp faced a white concrete wall 48 blocks away at night. Turning the wheel changed the full width from 110° through 84°, 64° and 32° to 12°. The live reach readings matched the registry table. A bat projected at 12° also reported its mask shown.

The mean screen brightness in a ring just outside the reticle rose through 55.5, 71.3, 109.9, 143.8 and 170.4 on a 0–255 scale. The ring spanned 2.1–2.8% of the image height from its center. The measurement used the displayed RGB values weighted by 0.2126, 0.7152 and 0.0722. These are screenshot comparisons for the same scene.

At 72 blocks the focused lamp still lit the wall while the widest beam stopped short. Looking at the wall with the lamp behind the player, a stone pillar between the lamp and player cast a stripe of shadow. Removing it restored a byte-identical frame. Of 16 captures, 15 showed one light drawn and zero refused. Removing power left zero lights. At 12 blocks, the cyan panel had a bright, pale center and a cyan rim at minimum width. Both lamp shapes saved the 12° setting on the client and integrated server.

With Luminel 1.4.1 on the same client, the round lamp reported a 32-block reach and left the 48-block wall at the same ambient reading of 51.5 at all three tested widths. The first panel setup reused an existing redstone block, so the command produced no neighbor update and the lamp stayed off. A fresh run cycled the power and verified the panel was lit before measuring. At 12 blocks, narrowing the cyan beam from 84° to 12° raised the reading from 171.5 to 208.5. Both lamp shapes saved the final width and restored the player camera. The mask picker stayed hidden.

## Mask picker preview · 25 December

These checks ran on `feature/mask-picker` before it merged into `main`. The selection is part of the saved lamp and the aim packet. Install the same Flood Lamps build on both ends.

All 15 preview jars passed the audit using the isolated toolchain below. Sixteen JVM tests per target ran with each of the 1.0.0 API, 1.4.1 mod and local 1.6.0 RC2 mod on the classpath, for 720 results with the test kit. All 44 tooling tests passed. All 19 headless configurations passed without the renderer or scripting mods. The final layout and reticle changes affected only the client and layout tests.

The muted Minecraft 1.21.1 client used NeoForge 21.1.248 and a round wall lamp. A disposable driver called the screen input handlers, counted outgoing edits and read back the lamp from the integrated server.

- With Luminel 1.6 RC2, hovering over Bat, Star and Heart changed the projected shape locally. Moving to a gap restored the prior choice. The picker ignored wheel input and a click before the first hover. Holding Escape through a repeat returned to aiming without saving.
- Selecting Bat sent nothing until Escape left Aim Mode. The lamp saved Bat at 84° width, retained it at 8.5° pan, −3.25° tilt and 54° width, then cleared it with None. Each edit sent once and matched on both sides. The powered lens showed a crisp bat and the projected edges were soft.
- With Luminel 1.4.1, the HUD omitted Masks and right-click left the player in Aim Mode. One edit saved 7.5° pan, −4° tilt and 76° width on both sides.

The first picker covered the tips of the taller shapes at 2880 × 1800. After moving the hints to either side, all three silhouettes cleared the menu and the reticle stayed visible against the light and the bat. In the ten final RC2 captures the renderer drew one lamp with zero refused. All six captures with a mask reported it shown.

These runs cover the integrated server and scripted input. Physical mouse handling, other clients and remote multiplayer still need playtesting.

## Optional scripting · 25 December

All 15 targets compiled and passed the jar audit with the isolated toolchain below. The audit checks both optional metadata declarations and rejects bundled dependencies. The 19 headless configurations passed without either scripting mod or the renderer. The fixture checks include partial updates, invalid requests, conflicting manual edits, pending aim during tint changes, physical dye, script power alongside redstone, saved data, copied lamps and removal.

Eleven JVM tests per target passed against each of the two lighting classpaths, for 330 results. The 44 tooling tests passed. The command registration test checks that both commands run on the integrated server thread. A separate check with Blockpilot 1.12.0 parsed absolute and relative positions, rejected an invalid power option and confirmed that play-only mode refuses both commands even with the namespace allowed.

In each development server below, two computers ran Lua programs against the rectangular and round lamps. All 24 programs found their peripherals, changed and read settings, rejected invalid edits without partial writes, released power and restored the physical dye. These tests used no lighting runtime or command adapter.

| Minecraft | Loader and CC version |
| --- | --- |
| 1.20.1 | Fabric and Forge 1.121.0 |
| 1.21.1 | Fabric 1.121.0 with Fabric API 0.116.19, NeoForge 1.120.2 |
| 1.21.11 | Fabric and NeoForge 1.117.1 |
| 26.1.2 | Fabric and NeoForge 1.120.0 |
| 26.2 | Fabric and NeoForge 1.120.2 |
| 26.3 | Fabric and NeoForge 1.121.0 |

On Minecraft 1.21.1 the tested CC build for Fabric requires Fabric API 0.116.12 or newer. The first run with 0.116.7 stopped during dependency resolution. The successful run used 0.116.19 with extra heap for development remapping. The newer NeoForge test worlds needed the startup script in the server's actual world directory.

### Live handoff

The muted 1.21.1 NeoForge client ran CC 1.120.2, Blockpilot 1.12.0 and Luminel 1.4.1 together. Lua set the round lamp to blue with 21.5° pan, 7.25° tilt and 39.25° aperture. The command-line query returned the same values. A single command changed the beam to cyan at 12.5°, −6.25° and 43.5°. A query using a relative position confirmed that an invalid 130° edit had changed neither the pan nor the power. A distant unloaded target returned `no_lamp`.

Changing only pan, aperture and color moved and narrowed the spot while keeping the tilt. Releasing script power restored redstone control. Clearing the filter exposed the original white dye. The client matched the server, with one drawn light and zero refused in all five lit captures. Removing redstone left no light in the sixth capture. This integrated-server check does not cover a remote multiplayer client.

## Automatic saving · 25 December

The 15 local jars passed the audit, 240 JVM checks and 44 tooling tests. All 19 headless configurations passed, including checks that a submitted pose stays visible without changing saved data and that an authoritative update or removal clears it. After fixing mouse centering on odd window sizes, all targets rebuilt with the same headless classes. Only the client input adapter changed.

The muted Minecraft 1.21.1 client used NeoForge 21.1.248 and Luminel 1.4.1. The disposable test driver called the game input handlers and counted outgoing aim requests. It delayed one request and dropped another before transport.

- Right-click during aiming left the controls open and sent nothing. Escape sent one edit and restored the player camera. The round wall lamp held its new pose through an 18-tick delay. The client and integrated server agreed on 16.75° pan, −6.5° tilt and 57.5° width after delivery.
- Reopening and leaving without changes sent nothing. An unrelated screen closure discarded its preview. A dropped request timed out while the lamp was off. The retained settings survived relighting and reopening.
- Losing window focus interrupted the first panel check. In a fresh focused run, the rectangular floor lamp saved 33.25° pan, 11.75° tilt and 51.5° width with one request. Reopening showed the same values. Removing the lamp during a subsequent edit restored the player camera without sending another request.
- Across the 11 captures from the two runs, the renderer reported one light drawn for each powered lamp and no lights when unpowered.

Physical mouse feel and two-player synchronization still need a separate playtest.

## Earlier Aim Mode controls · 24 December

All 15 targets compiled with the isolated toolchain below. All 15 jars passed the asset, class and metadata audit. The 44 tooling tests include separate mount, moving head and lens selection for both shapes and a geometric check for backplate clearance. Each target passed eight JVM tests against the published API and the same eight against its 1.4.1 runtime, for 240 results in total. The tests use the renderer test kit.

All 19 development GameTest launches passed with both fixtures and no lighting runtime. These include the 15 build targets and four additional runs using the same 26.1.2 classes on 26.1 and 26.1.1 with Fabric and NeoForge. The tests checked fractional angles, unsolicited, malformed, repeated and out-of-range edits, save and reload, preview isolation, dye, redstone and removal. The local Forge launcher initially inherited an unrelated mixin argument. Removing it from the test harness allowed the fixture to pass. The existing mapping warnings remained.

A separate check compared the model rotation with the beam direction and local up vector at 94,710 poses across all six mounts. At 32 blocks, the largest difference was less than 0.0001 block.

### In-game check on Minecraft 1.21.1

Two muted runs used NeoForge 21.1.248 and Luminel 1.4.1. A temporary client driver in a disposable flat world opened the controls through block interaction and called the input handlers. The final run captured 17 frames at 2880 × 1800 with the vanilla HUD hidden.

- On the round wall lamp, the 45° preview left the saved 84° beam unchanged. The Escape handler restored the player camera and original settings. Right-click confirmation saved 16.75° pan, −6.5° tilt and 57.5° width on the client and integrated server. The HUD rounds the width to 58°.
- A solid wall put the camera at the lens. With clearance behind the mount, the view included the back of the lamp. The player's character can appear in the beam.
- On the upward-facing rectangular lamp, the red end of the ceiling stripe stayed to the left as tilt crossed vertical at −7°, 0° and +7°. After turning the mount and widening the beam, the client and the saved server region both recorded 33.25° pan, 11.75° tilt and 51.5° width.
- All 16 powered captures reported one placed light, one drawn and none refused. Switching off cleared the owner list. Restoring power restored the direction and width. The mean absolute channel difference between the two lit wall views was 0.013 out of 255.

The full packaged server matrix, NeoForge 47.1 on 1.20.1, player-to-player synchronization and physical mouse behavior on each loader require separate playtests.

## Earlier build with both fixture shapes · 24 December

All 15 build targets compiled and passed the jar audit, including both item IDs, loot data, textures, parent models and the version-specific Fabric adapter. All 15 headless development GameTest runs passed without Luminel, with both fixtures exercised before the completion marker. Forge logged mapping errors in unrelated vanilla block transforms during the local development run. The same 75 unit checks passed against each of the 1.0.0 API and the matching 1.4.1 runtime with a simulated renderer. The 42 tooling tests cover all 1,152 state combinations, lens emission in four data formats and continuity of the round reflector.

These checks used the isolated build approach described below. The shared 26.1.2 jars were tested on 26.1.2 only for this change. The additional 26.1 and 26.1.1 runs and the registry checks below apply to the earlier rectangular build. The current powered textures and model geometry were previewed offline. In-game brightness, renderer compatibility and visual overlap still need a queued client.

## Earlier rectangular build · 23 December

| Minecraft | Java | Jar | Headless fixture test |
|---|---:|---|---|
| 1.20.1 | 17 | Fabric and Forge | Passed on both. NeoForge 47.1.106 compatibility is unverified. |
| 1.21.1 and 1.21.11 | 21 | Fabric and NeoForge for each version | All four passed |
| 26.1, 26.1.1 and 26.1.2 | 25 | One 26.1.2 jar per loader | All six passed on Fabric and NeoForge |
| 26.2, 26.3 and 26.4 | 25 | Fabric and NeoForge for each version | All six passed |
| 26.4.1 | 25 | Fabric | Passed |

All 15 targets compiled. All 15 local jars passed the metadata, packaging and model audit. The 19 successful headless GameTest runs required both an explicit marker from the fixture and a passing game test summary. They ran without Luminel. The tests cover registration, the 16-color palette, applying dye twice, tilt, power, fallback emission, retaining settings through power changes and removing the block entity.

The JVM suite passed 75 checks against the published API and test kit at 1.0.0. All 75 also passed after replacing the API jar on the test classpath with the matching **Luminel 1.4.1** runtime jar. The test kit simulates the renderer. These checks cover direction and lens position on all mounts, dye changes, one leased spot per lamp, overlap, off-screen renewal, expiry, clearing and level changes. The tooling suite passed 38 tests, including the generated model selection for 576 states and the required CurseForge dependency for all 15 release targets. Lint and resource regeneration were clean.

A separate headless check paired each packaged jar with the matching 1.4.1 runtime and used the real light registry without the test kit. All 15 pairs passed. With a simulated camera and a backend that accepted the selected lights, the registry reported two overlapping spots, one after switch-off and zero after cleanup. The check covered the shadow request, cone angles, dye and tilt updates, off-screen renewal, lease expiry, reactivation and world changes. No GPU frames were rendered.

## How to interpret this build

The environment denied Gradle access to its global lock file. An isolated Gradle home still could not open its lock coordination socket. The fallback used Stonecutter's Stitcher directly, the cached mapped game and loader libraries, JDKs 17, 21 and 25, template expansion, Tiny Remapper for older Fabric targets and AutoRenamingTool for Forge. The reference wrapper matches v1.1.0 byte for byte in Git. These jars are suitable for local review. A normal Gradle build, the full dedicated server boot matrix and CI remain outstanding.

- The 26.1 and 26.1.1 NeoForge tests used isolated copies of the server game libraries labeled for the server side in their development manifests. A separate 26.1 production discovery attempt timed out without the fixture marker. The successful development tests do not establish production boot compatibility.
- The NeoForge 47.1.106 server discovered an earlier test build, then stopped at its EULA check. No acceptance was recorded. Forge remapping produced inheritance warnings. The reviewer checked the mapped override names, but a packaged server test is still needed.
- No client ran during the original headless pass. The [queued, muted playtest](../CONTRIBUTING.md#client-review) covers additional cases such as overlap, occlusion, shader behavior, chunk reload, changes of dimension and two-player sync.

## Peer review

An independent AI reviewer examined the Java boundaries, loader entry points, generated models, remapped symbols, test harness and final jars. Its findings led to corrections for coplanar bracket faces, platform-specific gzip headers, stale remapped output and exact owner counts. The audit now rejects stale classes and unreferenced block models. The reviewer checked that masks and their assets were gone. Only the optional client beam adapter depends on Luminel.

For Aim Mode, review covered mouse capture, the temporary camera, interaction distance and moving geometry. Changes included aligning the camera with the illuminated surface, checking reach on both sides and increasing clearance between the housing and backplate.
