package dev.floodlamps.platform.fabric.client;

import dev.floodlamps.client.LampClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

/** Client-only renderer discovery. */
public final class FabricClientEntrypoint implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        //? if <1.21.2
        LegacyLensModel.register();
        LampClient.start(FabricLoader.getInstance().isModLoaded("luminel"));
    }
}
