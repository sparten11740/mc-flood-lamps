package dev.floodlamps.mc.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
//? if >=1.21.11 {
/*import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
*///?}
//? if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} else
import net.minecraft.client.gui.GuiGraphics;

/** Keep the game ticking while routing mouse gestures exclusively to the fixture. */
public abstract class ControlScreen extends Screen {
    private boolean captured;
    private boolean backHeld;
    private boolean heldEscape;
    private boolean hudWasHidden;
    //? if >=26.3 {
    /*private final java.nio.FloatBuffer dx = org.lwjgl.BufferUtils.createFloatBuffer(1);
    private final java.nio.FloatBuffer dy = org.lwjgl.BufferUtils.createFloatBuffer(1);
    *///?} else {
    private double lastX;
    private double lastY;
    private double releaseX;
    private double releaseY;
    private boolean warping;
    //?}

    protected ControlScreen() {
        super(Component.translatable("message.floodlamps.aim"));
    }

    protected final void show(Minecraft game) {
        //? if >=26.2 {
        /*game.gui.setScreen(this);
        *///?} else
        game.setScreen(this);
    }

    @Override
    public final boolean isPauseScreen() {
        return false;
    }

    // The background pass in recent screen wrappers applies blur before the controls are drawn.
    //? if >=26.4 {
    /*@Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
    }
    *///?} else if >=26.1 {
    /*@Override
    public void extractBackground(GuiGraphicsExtractor graphics, int x, int y, float ticks) {
    }
    *///?} else if >=1.21 {
    @Override
    public void renderBackground(GuiGraphics graphics, int x, int y, float ticks) {
    }
    //?}

    private void capture(boolean active) {
        var window = minecraft.getWindow();
        // Match the integer center cached by MouseHandler.releaseMouse even on odd-sized windows.
        int x = window.getScreenWidth() / 2;
        int y = window.getScreenHeight() / 2;
        //? if >=26.3 {
        /*if (active) {
            InputConstants.grabMouse(window, x, y);
            org.lwjgl.sdl.SDLMouse.SDL_GetRelativeMouseState(dx, dy);
        } else {
            InputConstants.releaseMouse(window, x, y);
        }
        *///?} else {
        // The handler can still report the last tile position while the cursor is being centered.
        releaseX = minecraft.mouseHandler.xpos();
        releaseY = minecraft.mouseHandler.ypos();
        warping = active && (releaseX != x || releaseY != y);
        // GLFW_CURSOR_DISABLED / GLFW_CURSOR_NORMAL. Leave vanilla's player-look state untouched.
        //? if >=1.21.11 {
        /*InputConstants.grabOrReleaseMouse(window, active ? 0x34003 : 0x34001, x, y);
        *///?} else
        InputConstants.grabOrReleaseMouse(window.getWindow(), active ? 0x34003 : 0x34001, x, y);
        lastX = x;
        lastY = y;
        //?}
        captured = active;
    }

    @Override
    protected void init() {
        if (!captured && !browsing()) {
            // Minecraft still draws the player's hands when our first-person camera is on the lamp.
            hudWasHidden = hideHud(true);
            capture(true);
        }
    }

    private boolean hideHud(boolean hidden) {
        //? if >=26.2 {
        /*var hud = minecraft.gui.hud;
        boolean previous = hud.isHidden();
        if (previous != hidden) {
            hud.toggle();
        }
        *///?} else {
        boolean previous = minecraft.options.hideGui;
        minecraft.options.hideGui = hidden;
        //?}
        return previous;
    }

    @Override
    public void removed() {
        hideHud(hudWasHidden);
        if (captured) {
            capture(false);
        }
        super.removed();
    }

    protected abstract void turn(double horizontal, double vertical);
    protected abstract void scroll(double distance);
    protected abstract void saveOnExit();
    protected abstract void drawControls();
    protected abstract boolean browsing();
    protected abstract boolean openPicker();
    protected abstract void hover(double x, double y);
    protected abstract boolean choose(double x, double y);
    protected abstract void cancelPicker();

    protected final void backToAim() {
        cancelPicker();
        capture(true);
    }

    private void poll() {
        if (!captured || !minecraft.isWindowActive()) {
            return;
        }
        var options = minecraft.options;
        double k = options.sensitivity().get() * .6 + .2;
        double scale = k * k * k * 1.2;
        //? if >=26.3 {
        /*org.lwjgl.sdl.SDLMouse.SDL_GetRelativeMouseState(dx, dy);
        double x = dx.get(0), y = dy.get(0);
        *///?} else {
        if (warping && minecraft.mouseHandler.xpos() == releaseX && minecraft.mouseHandler.ypos() == releaseY) {
            return;
        }
        warping = false;
        double x = minecraft.mouseHandler.xpos() - lastX;
        double y = minecraft.mouseHandler.ypos() - lastY;
        lastX += x;
        lastY += y;
        //?}
        if (x != 0 || y != 0) {
            //? if >=1.21.11 {
            /*turn(x * scale * (options.invertMouseX().get() ? -1 : 1),
                y * scale * (options.invertMouseY().get() ? 1 : -1));
            *///?} else
            turn(x * scale, y * scale * (options.invertYMouse().get() ? 1 : -1));
        }
    }

    private boolean sneakModifier() {
        //? if forgelike {
        return dev.floodlamps.platform.forgelike.client.KeyModifiers.active(minecraft.options.keyShift);
        //?} else
        /*return true;*/
    }

    // Other screens can also call onClose. Only backing out deliberately should submit an edit.
    @Override
    //? if >=1.21.11 {
    /*public boolean keyPressed(KeyEvent event) {
        boolean escape = event.isEscape();
        if (!escape && !minecraft.options.keyShift.matches(event)) {
            return super.keyPressed(event);
        }
    *///?} else {
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        boolean escape = key == InputConstants.KEY_ESCAPE;
        if (!escape && !minecraft.options.keyShift.matches(key, scanCode)) {
            return super.keyPressed(key, scanCode, modifiers);
        }
    //?}
        if (!backHeld && (escape || sneakModifier())) {
            backHeld = true;
            heldEscape = escape;
            back();
        }
        return true;
    }

    private void back() {
        if (browsing()) {
            backToAim();
        } else if (captured) {
            poll();
            saveOnExit();
            onClose();
        }
    }

    @Override
    //? if >=1.21.11 {
    /*public boolean keyReleased(KeyEvent event) {
        boolean escape = event.isEscape();
        if (!escape && !minecraft.options.keyShift.matches(event)) {
            return super.keyReleased(event);
        }
    *///?} else {
    public boolean keyReleased(int key, int scanCode, int modifiers) {
        boolean escape = key == InputConstants.KEY_ESCAPE;
        if (!escape && !minecraft.options.keyShift.matches(key, scanCode)) {
            return super.keyReleased(key, scanCode, modifiers);
        }
    //?}
        if (heldEscape == escape) {
            backHeld = false;
        }
        return true;
    }

    @Override
    public void mouseMoved(double x, double y) {
        if (browsing()) {
            hover(x, y);
        }
    }

    @Override
    //? if >=1.21.11 {
    /*public boolean mouseClicked(MouseButtonEvent event, boolean twice) {
        int button = event.button();
        boolean sneak = minecraft.options.keyShift.matchesMouse(event);
        double x = event.x(), y = event.y();
    *///?} else {
    public boolean mouseClicked(double x, double y, int button) {
        boolean sneak = minecraft.options.keyShift.matchesMouse(button);
    //?}
        boolean reserved = button == InputConstants.MOUSE_BUTTON_LEFT || button == InputConstants.MOUSE_BUTTON_RIGHT;
        if (sneak && !reserved && sneakModifier()) {
            back();
        } else if (browsing()) {
            if (button == InputConstants.MOUSE_BUTTON_LEFT && choose(x, y)) {
                capture(true);
            }
        } else if (captured && button == InputConstants.MOUSE_BUTTON_RIGHT) {
            poll();
            if (openPicker()) {
                capture(false);
            }
        }
        return true;
    }

    @Override
    //? if >=1.21 {
    public boolean mouseScrolled(double x, double y, double horizontal, double delta) {
    //?} else
    /*public boolean mouseScrolled(double x, double y, double delta) {*/
        if (captured) {
            scroll(delta);
        }
        return true;
    }

    //? if >=26.1 {
    /*private GuiGraphicsExtractor current;
    *///?} else
    private GuiGraphics current;

    @Override
    //? if >=26.4 {
    /*public void extractRenderState(GuiGraphicsExtractor graphics) {
    *///?} else if >=26.1 {
    /*public void extractRenderState(GuiGraphicsExtractor graphics, int x, int y, float ticks) {
    *///?} else {
    public void render(GuiGraphics graphics, int x, int y, float ticks) {
    //?}
        //? if >=26.2 {
        /*// The camera was extracted already but the renderer still needs this frame's spotlight.
        // Sample before the next camera update so neither one leads the other.
        if (captured) {
            minecraft.schedule(this::pollNextFrame);
        }
        *///?} else
        poll();
        current = graphics;
        drawControls();
        current = null;
    }

    //? if >=26.2 {
    /*private void pollNextFrame() {
        if (minecraft.gui.screen() == this) {
            poll();
        }
    }
    *///?}

    protected final void rect(int x, int y, int w, int h, int color) {
        current.fill(x, y, x + w, y + h, color);
    }

    protected final void label(Component text, int x, int y, int color) {
        //? if >=26.1 {
        /*current.text(font, text, x, y, color);
        *///?} else
        current.drawString(font, text, x, y, color);
    }
}
