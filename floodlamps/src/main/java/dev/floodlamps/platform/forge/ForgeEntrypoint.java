package dev.floodlamps.platform.forge;

import dev.floodlamps.FloodLamps;
import dev.floodlamps.mc.AimMessage;
import dev.floodlamps.mc.LampEntity;
import dev.floodlamps.mc.client.FixtureRenderer;
import dev.floodlamps.client.LampClient;
import dev.floodlamps.platform.forgelike.ForgeRegistration;
import dev.floodlamps.mc.FloodLampBlock;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

/** The no-argument constructor also runs on NeoForge 47.1. */
@Mod(FloodLamps.MOD_ID)
public final class ForgeEntrypoint {
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        FloodLampBlock.id("aim"), () -> "1", "1"::equals, "1"::equals);

    public ForgeEntrypoint() {
        CHANNEL.registerMessage(0, AimMessage.class, AimMessage::write, AimMessage::read, ForgeEntrypoint::receive,
            java.util.Optional.of(NetworkDirection.PLAY_TO_SERVER));
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ForgeRegistration.init("Forge", bus);
        if (FMLEnvironment.dist.isClient()) {
            bus.addListener(Client::setup);
            bus.addListener(Client::register);
        }
    }

    private static void receive(AimMessage message,
        java.util.function.Supplier<net.minecraftforge.network.NetworkEvent.Context> supplier) {
        var context = supplier.get();
        var sender = context.getSender();
        if (sender != null) {
            context.enqueueWork(() -> message.apply(sender));
        }
        context.setPacketHandled(true);
    }

    /** Delay loading client classes until distribution selection. */
    private static final class Client {
        static void register(net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(LampEntity.type(), FixtureRenderer::new);
        }

        static void setup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> LampClient.start(ModList.get().isLoaded("luminel"),
                ModList.get().isLoaded("blockpilot"), CHANNEL::sendToServer));
        }
    }
}
