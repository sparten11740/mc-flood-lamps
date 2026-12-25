package dev.floodlamps;

import java.util.Map;

/** Color, lens and aim in world coordinates. The model generator reads the same palette. */
public record Optics(Vector lens, Vector axis, int color, Vector up, float width, Stencil stencil) {
    public static final int STANDARD_REACH = 32;
    public static final int FAR_REACH = 96;
    private static final Map<String, Integer> COLORS = Map.ofEntries(
        Map.entry("white", 0xFFF6DE), Map.entry("orange", 0xFF8128),
        Map.entry("magenta", 0xF05DFF), Map.entry("light_blue", 0x6BCFFF),
        Map.entry("yellow", 0xFFDC38), Map.entry("lime", 0x97FF46),
        Map.entry("pink", 0xFF8FBB), Map.entry("gray", 0x989FAB),
        Map.entry("light_gray", 0xCFD7DA), Map.entry("cyan", 0x17E4E9),
        Map.entry("purple", 0x9C55FF), Map.entry("blue", 0x3B68FF),
        Map.entry("brown", 0xBD7045), Map.entry("green", 0x3AD44B),
        Map.entry("red", 0xFF382B), Map.entry("black", 0x45495E));

    public static java.util.Set<String> colors() {
        return COLORS.keySet();
    }

    /** Position or direction in world coordinates, independent of the game and renderer. */
    public record Vector(double x, double y, double z) {
        Vector along(Vector direction, double distance) {
            return new Vector(x + direction.x * distance, y + direction.y * distance, z + direction.z * distance);
        }

        public Vector turn(double radians) {
            double c = Math.cos(radians), s = Math.sin(radians);
            return new Vector(x * c - z * s, y, z * c + x * s);
        }

        public Vector times(double scale) {
            return new Vector(x * scale, y * scale, z * scale);
        }
    }

    /** Keep the original strength of five at 84°. Double the focusing gain at 12° without a spike near zero. */
    public float strength() {
        float gain = 1 + (Aim.DEFAULT_WIDTH - width) / (Aim.DEFAULT_WIDTH - Aim.MIN_WIDTH);
        return 2 + 3 * gain * gain;
    }

    /** The model pivots around the block center. Its local up is south on floors and north on ceilings. */
    public static Optics aim(Vector center, Vector normal, int tilt, String dye) {
        return aim(center, normal, Aim.original(tilt), dye);
    }

    public static Optics aim(Vector center, Vector normal, Aim aim, String dye) {
        double yaw = Math.toRadians(aim.pan());
        double pitch = Math.toRadians(aim.tilt());
        Vector forward = normal.turn(yaw);
        Vector vertical = normal.y == 0 ? new Vector(0, 1, 0) : new Vector(0, 0, normal.y).turn(yaw);
        Vector axis = forward.times(Math.cos(pitch)).along(vertical, Math.sin(pitch));
        Vector up = vertical.times(Math.cos(pitch)).along(forward, -Math.sin(pitch));
        return new Optics(center.along(axis, 4.0 / 16), axis, COLORS.get(dye), up, aim.width(), aim.stencil());
    }
}
