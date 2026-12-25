package dev.floodlamps.platform.forgelike;

import dev.floodlamps.FloodLamps;
import dev.floodlamps.mc.FloodLampBlock;
import dev.floodlamps.mc.LampEntity;
import java.util.Set;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
//? if neoforge {
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
//?} else {
/*import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
*///?}

/** Both Forge loaders resolve the block before its item and entity type. */
public final class ForgeRegistration {
    private ForgeRegistration() {
    }

    public static void init(String loader, IEventBus bus) {
        DeferredRegister<Block> blocks = DeferredRegister.create(Registries.BLOCK, FloodLamps.MOD_ID);
        DeferredRegister<Item> items = DeferredRegister.create(Registries.ITEM, FloodLamps.MOD_ID);
        DeferredRegister<BlockEntityType<?>> entities =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, FloodLamps.MOD_ID);
        var block = blocks.register(FloodLamps.LAMP, () -> new FloodLampBlock(FloodLamps.LAMP));
        var round = blocks.register(FloodLamps.ROUND_LAMP, () -> new FloodLampBlock(FloodLamps.ROUND_LAMP));
        var item = items.register(FloodLamps.LAMP, () -> FloodLampBlock.item(FloodLamps.LAMP, block.get()));
        var roundItem = items.register(FloodLamps.ROUND_LAMP,
            () -> FloodLampBlock.item(FloodLamps.ROUND_LAMP, round.get()));
        LampEntity.register(loader, entities.register(FloodLamps.LAMP, () -> type(block.get(), round.get())));
        blocks.register(bus);
        items.register(bus);
        entities.register(bus);
        if (ModList.get().isLoaded("computercraft")) {
            bus.addListener((FMLCommonSetupEvent event) ->
                event.enqueueWork(dev.floodlamps.mc.compat.LampPeripheral::register));
        }
        bus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
                event.accept(item.get());
                event.accept(roundItem.get());
            }
        });
    }

    private static BlockEntityType<LampEntity> type(Block block, Block round) {
        //? if >=1.21.2 {
        /*return new BlockEntityType<>(LampEntity::new, Set.of(block, round));
        *///?} else
        return new BlockEntityType<>(LampEntity::new, Set.of(block, round), null);
    }
}
