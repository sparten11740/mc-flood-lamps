package dev.floodlamps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.floodlamps.Optics.Vector;
import org.junit.jupiter.api.Test;

/** Continuous controls preserve a usable projection basis at the limits of each mount. */
final class AimTest {
    @Test
    void movementIsContinuousAndLimitedByMount() {
        var aim = Aim.original(0).move(12.125, -17.25, false).widen(-.125);
        assertEquals(new Aim(12.125F, -17.25F, 83.875F), aim);
        assertEquals(Aim.MAX_TILT, aim.move(360, 0, false).pan());
        assertEquals(-Aim.MAX_TILT, aim.move(0, -180, true).tilt());
        assertEquals(-167.875F, aim.move(180, 0, true).pan());
        assertEquals(Aim.MIN_WIDTH, aim.widen(-500).width());
        assertEquals(Aim.MAX_WIDTH, aim.widen(500).width());
        assertFalse(new Aim(Float.NaN, 0, 42).valid(true));
        assertFalse(new Aim(0, Float.POSITIVE_INFINITY, 42).valid(true));
        assertFalse(new Aim(0, 0, Float.NaN).valid(false));
        assertFalse(new Aim(90, 0, 42).valid(false));
        assertTrue(new Aim(90, 0, 42).valid(true));
    }

    @Test
    void aimAndHingeStayOrthonormalEvenThroughVertical() {
        var zero = new Vector(0, 0, 0);
        for (var n : new Vector[]{new Vector(0, 0, -1), new Vector(0, 1, 0), new Vector(0, -1, 0)}) {
            for (float tilt : new float[]{-78, -.01F, 0, .01F, 78}) {
                var lamp = Optics.aim(zero, n, new Aim(52, tilt, 53), "white");
                var f = lamp.axis();
                var u = lamp.up();
                assertEquals(1, dot(f, f), 1e-10);
                assertEquals(1, dot(u, u), 1e-10);
                assertEquals(0, dot(f, u), 1e-10);
                assertTrue(dot(f, n) > 0);
                assertEquals(53, lamp.width());
            }
        }
        assertTrue(Optics.aim(zero, new Vector(0, 0, -1), new Aim(15, 0, 40), "white").axis().x() > 0);
    }

    private static double dot(Vector a, Vector b) {
        return a.x() * b.x() + a.y() * b.y() + a.z() * b.z();
    }
}
