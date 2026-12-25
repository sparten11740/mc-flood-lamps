package dev.floodlamps.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.floodlamps.Aim;
import dev.floodlamps.FloodLamps;
import dev.floodlamps.Optics;
import dev.floodlamps.Stencil;
import dev.luminel.api.LightGroup;
import dev.luminel.api.LightOwner;
import dev.luminel.api.LuminelApi;
import dev.luminel.api.SpotLight;
import dev.luminel.testkit.TestLuminel;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Lease and beam checks use the public API without a graphics context. */
final class BeamTest {
    private final Object level = new Object();
    private final Optics.Vector north = new Optics.Vector(0, 0, -1);
    private final Optics.Vector center = new Optics.Vector(0, 0, 0);
    private TestLuminel engine;
    private LightOwner owner;

    @BeforeEach
    void start() {
        engine = TestLuminel.start().status(TestLuminel.Status.ownRenderer()).enterLevel(level);
        owner = LuminelApi.owner(FloodLamps.MOD_ID);
    }

    private Beam beam(String dye) {
        Beam beam = new Beam(level);
        beam.tick(Optics.aim(center, north, 0, dye));
        return beam;
    }

    @Test
    void offscreenFixtureRenewsOneSpotAndChangesDyeInPlace() {
        Beam lamp = beam("white");
        var group = (LightGroup) engine.groups(owner).get(0);
        engine.inSight(group, 0, false);
        var cyan = Optics.aim(center, north, 1, "cyan");
        for (int i = 0; i < 30; i++) {
            lamp.tick(cyan);
            engine.tick().frame();
            assertEquals(1, engine.lights(owner).size());
        }
        var spot = assertInstanceOf(SpotLight.class, engine.lights(owner).get(0));
        assertEquals(0x17E4E9, spot.color());
        assertEquals(LuminelApi.atLeast(1, 6) ? 96 : 32, spot.reach());
        assertEquals(24, spot.innerAngle());
        assertEquals(42, spot.outerAngle());
        assertEquals(-Math.sqrt(.5), spot.aimY(), 1e-6);
        assertEquals(-Math.sqrt(.5) / 4, spot.z(), 1e-6);
        lamp.clear();
        assertTrue(engine.lights(owner).isEmpty());
    }

    @Test
    void coincidentSpotsSwitchIndependentlyAndExpireOnUnload() {
        Beam red = beam("red");
        Beam blue = beam("blue");
        assertEquals(2, engine.lights(owner).size());
        red.clear();
        assertEquals(1, engine.lights(owner).size());
        assertEquals(0x3B68FF, engine.lights(owner).get(0).color());
        engine.tick(14);
        assertTrue(engine.lights(owner).isEmpty());
        blue.tick(Optics.aim(center, north, 0, "blue"));
        assertEquals(1, engine.lights(owner).size());
        engine.leaveLevel().enterLevel(new Object());
        blue.tick(Optics.aim(center, north, 0, "blue"));
        assertTrue(engine.lights(owner).isEmpty());
    }

    @Test
    void adjustingWidthUpdatesTheSameLeaseInHalfAngles() {
        Beam lamp = beam("yellow");
        lamp.tick(Optics.aim(center, north, new Aim(0, 0, 35.5F), "yellow"));
        assertEquals(1, engine.lights(owner).size());
        var spot = assertInstanceOf(SpotLight.class, engine.lights(owner).get(0));
        assertEquals(17.75F, spot.outerAngle());
        assertEquals(17.75F * 4 / 7, spot.innerAngle());
        lamp.clear();
    }

    private SpotLight onlySpot() {
        assertEquals(1, engine.groups(owner).size());
        assertEquals(1, engine.lights(owner).size());
        return assertInstanceOf(SpotLight.class, engine.lights(owner).get(0));
    }

    @Test
    void narrowingConcentratesTheSameLightEvenOnOlderClients() {
        Beam lamp = new Beam(level);
        float previous = 0;
        for (float width = 110; width >= 12; width -= .25F) {
            var pose = Optics.aim(center, north, new Aim(21, -6, width), "cyan");
            lamp.tick(pose);
            SpotLight spot = onlySpot();
            assertTrue(spot.countsAs() > previous);
            previous = spot.countsAs();
            assertEquals(0x17E4E9, spot.color());
            assertEquals(width / 2, spot.outerAngle());
            assertEquals(LuminelApi.atLeast(1, 6) ? 96 : 32, spot.reach());
            lamp.tick(pose);
            assertSame(spot, onlySpot());
        }
        assertEquals(14, previous);
        lamp.clear();
    }

    @Test
    void rendererChangesRestoreDistanceWithoutMovingTheLamp() {
        var renderer = TestLuminel.Status.ownRenderer();
        Beam lamp = new Beam(level);
        var pose = Optics.aim(center, north, new Aim(0, 0, 12, Stencil.STAR), "red");
        for (var fallback : List.of(renderer.shadows(false), renderer.shaderPack(true),
                renderer.afterLights(false))) {
            engine.status(fallback);
            lamp.tick(pose);
            assertEquals(32, onlySpot().reach());
            assertEquals(14, onlySpot().countsAs());
            engine.status(renderer);
            lamp.tick(pose);
            var spot = onlySpot();
            assertTrue(spot.standsIn());
            assertEquals(LuminelApi.atLeast(1, 6) ? 96 : 32, spot.reach());
            if (LuminelApi.atLeast(1, 6)) {
                assertTrue(spot.mask().isPresent());
            }
        }
        lamp.clear();
        assertTrue(engine.lights(owner).isEmpty());
    }

    @Test
    void maskSupportDoesNotDecideRangeOrFocus() {
        Beam lamp = new Beam(level);
        var aim = new Aim(0, 0, 12, Stencil.BAT);
        var pose = Optics.aim(center, north, aim, "cyan");
        lamp.tick(pose);
        var spot = onlySpot();
        assertEquals(14, spot.countsAs());
        if (LuminelApi.atLeast(1, 6)) {
            assertTrue(spot.mask().isPresent());
            engine.status(TestLuminel.Status.ownRenderer().spotMasks(false));
            lamp.tick(pose);
            assertTrue(onlySpot().mask().isEmpty());
            assertEquals(96, onlySpot().reach());
            assertEquals(14, onlySpot().countsAs());
        } else {
            assertEquals(32, spot.reach());
        }
        lamp.clear();
    }

    @Test
    void togglingAirLeavesTheProjectionAndItsLeaseIntact() {
        if (!LuminelApi.atLeast(1, 6)) {
            return;
        }
        Beam lamp = new Beam(level);
        var pose = Optics.aim(center, north, new Aim(14, 8, 24, Stencil.BAT), "cyan");
        var renderer = TestLuminel.Status.ownRenderer();
        for (boolean enabled : List.of(true, false, true)) {
            engine.status(renderer.haze(enabled));
            lamp.tick(pose);
            var spot = onlySpot();
            assertEquals(enabled ? .4F : 0F, spot.haze());
            assertEquals(enabled ? 5F / 16 : 0F, spot.lens());
            assertTrue(spot.mask().isPresent());
            assertEquals(96, spot.reach());
            assertEquals(0x17E4E9, spot.color());
        }
        lamp.clear();
        assertTrue(engine.lights(owner).isEmpty());
    }

    @Test
    void wideSpotReplacesTheLocalGlow() {
        Beam lamp = beam("white");
        var spot = assertInstanceOf(SpotLight.class, engine.lights(owner).get(0));
        assertEquals(0xFFF6DE, spot.color());
        assertTrue(spot.standsIn());
        assertEquals(5, spot.countsAs());
        lamp.clear();
    }
}
