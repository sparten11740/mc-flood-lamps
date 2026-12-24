# Local verification · 24 December 2026

The review build is `0.1.0-alpha.1`. The controls are provisional. This is a local engineering check. No publishing or release workflow ran.

## Aim Mode · 24 December

All 15 targets compiled with the isolated toolchain below. All 15 jars passed the asset, class and metadata audit. The 44 tooling tests include separate mount, moving head and lens selection for both shapes and a geometric check for backplate clearance. Each target passed eight JVM tests against the published API and the same eight against its 1.4.1 runtime, for 240 results in total. The tests use the renderer test kit.

All 15 development GameTest launches passed with both fixtures and no lighting runtime. The tests checked fractional angles, unsolicited, malformed, repeated and out-of-range edits, save and reload, preview isolation, dye, redstone and removal. The local Forge launcher initially inherited an unrelated mixin argument. Removing it from the test harness allowed the fixture to pass. The existing mapping warnings remained.

The build covers the 26.1 family on 26.1.2 only. The full packaged server matrix, player-to-player synchronization and loader-specific mouse behavior require separate playtests.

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
- No client ran during the original headless pass. Actual shadows, colors, overlap, occlusion, camera movement, shader behavior, chunk reload, changes of dimension, two-player sync and live `/luminel owners` results still need the [queued, muted playtest](../CONTRIBUTING.md#client-review). The command parser has tests against the expected diagnostic text.

## Peer review

An independent AI reviewer examined the Java boundaries, loader entry points, generated models, remapped symbols, test harness and final jars. Its findings led to corrections for coplanar bracket faces, platform-specific gzip headers, stale remapped output and exact owner counts. The audit now rejects stale classes and unreferenced block models. The reviewer checked that masks and their assets were gone. Only the optional client beam adapter depends on Luminel.
