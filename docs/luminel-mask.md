# Spotlight masks for Flood Lamps

23 December 2026 · caller requirements for a future Luminel 1.x API

Each fixture needs one shadowed, dyeable spot. A mask attenuates that spot's contribution before it mixes with other lights. It never paints darkness onto the finished frame. The targets below describe our proposed first use and acceptance tests. The first Flood Lamps build has no masks. It targets the 1.0.0 Java API and 1.4.1 runtime.

## 1. Image supplied by the caller

- **Must** accept an arbitrary caller-owned PNG by namespaced resource path, e.g. `floodlamps:textures/masks/flight.png`. The caller supplies every image. No built-in shape list, Minecraft classes or loader objects in the Java API. Allow a resource pack to replace the file and reload it without a restart.
- **Must** support 64 × 64 RGBA PNGs with an 8-bit coverage channel. For this use, alpha 0 blocks this lamp, 255 passes its full light and gray alpha values give proportional transmission for antialiased edges. Use white RGB with alpha coverage so multiplying by RGB and alpha preserves the dye. The spotlight color supplies the dye. A grayscale channel with documented equivalent semantics would also work.
- **Must** allow one image per spot, reused across fixtures. Players can swap it or remove it while lit. This is infrequent, typically once per interaction. Repeating the same light on each lease tick should reuse the decoded image and GPU allocation.
- **Nice** support 16–256 px, non-square images with explicit aspect ratio, and a later path for caller-generated pixels or player-edited masks. Keep image transfer and validation out of the spotlight API.
- **Not needed** animation frames, continuous pixel uploads, RGB gels or user file paths in the first version.

## 2. Sharpness

- **Must** resolve a silhouette about 8 blocks wide on a perpendicular wall 12 blocks from the lens. With a 64-pixel-wide design, preserve a two-texel gap (0.25 block) between a wing and body at that distance. A high-contrast edge should transition over roughly one source texel or less at normal viewing scale. Test with both a square grid and an organic silhouette.
- **Nice** a little filtering to suppress shimmer at oblique angles. The same projection grows to 16 blocks wide at 24 blocks. Some softness there is fine if the silhouette stays readable. These are geometry targets, subject to normal light falloff and the 32-block reach.
- **Not needed** focus simulation, penumbra controls or an independent blur pass.

## 3. Coverage and polarity

- **Must** project from the lens in perspective. A centered square of half-angle about 18.435° covers 8 blocks at 12. Use the same half-angle convention as the existing cone. Keep the stencil in the bright middle of a 24° inner, 42° outer spot, with normal falloff around it. The corners just reach 25.24° from the axis. Outside the image, pass the unmodified spot. Never repeat or smear the border.
- **Must** support a dark silhouette inside a lit circle. A blacked-out texel leaves ambient light, game light and all other fixtures intact. Transparent cutouts should not reduce unrelated light through block-light replacement.
- **Nice** inverse mode for an illuminated emblem on a dark field. Invert the mask and its outside value together, so no bright square frame or halo leaks out. A caller-prepared inverse image with an explicit outside value works too.
- **Not needed** multiple masks or blending modes on a single spot.

## 4. Orientation

- **Must** accept a caller-provided world-space up vector independent of aim and camera. Project it onto the plane perpendicular to the aim and normalize. At zero tilt, wall mounts use world +Y, a floor mount aimed along +Y uses +Z and a ceiling mount aimed along −Y uses −Z. Tilt rotates both vectors about the same hinge. Keep the image upright and readable to a viewer behind the lamp looking along the beam. A right arrow points east for a north-facing lamp. Test straight up and down and crossing vertical with no flips.
- **Must** follow changes to aim and up together while switched on. Invalid, zero or parallel up vectors should have deterministic documented handling.
- **Nice** pose support for moving fixtures. We can rotate the up vector for roll.
- **Not needed** a separate roll API or camera-relative billboarding.

## 5. Concurrency

- **Must** show two differently dyed, differently masked fixtures on the same wall. A red cutout crosses a blue spot without dimming the blue. Aim for eight masked lamps in view with four distinct images under ordinary light budgets. Repeated images should share storage, while orientation, position, color and coverage remain independent.
- **Nice** sixteen lamps and eight images for a small stadium or stage. Respect normal priority and culling. Stable selection matters more than a high cap.
- **Not needed** hundreds of unique simultaneous images.

## 6. Surfaces and shadows

- **Must** work on solid walls, floors, ceilings, steps and sloped projections across corners. Use the same occlusion as a normal shadowed spot. A pillar receives the relevant part of the image and hides the wall behind it. No flat rectangle spanning empty space, no projection through solid walls and no dependency on seeing the fixture. The image must stay fixed when the camera moves.
- **Must** respect the renderer's existing light transmission, including tinted glass blocking light. No gameplay light, mob spawning or block changes from the mask.
- **Nice** match the same attenuation on mobs, plants, glass faces and water wherever the renderer already shades them. Preserve stained-glass color and transmission.
- **Not needed** hand, particles, atmospheric cone, fog projection or an image on empty sky.

## 7. Fallback and diagnostics

- **Must** keep the ordinary colored spot on unsupported renderers, including shader packs lacking the feature, missing textures, invalid images and exhausted image budgets. A lamp without an active renderer keeps its local block glow. Never make a whole lamp disappear solely because its mask failed.
- **Must** expose an API capability check and a per-light applied or fallback result, distinct from whether the light itself is drawn. A one-time log message or diagnostic command can explain unsupported, loading, missing or capacity fallback. On older 1.x installations we will gate calls by API version in an isolated client adapter. No mask classes should be resolved on that path.
- **Nice** include active and fallback mask counts by owner in the existing diagnostics, and retry after reload or budget recovery.
- **Not needed** automatic patching of third-party shader packs or silent substitution of a different image.

## 8. Proposed Java call

**Must** keep the ordinary spotlight and its lease. These are illustrative new method names for the future adapter. The lamp calls `mask` only after a version check and only for a selected stencil. The later mask prototype would use a square image with full transmission outside it.

```java
SpotLight spot = SpotLight.at(x, y, z).aim(dx, dy, dz).cone(24, 42).color(rgb).reach(32);
if (maskPath != null && LuminelApi.status().spotMasks()) {
    spot = spot.mask(SpotMask.of(maskPath).angle(18.435F).outside(1).up(upX, upY, upZ));
}
group.set(spot);
// Check masked(...) for this light after rendering. The exact signature is pending.
```

**Nice** a typed immutable mask descriptor, as in the provisional Luminel panel proposal above. **Not needed** a separate scene graph, extra light handles or per-frame registration.

## 9. Acceptance and reasons to defer

- **Must** keep one light and one shadow per fixture. Reject an implementation that darkens other lamps, swims with the camera, mirrors artwork, leaks through pillars, flickers under contention or samples the wrong image after a resource reload. Verify both OpenGL and Vulkan, with and without a mask, at both ends of the supported Minecraft range.
- **Must** avoid measurable regression for unmasked scenes. No per-tick image decoding, per-pixel CPU world raycasts or per-fixture framebuffer passes. Compare identical camera paths with zero, two and eight masked spots against the same unmasked lights. Check frame time and memory after changing worlds and repeated swaps.
- **Nice** keep the eight-mask median frame-time increase under 5% on a reference machine. Report hardware, resolution, renderer and high percentile times. This is a proposed benchmark target, not a measured result.
- **Not needed** a mask release tied to the first Flood Lamps build. Keep the plain lamp usable while the feature matures.
