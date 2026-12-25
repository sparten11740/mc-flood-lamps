package dev.floodlamps.client;

import dev.floodlamps.Aim;
import dev.floodlamps.Stencil;
import java.util.List;

/** A transient choice. A hover never mutates the selected slide or the server's copy. */
final class MaskPicker {
    static final List<Stencil> CHOICES = List.of(Stencil.NONE, Stencil.BAT, Stencil.STAR, Stencil.HEART);
    static final int GAP = 4;
    static final int HEIGHT = 38;
    final int cell;
    final int span;
    final int left;
    final int top;
    final Aim selected;
    private Stencil hovered;

    MaskPicker(Aim selected, int screenWidth, int screenHeight, int labelWidth) {
        this.selected = selected;
        cell = Math.min(Math.max(48, labelWidth + 10), (screenWidth - 28) / CHOICES.size());
        span = CHOICES.size() * (cell + GAP) - GAP;
        left = (screenWidth - span) / 2;
        top = screenHeight - 80;
    }

    int x(int index) {
        return left + index * (cell + GAP);
    }

    Stencil hit(double x, double y) {
        if (y < top || y >= top + HEIGHT) {
            return null;
        }
        for (int i = 0; i < CHOICES.size(); i++) {
            if (x >= x(i) && x < x(i) + cell) {
                return CHOICES.get(i);
            }
        }
        return null;
    }

    /** Ignore a cached click position from before the game released the aiming cursor. */
    Stencil choice(double x, double y) {
        return hovered != null && hovered == hit(x, y) ? hovered : null;
    }

    Stencil hovered() {
        return hovered;
    }

    Aim hover(double x, double y) {
        Stencil next = hit(x, y);
        if (next == hovered) {
            return null;
        }
        hovered = next;
        return next == null ? selected : selected.withStencil(next);
    }
}
