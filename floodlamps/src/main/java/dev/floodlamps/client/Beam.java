package dev.floodlamps.client;

import dev.floodlamps.FloodLamps;
import dev.floodlamps.LampEffect;
import dev.floodlamps.Optics;
import dev.luminel.api.LightGroup;
import dev.luminel.api.LuminelApi;
import dev.luminel.api.SpotLight;

/** Optional Luminel adapter. Renew the lease every tick, rebuilding the spot only when the lamp changes. */
final class Beam implements LampEffect {
    private final LightGroup group;
    private Optics last;
    private SpotLight spot;

    static boolean available() {
        return LuminelApi.atLeast(1, 0);
    }

    Beam(Object level) {
        group = LuminelApi.owner(FloodLamps.MOD_ID).newGroup(level).lease(10);
    }

    @Override
    public void tick(Optics lamp) {
        if (last != lamp) {
            var lens = lamp.lens();
            var axis = lamp.axis();
            float outer = lamp.width() / 2;
            spot = SpotLight.at(lens.x(), lens.y(), lens.z()).aim(axis.x(), axis.y(), axis.z())
                .cone(outer * 4 / 7, outer)
                .color(lamp.color()).standsInFor(FloodLamps.LOCAL_LIGHT).reach(Optics.REACH).countsAs(5);
            last = lamp;
        }
        group.set(spot);
    }

    @Override
    public void clear() {
        group.clear();
    }
}
