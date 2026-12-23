package dev.floodlamps;

import static org.junit.jupiter.api.Assertions.assertEquals;

import dev.floodlamps.Optics.Vector;
import org.junit.jupiter.api.Test;

/** Each mount tilts around the pivot in the model, with the emitter just in front of the lens. */
final class OpticsTest {
    @Test
    void lensTracksTheTiltOfEveryMount() {
        Vector center = new Vector(8.5, -12.5, 37.5);
        for (var normal : new Vector[]{new Vector(0, 0, -1), new Vector(0, 0, 1), new Vector(0, 1, 0),
            new Vector(0, -1, 0), new Vector(1, 0, 0), new Vector(-1, 0, 0)}) {
            for (int tilt = 0; tilt < 3; tilt++) {
                Optics lamp = Optics.aim(center, normal, tilt, "white");
                var axis = lamp.axis();
                double forward = axis.x() * normal.x() + axis.y() * normal.y() + axis.z() * normal.z();
                double rise = normal.y() == 0 ? axis.y() : axis.z() * normal.y();
                assertEquals(tilt == 0 ? 1 : Math.sqrt(.5), forward, 1e-6);
                assertEquals(tilt == 0 ? 0 : tilt == 1 ? -Math.sqrt(.5) : Math.sqrt(.5), rise, 1e-6);
                assertEquals(center.x() + axis.x() / 4, lamp.lens().x(), 1e-6);
                assertEquals(center.y() + axis.y() / 4, lamp.lens().y(), 1e-6);
                assertEquals(center.z() + axis.z() / 4, lamp.lens().z(), 1e-6);
            }
        }
    }
}
