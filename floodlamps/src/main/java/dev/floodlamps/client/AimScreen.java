package dev.floodlamps.client;

import dev.floodlamps.Aim;
import dev.floodlamps.mc.AimMessage;
import dev.floodlamps.mc.LampEntity;
import dev.floodlamps.mc.client.ControlScreen;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** An edit is local until the second click. Closing for any other reason discards the preview. */
final class AimScreen extends ControlScreen {
    private final LampEntity lamp;
    private final Aim original;
    private final Consumer<AimMessage> send;
    private final long entered = System.nanoTime();
    private Aim current;
    private AimView camera;
    private int age;
    private long wheel;
    private double direction;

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
        }
    }

    private boolean valid() {
        var player = minecraft.player;
        return age < AimMessage.TIMEOUT && minecraft.level == lamp.getLevel() && player != null && player.isAlive()
            && minecraft.isWindowActive() && !lamp.isRemoved() && camera.attached() && lamp.aim().equals(original)
            && player.getMainHandItem().isEmpty() && player.getEyePosition().distanceToSqr(
                net.minecraft.world.phys.Vec3.atCenterOf(lamp.getBlockPos())) <= 36;
    }

    @Override
    public void tick() {
        age++;
        if (!valid()) {
            onClose();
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
        wheel = System.nanoTime();
        direction = Math.signum(distance);
        current = current.widen(-distance * 2);
        lamp.preview(current);
    }

    @Override
    protected void confirm() {
        if (valid() && !current.equals(original)) {
            send.accept(new AimMessage(lamp.getBlockPos(), current));
        }
        onClose();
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
        int mid = width / 2;
        int y = height - 46;
        long now = System.nanoTime();
        double elapsed = (now - entered) / 1e9;
        double hint = wheel == 0 && elapsed < 2 ? Math.sin(Math.PI * elapsed) : 0;
        double motion = wheel == 0 ? hint : direction * Math.max(0, 1 - (now - wheel) / 350e6);
        var set = Component.translatable("message.floodlamps.set");
        int span = 88 + font.width(set);
        int x = mid - span / 2;
        rect(x - 5, y - 4, span + 10, 25, 0xCC0E141B);
        drawWheel(x, y, motion);
        drawPool(x + 33, y + 8, hint);
        label(Component.literal(Math.round(current.width()) + "°"), x + 47, y + 4, 0xFFFFD98A);
        label(set, x + 86, y + 4, 0xFFFFFFFF);
        rect(mid - 3, height / 2, 7, 1, 0x99000000);
        rect(mid, height / 2 - 3, 1, 7, 0x99000000);
    }

    private void drawWheel(int x, int y, double motion) {
        int ink = 0xFFFFFFFF;
        int amber = 0xFFFFC661;
        rect(x + 2, y, 8, 17, ink);
        rect(x, y + 2, 12, 13, ink);
        rect(x + 1, y + 3, 10, 11, 0xFF22303F);
        rect(x + 3, y + 1, 6, 15, 0xFF22303F);
        rect(x + 5, y + 2, 2, 7, amber);
        rect(x + 5, y + 5 - (int) Math.round(motion * 3), 2, 1, 0xFF65412A);
        for (int sign : new int[]{-1, 1}) {
            int color = motion * sign < 0 ? amber : ink;
            rect(x + 18, y + (sign < 0 ? 5 : 8), 1, 4, color);
            rect(x + 17, y + 8 + sign * 4, 1, 1, color);
            rect(x + 16, y + 8 + sign * 5, 1, 1, color);
            rect(x + 14, y + 8 + sign * 6, 4, 1, color);
            rect(x + 14, y + (sign < 0 ? 2 : 11), 1, 4, color);
        }
    }

    private void drawPool(int x, int y, double hint) {
        double fraction = (current.width() - Aim.MIN_WIDTH) / (Aim.MAX_WIDTH - Aim.MIN_WIDTH);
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
