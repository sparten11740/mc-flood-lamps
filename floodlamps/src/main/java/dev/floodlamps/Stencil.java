package dev.floodlamps;

/** Stable names for saved slides. Only these choices can reach a renderer. */
public enum Stencil {
    NONE("none"), BAT("flight"), STAR("star"), HEART("heart");

    private final String id;

    Stencil(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public static Stencil named(String name) {
        for (Stencil option : values()) {
            if (option.id.equals(name)) {
                return option;
            }
        }
        throw new IllegalArgumentException("Unknown lamp stencil");
    }

    public static Stencil load(String name) {
        if (name.isEmpty()) {
            return NONE;
        }
        try {
            return named(name);
        } catch (IllegalArgumentException unknown) {
            return NONE;
        }
    }
}
