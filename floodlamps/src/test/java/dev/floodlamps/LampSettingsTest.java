package dev.floodlamps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Both scripting adapters share these limits and preserve omitted settings. */
final class LampSettingsTest {
    private static final LampSettings START = new LampSettings(Aim.original(0), false, LampSettings.DEFAULT);

    @Test
    void applyOnlyRequestedFields() {
        var edited = START.edit(Map.of("power", true, "color", "light_blue", "pan", 18.5), false);
        var next = edited.edit(Map.of("tilt", -78, "aperture", 12), false);
        assertEquals(new LampSettings(new Aim(18.5F, -78, 12), true, "light_blue"), next);
        assertEquals(new LampSettings(next.aim(), false, LampSettings.DEFAULT),
            next.edit(Map.of("color", "default", "power", false), false));
        assertEquals(START, LampSettings.load(START.aim(), false, "unknown"));
        for (String dye : Optics.colors()) {
            assertEquals(dye, START.edit(Map.of("color", dye), false).tint());
        }
    }

    @Test
    void rejectBadInputBeforeRoundingOrWriting() {
        for (var bad : List.of(Map.of(), Map.of(2, 1), Map.of("lit", true), Map.of("power", "false"),
            Map.of("color", "invalid", "power", true), Map.of("pan", 78.00000001), Map.of("tilt", -79),
            Map.of("tilt", Double.NaN), Map.of("pan", Double.POSITIVE_INFINITY), Map.of("pan", "0"),
            Map.of("aperture", 11.999999999), Map.of("aperture", 110.00000001))) {
            assertThrows(IllegalArgumentException.class, () -> START.edit(bad, false));
        }
        assertEquals(180F, START.edit(Map.of("pan", 180), true).aim().pan());
        assertThrows(IllegalArgumentException.class, () -> START.edit(Map.of("pan", -181), true));
    }
}
