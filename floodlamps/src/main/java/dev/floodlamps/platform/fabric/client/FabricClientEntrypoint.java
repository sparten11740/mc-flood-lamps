package dev.floodlamps.platform.fabric.client;

import dev.floodlamps.client.LampClient;
import dev.floodlamps.mc.AimMessage;
import dev.floodlamps.mc.LampEntity;
import dev.floodlamps.mc.client.FixtureRenderer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

/** Client-only renderer discovery. */
public final class FabricClientEntrypoint implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        //? if >=26.4 {
        /*net.minecraft.core.Registry.register(
            net.minecraft.client.core.registries.BuiltInClientRegistries.BLOCK_ENTITY_RENDERER,
            dev.floodlamps.mc.FloodLampBlock.id(dev.floodlamps.FloodLamps.LAMP), FixtureRenderer.provider());
        *///?} else {
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers
            .register(LampEntity.type(), FixtureRenderer::new);
        //?}
        var loader = FabricLoader.getInstance();
        LampClient.start(loader.isModLoaded("luminel"), loader.isModLoaded("blockpilot"),
            FabricClientEntrypoint::send, FabricClientEntrypoint::canSend);
    }

    private static boolean canSend() {
        //? if >=1.21 {
        return ClientPlayNetworking.canSend(AimMessage.TYPE);
        //?} else
        /*return ClientPlayNetworking.canSend(dev.floodlamps.mc.FloodLampBlock.id(AimMessage.CHANNEL));*/
    }

    private static void send(AimMessage message) {
        //? if >=1.21 {
        ClientPlayNetworking.send(message);
        //?} else {
        /*var buffer = net.fabricmc.fabric.api.networking.v1.PacketByteBufs.create();
        message.write(buffer);
        ClientPlayNetworking.send(dev.floodlamps.mc.FloodLampBlock.id(AimMessage.CHANNEL), buffer);
        *///?}
    }
}
