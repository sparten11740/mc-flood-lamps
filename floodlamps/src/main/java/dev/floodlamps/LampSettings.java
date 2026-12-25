package dev.floodlamps;

import java.util.Map;
import java.util.Set;

/** Saved aim plus a second power input and an optional filter over the physical dye. */
public record LampSettings(Aim aim, boolean power, String tint) {
    public static final String DEFAULT = "default";
    private static final Set<String> KEYS = Set.of("pan", "tilt", "aperture", "color", "power");

    public static LampSettings load(Aim aim, boolean power, String tint) {
        return new LampSettings(aim, power, Optics.colors().contains(tint) ? tint : DEFAULT);
    }

    /** Validate the entire request before the world sees any of it, including before rounding to floats. */
    public LampSettings edit(Map<?, ?> fields, boolean vertical) {
        if (fields.isEmpty() || fields.size() > KEYS.size()) {
            throw new IllegalArgumentException("Expected one or more of pan, tilt, aperture, color, power");
        }
        for (Object key : fields.keySet()) {
            if (!(key instanceof String name) || !KEYS.contains(name)) {
                throw new IllegalArgumentException("Unknown setting, use pan, tilt, aperture, color or power");
            }
        }
        float turn = vertical ? 180 : Aim.MAX_TILT;
        var next = new Aim(degrees(fields, "pan", aim.pan(), -turn, turn),
            degrees(fields, "tilt", aim.tilt(), -Aim.MAX_TILT, Aim.MAX_TILT),
            degrees(fields, "aperture", aim.width(), Aim.MIN_WIDTH, Aim.MAX_WIDTH), aim.stencil());
        Object input = fields.containsKey("power") ? fields.get("power") : power;
        if (!(input instanceof Boolean on)) {
            throw new IllegalArgumentException("Expected power to be true or false");
        }
        Object filter = fields.containsKey("color") ? fields.get("color") : tint;
        if (!(filter instanceof String color) || !(DEFAULT.equals(color) || Optics.colors().contains(color))) {
            throw new IllegalArgumentException("Expected a dye name or default");
        }
        return new LampSettings(next, on, color);
    }

    private static float degrees(Map<?, ?> fields, String key, float old, float min, float max) {
        if (!fields.containsKey(key)) {
            return old;
        }
        if (fields.get(key) instanceof Number number) {
            double value = number.doubleValue();
            if (value >= min && value <= max) {
                return (float) value;
            }
        }
        throw new IllegalArgumentException("Expected " + key + " from " + min + " to " + max + " degrees");
    }
}
