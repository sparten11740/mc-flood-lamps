package dev.floodlamps.client;

import dev.floodlamps.Optics;
import dev.luminel.api.LuminelApi;
import dev.luminel.api.SpotLight;

/** Luminel 1.6 adapter. Long shadows and projected masks are independent capabilities. */
final class FarSpot {
    private static final boolean SUPPORTED = hasFarReach();

    private FarSpot() {
    }

    // Some local builds identified as 1.6.0 predate farReach. Probe once and keep the hot path typed.
    private static boolean hasFarReach() {
        try {
            return SpotLight.class.getMethod("farReach", float.class).getReturnType() == SpotLight.class;
        } catch (NoSuchMethodException missing) {
            return false;
        }
    }

    static boolean available() {
        var status = LuminelApi.status();
        return SUPPORTED && status.drawing() && status.draws(SpotLight.class) && status.shadows()
            && status.afterLights() && !status.shaderPack();
    }

    static SpotLight extend(SpotLight spot) {
        // The renderer limits wide cones to the reach their shadows can cover.
        return spot.farReach(Optics.FAR_REACH);
    }
}
