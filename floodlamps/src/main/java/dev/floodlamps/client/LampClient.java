package dev.floodlamps.client;

import dev.floodlamps.Optics;
import dev.floodlamps.mc.AimMessage;
import dev.floodlamps.mc.LampEntity;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;

/** Keep the optional API behind the loader check. Schematic previews never light the active world. */
public final class LampClient {
    private static boolean renderer;

    static boolean supportsMasks() {
        return renderer && Beam.supportsMasks();
    }

    static int sightRange() {
        return renderer && Beam.supportsFarReach() ? Optics.FAR_REACH : Optics.STANDARD_REACH;
    }

    private LampClient() {
    }

    public static void start(boolean installed, boolean commands, Consumer<AimMessage> send) {
        start(installed, commands, send, () -> true);
    }

    public static void start(boolean installed, boolean commands, Consumer<AimMessage> send, BooleanSupplier canSend) {
        if (commands) {
            try {
                LampCommands.register();
            } catch (LinkageError incompatible) {
                org.slf4j.LoggerFactory.getLogger(dev.floodlamps.FloodLamps.MOD_ID)
                    .warn("Skipping lamp commands on an incompatible scripting API", incompatible);
            }
        }
        LampEntity.installEditor(lamp -> {
            if (canSend.getAsBoolean()) {
                AimScreen.open(lamp, send);
            }
        });
        renderer = installed && Beam.available();
        if (renderer) {
            LampEntity.install(world -> world == Minecraft.getInstance().level ? new Beam(world) : null);
        }
    }
}
