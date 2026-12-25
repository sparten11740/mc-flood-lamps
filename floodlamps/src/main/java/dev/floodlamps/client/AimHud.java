package dev.floodlamps.client;

import dev.floodlamps.Aim;
import dev.floodlamps.Stencil;
import dev.floodlamps.mc.client.ControlScreen;
import java.util.Map;
import net.minecraft.network.chat.Component;

/** Small pixel controls in GUI units. Key glyphs are independent of their translated captions. */
abstract class AimHud extends ControlScreen {
    private static final Component AIM = Component.translatable("message.floodlamps.move");
    private static final Component MASKS = Component.translatable("message.floodlamps.masks");
    private static final Component BACK = Component.translatable("message.floodlamps.back");
    private static final Component SELECT = Component.translatable("message.floodlamps.select");
    private static final Map<Stencil, Component> NAMES = Map.of(
        Stencil.NONE, Component.translatable("message.floodlamps.none"),
        Stencil.BAT, Component.translatable("message.floodlamps.flight"),
        Stencil.STAR, Component.translatable("message.floodlamps.star"),
        Stencil.HEART, Component.translatable("message.floodlamps.heart"));
    private static final Component DONE = Component.translatable("message.floodlamps.exit");
    private static final Component ESC = Component.literal("Esc");
    private Component exitKeys = ESC;
    protected static final int INK = 0xFFF3F7FA;
    protected static final int AMBER = 0xFFFFC661;
    private static final int DARK = 0xFF22303F;
    private final long entered = System.nanoTime();
    private long wheel;
    private double direction;

    @Override
    protected void init() {
        super.init();
        var sneak = minecraft.options.keyShift;
        var keys = ESC.copy().append(" / ").append(sneak.getTranslatedKeyMessage());
        var binding = sneak.saveString();
        boolean reserved = binding.equals("key.mouse.left") || binding.equals("key.mouse.right");
        exitKeys = sneak.isUnbound() || reserved || font.width(keys) > 85 ? ESC : keys;
    }

    protected final void spin(double distance) {
        wheel = System.nanoTime();
        direction = Math.signum(distance);
    }

    protected final void drawHints(Aim current, boolean masks) {
        int mid = width / 2;
        int y = height - 46;
        long now = System.nanoTime();
        double elapsed = (now - entered) / 1e9;
        double hint = wheel == 0 && elapsed < 2 ? Math.sin(Math.PI * elapsed) : 0;
        double motion = wheel == 0 ? hint : direction * Math.max(0, 1 - (now - wheel) / 350e6);
        int aim = 32 + font.width(AIM);
        int aperture = 47 + font.width("110°");
        int slide = masks ? 18 + font.width(MASKS) + 17 : 0;
        int span = aperture + 17 + slide + exitWidth(DONE);
        boolean wide = width >= span + aim + 31;
        if (wide) {
            span += aim + 17;
        }
        int x = mid - span / 2;
        panel(x - 7, y - 5, span + 14, 27);
        if (wide) {
            mouse(x, y);
            arrows(x + 21, y + 8);
            label(AIM, x + 32, y + 4, INK);
            x = divider(x + aim, y);
        }
        drawWheel(x, y, motion);
        drawPool(x + 33, y + 8, hint, current.width());
        label(Component.literal(Math.round(current.width()) + "°"), x + 47, y + 4, 0xFFFFD98A);
        x = divider(x + aperture, y);
        if (masks) {
            button(x, y, true);
            label(MASKS, x + 18, y + 4, INK);
            x = divider(x + slide - 17, y);
        }
        exitKey(x, y, DONE);
        reticle(mid + 1, height / 2 + 1, 0xB0000000);
        reticle(mid, height / 2, 0xDCFFFFFF);
    }

    private void reticle(int x, int y, int color) {
        rect(x - 3, y, 7, 1, color);
        rect(x, y - 3, 1, 7, color);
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
        return font.width(exitKeys) + 13 + font.width(caption);
    }

    protected final void exitKey(int x, int y, Component caption) {
        keycap(x, y, exitKeys);
        label(caption, x + font.width(exitKeys) + 13, y + 4, INK);
    }

    private void keycap(int x, int y, Component keys) {
        int w = font.width(keys) + 8;
        rect(x + 1, y, w - 2, 16, INK);
        rect(x, y + 1, w, 14, INK);
        rect(x + 1, y + 1, w - 2, 12, DARK);
        rect(x + 1, y + 14, w - 2, 2, 0xFF90A2B3);
        label(keys, x + 4, y + 3, 0xFFFFD98A);
    }

    private void mouse(int x, int y) {
        rect(x + 2, y, 8, 17, INK);
        rect(x, y + 2, 12, 13, INK);
        rect(x + 1, y + 3, 10, 11, DARK);
        rect(x + 3, y + 1, 6, 15, DARK);
        rect(x + 1, y + 8, 10, 1, INK);
        rect(x + 5, y + 1, 2, 7, INK);
    }

    private void button(int x, int y, boolean right) {
        mouse(x, y);
        int edge = x + (right ? 7 : 1);
        rect(edge, y + 3, 4, 5, AMBER);
        rect(edge + (right ? 0 : 1), y + 2, 3, 1, AMBER);
        rect(edge + (right ? 0 : 2), y + 1, 2, 1, AMBER);
        rect(x + 5, y + 1, 2, 7, DARK);
        rect(x + 5, y + 3, 2, 4, INK);
    }

    protected final MaskPicker layout(Aim current) {
        int longest = 0;
        for (var caption : NAMES.values()) {
            longest = Math.max(longest, font.width(caption));
        }
        int hint = Math.max(font.width(ESC) + 8, Math.max(font.width(SELECT), font.width(BACK)));
        return new MaskPicker(current, width, height, longest, hint, font.width(exitKeys) + 8);
    }

    protected final void drawPicker(MaskPicker picker) {
        int left = picker.left;
        int top = picker.top;
        panel(left - picker.side - 7, top - 6, picker.span + 2 * picker.side + 14, height - top);
        for (int i = 0; i < MaskPicker.CHOICES.size(); i++) {
            Stencil item = MaskPicker.CHOICES.get(i);
            tile(picker, picker.x(i), item);
        }
        if (picker.side > 0) {
            int select = left - picker.side / 2 - 3;
            int back = left + picker.span + picker.side / 2 + 3;
            button(select - 6, top + 4, false);
            label(SELECT, select - font.width(SELECT) / 2, top + 24, INK);
            Component keys = picker.shortHint ? ESC : exitKeys;
            keycap(back - (font.width(keys) + 8) / 2, top + 5, keys);
            label(BACK, back - font.width(BACK) / 2, top + 24, INK);
            return;
        }
        int y = top + MaskPicker.HEIGHT + 7;
        button(left, y, false);
        label(SELECT, left + 18, y + 4, INK);
        exitKey(left + picker.span - exitWidth(BACK), y, BACK);
    }

    private void tile(MaskPicker picker, int x, Stencil item) {
        int y = picker.top;
        int w = picker.cell;
        int h = MaskPicker.HEIGHT;
        boolean selected = picker.selected.stencil() == item;
        boolean hovered = picker.hovered() == item;
        rect(x, y, w, h, hovered ? INK : selected ? AMBER : 0xFF485666);
        rect(x + 1, y + 1, w - 2, h - 2, hovered ? 0xFF344A5D : selected ? 0xFF443525 : DARK);
        if (selected) {
            rect(x + 1, y + h - 2, w - 2, 1, AMBER);
        }
        int color = selected || hovered ? AMBER : INK;
        drawIcon(x + w / 2, y + 13, item, color);
        var name = NAMES.get(item);
        label(name, x + (w - font.width(name)) / 2, y + 24, selected ? AMBER : INK);
    }

    // Pixel rows describe each half-width, from the top of the icon down.
    private static final int[] DISC = {2, 4, 5, 5, 6, 6, 6, 6, 6, 5, 5, 4, 2};
    private static final int[] HEART = {5, 6, 7, 7, 7, 7, 6, 5, 4, 3, 2, 1, 0};
    private static final int[] STAR = {0, 0, 1, 1, 2, 7, 6, 5, 4, 3, 4, 4, 4, 4};
    private static final int[] BAT = {6, 9, 11, 9, 9, 8, 8, 5, 5, 2, 1, 0};

    private void drawIcon(int x, int y, Stencil item, int color) {
        int[] rows = switch (item) {
            case NONE -> DISC;
            case BAT -> BAT;
            case STAR -> STAR;
            case HEART -> HEART;
        };
        for (int row = 0; row < rows.length; row++) {
            int r = rows[row];
            int gap = switch (item) {
                case NONE -> row < 2 || row > 10 ? -1 : DISC[row] - 2;
                case HEART -> 2 - row;
                case STAR -> row < 11 ? -1 : row - 10;
                case BAT -> row < 3 ? 5 - row : -1;
            };
            int top = y + row - rows.length / 2;
            if (gap < 0) {
                rect(x - r, top, r * 2 + 1, 1, color);
            } else {
                rect(x - r, top, r - gap, 1, color);
                rect(x + gap + 1, top, r - gap, 1, color);
            }
        }
        if (item == Stencil.BAT) {
            rect(x - 2, y - 5, 1, 3, color);
            rect(x + 2, y - 5, 1, 3, color);
            rect(x - 1, y - 4, 3, 2, color);
        }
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
