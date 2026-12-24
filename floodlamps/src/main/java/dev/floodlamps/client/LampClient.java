package dev.floodlamps.client;

import dev.floodlamps.mc.AimMessage;
import dev.floodlamps.mc.LampEntity;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;

/** Keep the optional API behind the loader check. Schematic previews never light the active world. */
public final class LampClient {
    private LampClient() {
    }

    public static void start(boolean installed, Consumer<AimMessage> send) {
        LampEntity.installEditor(lamp -> AimScreen.open(lamp, send));
        if (installed && Beam.available()) {
            LampEntity.install(world -> world == Minecraft.getInstance().level ? new Beam(world) : null);
        }
    }
}
