package dev.floodlamps.platform.fabric;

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
        var id = FloodLampBlock.id();
        var block = Registry.register(BuiltInRegistries.BLOCK, id, new FloodLampBlock());
        var item = Registry.register(BuiltInRegistries.ITEM, id, FloodLampBlock.item(block));
        var type = FabricBlockEntityTypeBuilder.create(LampEntity::new, block).build();
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id, type);
        LampEntity.register("Fabric", () -> type);
        //? if >=26.1 {
        /*CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
        *///?} else
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
            .register(tab -> tab.accept(item));
    }
}
