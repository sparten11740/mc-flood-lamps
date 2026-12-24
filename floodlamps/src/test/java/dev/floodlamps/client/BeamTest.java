package dev.floodlamps.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.floodlamps.Aim;
import dev.floodlamps.FloodLamps;
import dev.floodlamps.Optics;
import dev.luminel.api.LightGroup;
import dev.luminel.api.LightOwner;
import dev.luminel.api.LuminelApi;
import dev.luminel.api.SpotLight;
import dev.luminel.testkit.TestLuminel;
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
        assertEquals(32, spot.reach());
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
