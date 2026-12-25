package dev.floodlamps.platform.forgelike.client;

import net.minecraft.client.KeyMapping;

/** The key mapping matches the base key even when its configured modifier is up. */
public final class KeyModifiers {
    private KeyModifiers() {
    }

    public static boolean active(KeyMapping key) {
        return key.getKeyModifier().isActive(key.getKeyConflictContext());
    }
}
