package dev.floodlamps.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.floodlamps.Aim;
import dev.floodlamps.Stencil;
import org.junit.jupiter.api.Test;

/** Match click and preview bounds exactly, including narrow windows, longer translations and tile gutters. */
final class MaskPickerTest {
    private static final Aim SAVED = new Aim(14, -9, 50, Stencil.STAR);

    @Test
    void previewRevertsInGapsAndDoesNotOverwriteTheSelection() {
        var menu = new MaskPicker(SAVED, 320, 240, 56, 49, 88);
        assertNull(menu.choice(menu.x(1), menu.top));
        assertEquals(SAVED.withStencil(Stencil.BAT), menu.hover(menu.x(1), menu.top));
        assertEquals(Stencil.BAT, menu.choice(menu.x(1), menu.top));
        assertNull(menu.choice(menu.x(0), menu.top));
        assertNull(menu.hover(menu.x(1) + 1, menu.top));
        assertEquals(SAVED, menu.hover(menu.x(1) - 1, menu.top));
        assertNull(menu.hovered());
        assertEquals(SAVED.withStencil(Stencil.NONE), menu.hover(menu.x(0), menu.top));
        assertSame(SAVED, menu.selected);
    }

    @Test
    void translatedChoicesFitAndHaveSeparateClickTargets() {
        for (int width : new int[]{288, 320, 431, 960}) {
            var menu = new MaskPicker(SAVED, width, 240, 56, 49, 88);
            assertTrue(menu.left >= menu.side + 7 && menu.left + menu.span + menu.side + 7 <= width);
            assertEquals(width >= 431, menu.side > 0);
            for (int i = 0; i < MaskPicker.CHOICES.size(); i++) {
                int x = menu.x(i);
                assertEquals(MaskPicker.CHOICES.get(i), menu.hit(x + menu.cell - .1, menu.top + .1));
                assertNull(menu.hit(x + menu.cell, menu.top));
                assertNull(menu.hit(x, menu.top + MaskPicker.HEIGHT));
            }
        }
    }

    @Test
    void controlsLeaveTheCenterClearAtTheLargestGuiScale() {
        var menu = new MaskPicker(SAVED, 320, 240, 26, 34, 88);
        assertTrue(menu.shortHint);
        assertTrue(menu.side >= 34);
        assertTrue(menu.top - 6 >= 180);
        assertTrue(menu.top + MaskPicker.HEIGHT < 240);
        var wide = new MaskPicker(SAVED, 640, 360, 26, 34, 88);
        assertTrue(!wide.shortHint && wide.side >= 88);
    }
}
