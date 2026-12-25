package dev.floodlamps.platform.neoforge;

import dev.floodlamps.FloodLamps;
import dev.floodlamps.mc.AimMessage;
import dev.floodlamps.mc.LampEntity;
import dev.floodlamps.mc.client.FixtureRenderer;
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
        bus.addListener((net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent event) ->
            event.registrar("2").playToServer(AimMessage.TYPE, AimMessage.CODEC, (message, context) ->
                context.enqueueWork(() -> message.apply((net.minecraft.server.level.ServerPlayer) context.player()))));
        if (dist.isClient()) {
            bus.addListener(Client::setup);
            //? if >=26.4 {
            /*Client.register(bus);
            *///?} else
            bus.addListener(Client::register);
        }
    }

    /** Delay loading client classes until distribution selection. */
    private static final class Client {
        //? if >=26.4 {
        /*static void register(IEventBus bus) {
            var renderers = net.neoforged.neoforge.client.registries.DependentDeferredRegister
                .createBlockEntityRenderers(FloodLamps.MOD_ID);
            renderers.register(FloodLamps.LAMP, () -> FixtureRenderer.provider());
            renderers.register(bus);
        }
        *///?} else {
        static void register(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(LampEntity.type(), FixtureRenderer::new);
        }
        //?}

        static void setup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> LampClient.start(ModList.get().isLoaded("luminel"),
                ModList.get().isLoaded("blockpilot"), Client::send));
        }

        static void send(AimMessage message) {
            //? if >=1.21.11 {
            /*net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(message);
            *///?} else
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(message);
        }
    }
}
