package dev.floodlamps.platform.fabric.client;

import dev.floodlamps.client.LampClient;
import dev.floodlamps.mc.AimMessage;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

/** Client-only renderer discovery. */
public final class FabricClientEntrypoint implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        //? if <1.21.2
        LegacyLensModel.register();
        LampClient.start(FabricLoader.getInstance().isModLoaded("luminel"), FabricClientEntrypoint::send);
    }

    private static void send(AimMessage message) {
        //? if >=1.21 {
        ClientPlayNetworking.send(message);
        //?} else {
        /*var buffer = net.fabricmc.fabric.api.networking.v1.PacketByteBufs.create();
        message.write(buffer);
        ClientPlayNetworking.send(dev.floodlamps.mc.FloodLampBlock.id("aim"), buffer);
        *///?}
    }
}
