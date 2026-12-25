package dev.floodlamps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;
import org.junit.jupiter.api.Test;

/** Dyes, script inputs and mechanical adjustments cannot silently remove a selected mask. */
final class StencilTest {
    @Test
    void preserveSelectionAcrossEdits() {
        for (var stencil : Stencil.values()) {
            var choice = Aim.original(0).withStencil(stencil);
            var moved = choice.move(10, -5, false).widen(-24);
            var settings = LampSettings.load(moved, true, "red");
            var scripted = settings.edit(Map.of("color", "blue", "pan", 38), false);
            assertEquals(stencil, scripted.aim().stencil());
            assertEquals(stencil, Stencil.named(stencil.id()));
        }
    }

    @Test
    void loadOldTagsAndRejectUntrustedTexturePaths() {
        assertEquals(Stencil.NONE, Stencil.load(""));
        assertEquals(Stencil.NONE, Stencil.load("unknown"));
        assertThrows(IllegalArgumentException.class, () -> Stencil.named("other:arbitrary.png"));
    }
}
