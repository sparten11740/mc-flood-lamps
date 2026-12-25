package dev.floodlamps;

/** Degrees relative to the mount. Width is the full outer angle across the spot. */
public record Aim(float pan, float tilt, float width, Stencil stencil) {
    public Aim(float pan, float tilt, float width) {
        this(pan, tilt, width, Stencil.NONE);
    }

    public Aim {
        java.util.Objects.requireNonNull(stencil);
    }

    public Aim withStencil(Stencil value) {
        return new Aim(pan, tilt, width, value);
    }

    public static final float MAX_TILT = 78;
    public static final float MIN_WIDTH = 12;
    public static final float MAX_WIDTH = 110;
    public static final float DEFAULT_WIDTH = 84;

    public static Aim original(int tilt) {
        return new Aim(0, switch (tilt) {
            case 0 -> 0;
            case 1 -> -45;
            case 2 -> 45;
            default -> throw new IllegalArgumentException("Invalid legacy tilt");
        }, DEFAULT_WIDTH);
    }

    /** Reject invalid saved or network data. Wall brackets cannot turn through their backing. */
    public boolean valid(boolean vertical) {
        return Math.abs(pan) <= (vertical ? 180 : MAX_TILT)
            && Math.abs(tilt) <= MAX_TILT && width >= MIN_WIDTH && width <= MAX_WIDTH;
    }

    public Aim move(double right, double up, boolean vertical) {
        double heading = pan + right;
        float turn = vertical ? (float) Math.IEEEremainder(heading, 360) : limit(heading);
        return new Aim(turn, limit(tilt + up), width, stencil);
    }

    public Aim widen(double degrees) {
        return new Aim(pan, tilt, (float) Math.max(MIN_WIDTH, Math.min(MAX_WIDTH, width + degrees)), stencil);
    }

    private static float limit(double degrees) {
        return (float) Math.max(-MAX_TILT, Math.min(MAX_TILT, degrees));
    }
}
