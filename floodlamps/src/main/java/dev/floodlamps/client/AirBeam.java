package dev.floodlamps.client;

import dev.luminel.api.LightStatus;
import dev.luminel.api.LuminelApi;
import dev.luminel.api.SpotLight;

/** Luminel 1.6 draws the airborne part of the existing spotlight, including its shadows and mask. */
final class AirBeam {
    private static final boolean SUPPORTED = hasBeamApi();

    private AirBeam() {
    }

    // Early 1.6 builds included masks before they could draw a beam in air.
    private static boolean hasBeamApi() {
        try {
            return LightStatus.class.getMethod("haze").getReturnType() == boolean.class
                && SpotLight.class.getMethod("haze", float.class).getReturnType() == SpotLight.class
                && SpotLight.class.getMethod("lens", float.class).getReturnType() == SpotLight.class;
        } catch (NoSuchMethodException missing) {
            return false;
        }
    }

    static boolean available() {
        return SUPPORTED && LuminelApi.status().haze();
    }

    static SpotLight apply(SpotLight spot) {
        // Both apertures have about the same area as a disk with a radius of five pixels.
        return spot.haze(.4F).lens(5F / 16);
    }
}
