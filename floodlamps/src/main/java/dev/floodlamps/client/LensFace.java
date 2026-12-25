package dev.floodlamps.client;

import dev.floodlamps.Optics;
import dev.floodlamps.Optics.Vector;
import dev.luminel.api.LitFrame;
import dev.luminel.api.TexturedQuads;

/** One front-readable cutout on the glass. All dimensions below are in sixteenths of a block. */
record LensFace(String texture, Vector center, Vector normal, Vector right, Vector up) {
    private static final double HALF_SIZE = 3.75 / 16;
    private static final double EMITTER_GAP = 0.5 / 16;
    private static final int GRAPHITE = 0xFF101722;

    static LensFace on(Optics pose, String image) {
        Vector n = pose.axis();
        Vector u = pose.up();
        Vector lens = pose.lens();
        Vector center = new Vector(lens.x() - n.x() * EMITTER_GAP, lens.y() - n.y() * EMITTER_GAP,
            lens.z() - n.z() * EMITTER_GAP);
        // From in front of the glass, right points opposite the projection's right. Keep the artwork readable.
        Vector right = new Vector(u.y() * n.z() - u.z() * n.y(), u.z() * n.x() - u.x() * n.z(),
            u.x() * n.y() - u.y() * n.x());
        return new LensFace("floodlamps:textures/lens_stencils/" + image + ".png", center, n, right, u);
    }

    boolean front(LitFrame f) {
        double x = f.cameraX() - center.x(), y = f.cameraY() - center.y(), z = f.cameraZ() - center.z();
        return x * normal.x() + y * normal.y() + z * normal.z() > 0;
    }

    void draw(LitFrame frame) {
        // This depth-tested pass already biases surfaces to avoid z-fighting.
        var quad = frame.beforeTranslucents().textured(texture);
        corner(quad, 0, 0);
        corner(quad, 1, 0);
        corner(quad, 1, 1);
        corner(quad, 0, 1);
    }

    private void corner(TexturedQuads quad, float u, float v) {
        double x = (2 * u - 1) * HALF_SIZE, y = (1 - 2 * v) * HALF_SIZE;
        quad.corner(center.x() + right.x() * x + up.x() * y, center.y() + right.y() * x + up.y() * y,
            center.z() + right.z() * x + up.z() * y, u, v, GRAPHITE);
    }
}
