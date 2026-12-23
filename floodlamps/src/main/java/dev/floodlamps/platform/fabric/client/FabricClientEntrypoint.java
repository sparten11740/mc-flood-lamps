package dev.floodlamps.platform.fabric.client;

import dev.floodlamps.client.LampClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

/** Client-only renderer discovery. */
public final class FabricClientEntrypoint implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        LampClient.start(FabricLoader.getInstance().isModLoaded("luminel"));
    }
}
