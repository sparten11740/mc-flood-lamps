package dev.floodlamps.client;

import dev.floodlamps.Aim;
import dev.floodlamps.mc.AimMessage;
import dev.floodlamps.mc.LampEntity;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;

/** Backing out keeps the current settings. Interrupted edits stay local and are discarded. */
final class AimScreen extends AimHud {
    private final LampEntity lamp;
    private final Aim original;
    private final Consumer<AimMessage> send;
    private Aim current;
    private AimView camera;
    private int age;
    private MaskPicker picker;

    static void open(LampEntity lamp, Consumer<AimMessage> send) {
        var game = Minecraft.getInstance();
        if (game.level == lamp.getLevel() && game.player != null && game.getCameraEntity() == game.player) {
            new AimScreen(lamp, send).show(game);
        }
    }

    private AimScreen(LampEntity lamp, Consumer<AimMessage> send) {
        this.lamp = lamp;
        this.send = send;
        original = lamp.aim();
        current = original;
    }

    @Override
    protected void init() {
        super.init();
        if (camera == null) {
            camera = new AimView(minecraft, lamp);
        } else if (browsing()) {
            lamp.preview(current);
            picker = layout(current);
        }
    }

    private boolean valid() {
        var player = minecraft.player;
        return age < AimMessage.TIMEOUT && minecraft.level == lamp.getLevel() && player != null && player.isAlive()
            && minecraft.isWindowActive() && !lamp.isRemoved() && camera.attached() && lamp.aim().equals(original)
            && player.getMainHandItem().isEmpty() && AimMessage.withinReach(player, lamp.getBlockPos());
    }

    @Override
    public void tick() {
        age++;
        if (!valid()) {
            onClose();
        } else if (browsing() && !LampClient.supportsMasks()) {
            backToAim();
        }
    }

    @Override
    protected void turn(double right, double up) {
        current = current.move(right, up, lamp.vertical());
        lamp.preview(current);
        camera.move(current);
    }

    @Override
    protected void scroll(double distance) {
        spin(distance);
        current = current.widen(-distance * 2);
        lamp.preview(current);
    }

    @Override
    protected boolean browsing() {
        return picker != null;
    }

    @Override
    protected boolean openPicker() {
        if (!valid() || !LampClient.supportsMasks()) {
            return false;
        }
        picker = layout(current);
        return true;
    }

    @Override
    protected void hover(double x, double y) {
        Aim preview = picker.hover(x, y);
        if (preview != null) {
            lamp.preview(preview);
        }
    }

    @Override
    protected boolean choose(double x, double y) {
        var choice = picker.choice(x, y);
        if (choice == null || !valid() || !LampClient.supportsMasks()) {
            return false;
        }
        current = current.withStencil(choice);
        lamp.preview(current);
        picker = null;
        return true;
    }

    @Override
    protected void cancelPicker() {
        lamp.preview(current);
        picker = null;
    }

    @Override
    protected void saveOnExit() {
        if (valid() && !current.equals(original)) {
            send.accept(new AimMessage(lamp.getBlockPos(), current));
            lamp.awaitUpdate(current);
        }
    }

    @Override
    public void removed() {
        lamp.preview(null);
        if (camera != null) {
            camera.restore();
            camera = null;
        }
        super.removed();
    }

    @Override
    protected void drawControls() {
        if (browsing()) {
            drawPicker(picker);
        } else {
            drawHints(current, LampClient.supportsMasks());
        }
    }
}
