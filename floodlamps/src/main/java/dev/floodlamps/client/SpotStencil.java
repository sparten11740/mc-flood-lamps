package dev.floodlamps.client;

import dev.floodlamps.Optics;
import dev.floodlamps.Stencil;
import dev.luminel.api.LightGroup;
import dev.luminel.api.LightState;
import dev.luminel.api.LitDrawing;
import dev.luminel.api.LitFrame;
import dev.luminel.api.LuminelApi;
import dev.luminel.api.SpotLight;
import dev.luminel.api.SpotMask;
import java.util.Map;
import java.util.WeakHashMap;

/** Resolve only on mask-capable API versions. Lens and spot share a slide, orientation and lifetime. */
final class SpotStencil {
    private static final Map<Stencil, SpotMask> MASKS = Map.of(
        Stencil.BAT, base(Stencil.BAT), Stencil.STAR, base(Stencil.STAR), Stencil.HEART, base(Stencil.HEART));

    private static SpotMask base(Stencil stencil) {
        return SpotMask.of("floodlamps:textures/masks/" + stencil.id() + ".png").outside(1);
    }

    /** Initializing the class at client setup lets the renderer prepare the shader before the first hover. */
    static void preload() {
    }

    // All updates and rendering happen on the client thread. A face never holds its group or level alive.
    private static final Map<LightGroup, LensFace> faces = new WeakHashMap<>();
    private static LitDrawing drawing;

    private SpotStencil() {
    }

    static boolean available() {
        var status = LuminelApi.status();
        return status.drawing() && status.draws(SpotLight.class) && status.spotMasks() && status.afterLights();
    }

    static SpotLight attach(LightGroup group, SpotLight spot, Optics lamp) {
        String id = lamp.stencil().id();
        var u = lamp.up();
        double ratio = Math.tan(Math.toRadians(18.435)) / Math.tan(Math.toRadians(42));
        float half = (float) Math.toDegrees(Math.atan(ratio * Math.tan(Math.toRadians(lamp.width() / 2))));
        var mask = MASKS.get(lamp.stencil()).angle(half).up(u.x(), u.y(), u.z());
        faces.put(group, LensFace.on(lamp, id));
        if (drawing == null) drawing = LuminelApi.drawAfterLights(SpotStencil::draw);
        return spot.mask(mask);
    }

    static void clear(LightGroup group) {
        faces.remove(group);
        if (faces.isEmpty() && drawing != null) {
            drawing.remove();
            drawing = null;
        }
    }

    private static void draw(LitFrame frame) {
        if (!available()) {
            return;
        }
        for (var entry : faces.entrySet()) {
            if (!frame.beforeTranslucents().room(1)) {
                return;
            }
            var face = entry.getValue();
            if (!face.front(frame)) {
                continue;
            }
            // The stencil belongs to the powered fixture, even while the projection is loading or culled.
            LightState state = entry.getKey().state(0);
            if (state != LightState.NONE && state != LightState.OTHER_LEVEL) {
                face.draw(frame);
            }
        }
    }
}
