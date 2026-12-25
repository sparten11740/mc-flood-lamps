package dev.floodlamps.client;

import dev.floodlamps.mc.AimMessage;
import dev.floodlamps.mc.LampEntity;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;

/** Keep the optional API behind the loader check. Schematic previews never light the active world. */
public final class LampClient {
    private LampClient() {
    }

    public static void start(boolean installed, boolean commands, Consumer<AimMessage> send) {
        if (commands) {
            try {
                LampCommands.register();
            } catch (LinkageError incompatible) {
                org.slf4j.LoggerFactory.getLogger(dev.floodlamps.FloodLamps.MOD_ID)
                    .warn("Skipping lamp commands on an incompatible scripting API", incompatible);
            }
        }
        LampEntity.installEditor(lamp -> AimScreen.open(lamp, send));
        if (installed && Beam.available()) {
            LampEntity.install(world -> world == Minecraft.getInstance().level ? new Beam(world) : null);
        }
    }
}
