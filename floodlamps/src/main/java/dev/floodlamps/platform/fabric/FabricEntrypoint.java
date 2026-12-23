package dev.floodlamps.platform.fabric;

import dev.floodlamps.FloodLamps;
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
        var lamp = register(FloodLamps.LAMP);
        var round = register(FloodLamps.ROUND_LAMP);
        var type = FabricBlockEntityTypeBuilder.create(LampEntity::new, lamp, round).build();
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, FloodLampBlock.id(FloodLamps.LAMP), type);
        LampEntity.register("Fabric", () -> type);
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
