package dev.floodlamps.client;

import dev.floodlamps.Aim;
import dev.floodlamps.mc.client.ControlScreen;
import net.minecraft.network.chat.Component;

/** Small pixel controls in GUI units. Key glyphs are independent of their translated captions. */
abstract class AimHud extends ControlScreen {
    private static final Component AIM = Component.translatable("message.floodlamps.move");
    private static final Component DONE = Component.translatable("message.floodlamps.exit");
    private static final Component ESC = Component.literal("Esc");
    protected static final int INK = 0xFFF3F7FA;
    protected static final int AMBER = 0xFFFFC661;
    private static final int DARK = 0xFF22303F;
    private final long entered = System.nanoTime();
    private long wheel;
    private double direction;

    protected final void spin(double distance) {
        wheel = System.nanoTime();
        direction = Math.signum(distance);
    }

    protected final void drawHints(Aim current) {
        int mid = width / 2;
        int y = height - 46;
        long now = System.nanoTime();
        double elapsed = (now - entered) / 1e9;
        double hint = wheel == 0 && elapsed < 2 ? Math.sin(Math.PI * elapsed) : 0;
        double motion = wheel == 0 ? hint : direction * Math.max(0, 1 - (now - wheel) / 350e6);
        int aim = 32 + font.width(AIM);
        int aperture = 47 + font.width("110°");
        int span = aim + 17 + aperture + 17 + exitWidth(DONE);
        int x = mid - span / 2;
        panel(x - 7, y - 5, span + 14, 27);
        mouse(x, y);
        arrows(x + 21, y + 8);
        label(AIM, x + 32, y + 4, INK);
        x = divider(x + aim, y);
        drawWheel(x, y, motion);
        drawPool(x + 33, y + 8, hint, current.width());
        label(Component.literal(Math.round(current.width()) + "°"), x + 47, y + 4, 0xFFFFD98A);
        x = divider(x + aperture, y);
        exitKey(x, y, DONE);
        rect(mid - 3, height / 2, 7, 1, 0x99000000);
        rect(mid, height / 2 - 3, 1, 7, 0x99000000);
    }

    protected final void panel(int x, int y, int w, int h) {
        rect(x + 1, y, w - 2, 1, 0xCF415062);
        rect(x, y + 1, w, h - 2, 0xDE0E141B);
        rect(x + 1, y + h - 1, w - 2, 1, 0xCC06090C);
    }

    private int divider(int x, int y) {
        rect(x + 8, y + 2, 1, 13, 0xFF485666);
        return x + 17;
    }

    protected final int exitWidth(Component caption) {
        return font.width(ESC) + 13 + font.width(caption);
    }

    protected final void exitKey(int x, int y, Component caption) {
        int w = font.width(ESC) + 8;
        rect(x + 1, y, w - 2, 16, INK);
        rect(x, y + 1, w, 14, INK);
        rect(x + 1, y + 1, w - 2, 12, DARK);
        rect(x + 1, y + 14, w - 2, 2, 0xFF90A2B3);
        label(ESC, x + 4, y + 3, 0xFFFFD98A);
        label(caption, x + w + 5, y + 4, INK);
    }

    private void mouse(int x, int y) {
        rect(x + 2, y, 8, 17, INK);
        rect(x, y + 2, 12, 13, INK);
        rect(x + 1, y + 3, 10, 11, DARK);
        rect(x + 3, y + 1, 6, 15, DARK);
        rect(x + 1, y + 8, 10, 1, INK);
        rect(x + 5, y + 1, 2, 7, INK);
    }

    private void arrows(int x, int y) {
        rect(x - 5, y, 11, 1, AMBER);
        rect(x, y - 5, 1, 11, AMBER);
        for (int i = 1; i <= 2; i++) {
            for (int sign = -1; sign <= 1; sign += 2) {
                rect(x + sign * i, y - 5 + i, 1, 1, AMBER);
                rect(x + sign * i, y + 5 - i, 1, 1, AMBER);
                rect(x - 5 + i, y + sign * i, 1, 1, AMBER);
                rect(x + 5 - i, y + sign * i, 1, 1, AMBER);
            }
        }
    }

    private void drawWheel(int x, int y, double motion) {
        mouse(x, y);
        rect(x + 4, y + 1, 4, 9, DARK);
        rect(x + 5, y + 2, 2, 7, AMBER);
        rect(x + 5, y + 5 - (int) Math.round(motion * 3), 2, 1, 0xFF65412A);
        for (int sign : new int[]{-1, 1}) {
            int color = motion * sign < 0 ? AMBER : INK;
            rect(x + 18, y + (sign < 0 ? 5 : 8), 1, 4, color);
            rect(x + 17, y + 8 + sign * 4, 1, 1, color);
            rect(x + 16, y + 8 + sign * 5, 1, 1, color);
            rect(x + 14, y + 8 + sign * 6, 4, 1, color);
            rect(x + 14, y + (sign < 0 ? 2 : 11), 1, 4, color);
        }
    }

    private void drawPool(int x, int y, double hint, float aperture) {
        double fraction = (aperture - Aim.MIN_WIDTH) / (Aim.MAX_WIDTH - Aim.MIN_WIDTH);
        int radius = (int) Math.round(2 + 6 * Math.max(0, Math.min(1, fraction - hint * .38)));
        for (int row = -radius; row <= radius; row++) {
            int r = (int) Math.sqrt(radius * radius - row * row);
            rect(x - r, y + row, 2 * r + 1, 1, 0xFFFFD98A);
            if (r > 1) {
                rect(x - r + 1, y + row, 2 * r - 1, 1, 0xFFFFF3C3);
            }
        }
    }
}
