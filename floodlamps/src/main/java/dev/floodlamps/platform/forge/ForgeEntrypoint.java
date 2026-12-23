package dev.floodlamps.platform.forge;

import dev.floodlamps.FloodLamps;
import dev.floodlamps.client.LampClient;
import dev.floodlamps.platform.forgelike.ForgeRegistration;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

/** The no-argument constructor also runs on NeoForge 47.1. */
@Mod(FloodLamps.MOD_ID)
public final class ForgeEntrypoint {
    public ForgeEntrypoint() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ForgeRegistration.init("Forge", bus);
        if (FMLEnvironment.dist.isClient()) {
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
