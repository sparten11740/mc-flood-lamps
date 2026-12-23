package dev.floodlamps.platform.neoforge;

import dev.floodlamps.FloodLamps;
import dev.floodlamps.client.LampClient;
import dev.floodlamps.platform.forgelike.ForgeRegistration;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/** NeoForge supplies the mod bus and distribution. */
@Mod(FloodLamps.MOD_ID)
public final class NeoForgeEntrypoint {
    public NeoForgeEntrypoint(IEventBus bus, Dist dist) {
        ForgeRegistration.init("NeoForge", bus);
        if (dist.isClient()) {
            bus.addListener(Client::setup);
        }
    }

    /** Delay loading client classes until distribution selection. */
    private static final class Client {
        static void setup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> LampClient.start(ModList.get().isLoaded("luminel")));
        }
    }
}
