package dev.floodlamps.platform.fabric;

import dev.floodlamps.FloodLamps;
import dev.floodlamps.mc.AimMessage;
import dev.floodlamps.mc.FloodLampBlock;
import dev.floodlamps.mc.LampEntity;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;
//? if >=26.1 {
/*import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
*///?} else
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;

/** Fabric's immediate registries. */
public final class FabricEntrypoint implements ModInitializer {
    @Override
    public void onInitialize() {
        //? if >=1.21 {
        //? if >=26.1 {
        /*net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.serverboundPlay()
        *///?} else
        net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.playC2S()
            .register(AimMessage.TYPE, AimMessage.CODEC);
        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.registerGlobalReceiver(AimMessage.TYPE,
            (message, context) -> message.apply(context.player()));
        //?} else {
        /*net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.registerGlobalReceiver(
            FloodLampBlock.id(AimMessage.CHANNEL),
            (server, player, handler, buffer, sender) -> {
                AimMessage message = AimMessage.read(buffer);
                server.execute(() -> message.apply(player));
            });
        *///?}
        var lamp = register(FloodLamps.LAMP);
        var round = register(FloodLamps.ROUND_LAMP);
        var type = FabricBlockEntityTypeBuilder.create(LampEntity::new, lamp, round).build();
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, FloodLampBlock.id(FloodLamps.LAMP), type);
        LampEntity.register("Fabric", () -> type);
        if (net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("computercraft")) {
            dev.floodlamps.mc.compat.LampPeripheral.register();
        }
    }

    private static FloodLampBlock register(String name) {
        var id = FloodLampBlock.id(name);
        var block = Registry.register(BuiltInRegistries.BLOCK, id, new FloodLampBlock(name));
        var item = Registry.register(BuiltInRegistries.ITEM, id, FloodLampBlock.item(name, block));
        //? if >=26.1 {
        /*CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
        *///?} else
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
            .register(tab -> tab.accept(item));
        return block;
    }
}
