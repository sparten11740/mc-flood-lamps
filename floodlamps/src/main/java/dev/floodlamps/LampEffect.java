package dev.floodlamps;

/** Receives a snapshot every powered tick, even off screen. The same snapshot is reused until a setting changes. */
public interface LampEffect {
    void tick(Optics lamp);
    void clear();
}
