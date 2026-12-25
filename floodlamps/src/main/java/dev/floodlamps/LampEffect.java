package dev.floodlamps;

/** Receives every powered tick, even off screen, and changed local previews between ticks. */
public interface LampEffect {
    void tick(Optics lamp);
    void clear();
}
