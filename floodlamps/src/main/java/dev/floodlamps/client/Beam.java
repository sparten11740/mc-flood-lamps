package dev.floodlamps.client;

import dev.floodlamps.FloodLamps;
import dev.floodlamps.LampEffect;
import dev.floodlamps.Optics;
import dev.floodlamps.Stencil;
import dev.luminel.api.LightGroup;
import dev.luminel.api.LuminelApi;
import dev.luminel.api.SpotLight;

/** Keep one spot per lamp and refresh it when the aim or renderer changes. */
final class Beam implements LampEffect {
    private final LightGroup group;
    private Optics last;
    private SpotLight spot;
    private boolean masked;
    private boolean extended;
    private boolean airborne;

    static boolean supportsFarReach() {
        return LuminelApi.atLeast(1, 6) && FarSpot.available();
    }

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
        boolean active = lamp.stencil() != Stencil.NONE && supportsMasks();
        boolean far = supportsFarReach();
        boolean air = LuminelApi.atLeast(1, 6) && AirBeam.available();
        if (last != lamp || active != masked || far != extended || air != airborne) {
            var lens = lamp.lens();
            var axis = lamp.axis();
            float outer = lamp.width() / 2;
            spot = SpotLight.at(lens.x(), lens.y(), lens.z()).aim(axis.x(), axis.y(), axis.z())
                .cone(outer * 4 / 7, outer)
                .color(lamp.color()).standsInFor(FloodLamps.LOCAL_LIGHT).countsAs(lamp.strength());
            // standsInFor sets a distance of its own. Set the beam's reach last.
            spot = far ? FarSpot.extend(spot) : spot.reach(Optics.STANDARD_REACH);
            if (air) {
                spot = AirBeam.apply(spot);
            }
            if (active) {
                spot = SpotStencil.attach(group, spot, lamp);
            } else if (masked) {
                SpotStencil.clear(group);
            }
            masked = active;
            extended = far;
            airborne = air;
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
