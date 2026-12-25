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
    private boolean masked;

    static boolean supportsMasks() {
        return LuminelApi.atLeast(1, 6) && SpotStencil.available();
    }

    static boolean available() {
        if (LuminelApi.atLeast(1, 6)) {
            SpotStencil.preload();
        }
        return LuminelApi.atLeast(1, 0);
    }

    Beam(Object level) {
        group = LuminelApi.owner(FloodLamps.MOD_ID).newGroup(level).lease(10);
    }

    @Override
    public void tick(Optics lamp) {
        boolean active = lamp.stencil() != dev.floodlamps.Stencil.NONE && supportsMasks();
        if (last != lamp || active != masked) {
            var lens = lamp.lens();
            var axis = lamp.axis();
            float outer = lamp.width() / 2;
            spot = SpotLight.at(lens.x(), lens.y(), lens.z()).aim(axis.x(), axis.y(), axis.z())
                .cone(outer * 4 / 7, outer)
                .color(lamp.color()).standsInFor(FloodLamps.LOCAL_LIGHT).reach(Optics.REACH).countsAs(5);
            if (active) {
                spot = SpotStencil.attach(group, spot, lamp);
            } else if (masked) {
                SpotStencil.clear(group);
            }
            masked = active;
            last = lamp;
        }
        group.set(spot);
    }

    @Override
    public void clear() {
        if (masked) {
            SpotStencil.clear(group);
            masked = false;
        }
        last = null;
        group.clear();
    }
}
