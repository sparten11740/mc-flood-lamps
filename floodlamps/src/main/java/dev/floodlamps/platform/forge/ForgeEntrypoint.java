package dev.floodlamps.platform.forge;

import dev.floodlamps.FloodLamps;
import dev.floodlamps.platform.forgelike.ForgeRegistration;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/** The no-argument constructor also runs on NeoForge 47.1. */
@Mod(FloodLamps.MOD_ID)
public final class ForgeEntrypoint {
    public ForgeEntrypoint() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ForgeRegistration.init("Forge", bus);
    }
}
