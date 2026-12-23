package dev.floodlamps.gametest;

import dev.floodlamps.FloodLamps;
import dev.floodlamps.mc.FloodLampBlock;
import dev.floodlamps.mc.LampEntity;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Runs headlessly without Luminel. Redstone updates must preserve all settings and remove the entity cleanly. */
public final class FloodLampsTests {
    public static final String SITE = "empty";
    public static final int MAX_TICKS = 100;

    private FloodLampsTests() {
    }

    public static void all(GameTestHelper helper, ServerPlayer player) {
        exercise(helper, player, FloodLamps.LAMP);
        exercise(helper, player, FloodLamps.ROUND_LAMP);
        markPlayed();
        helper.succeed();
    }

    private static void exercise(GameTestHelper helper, ServerPlayer player, String name) {
        var world = helper.getLevel();
        var pos = helper.absolutePos(new BlockPos(2, 2, 2));
        //? if >=1.21.2 {
        /*var block = BuiltInRegistries.BLOCK.getValue(FloodLampBlock.id(name));
        *///?} else
        var block = BuiltInRegistries.BLOCK.get(FloodLampBlock.id(name));
        if (!(block instanceof FloodLampBlock) || block.asItem() == Items.AIR) {
            throw new IllegalStateException("Missing block or item for " + name);
        }
        var state = block.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.WEST)
            .setValue(FloodLampBlock.COLOR, DyeColor.CYAN).setValue(FloodLampBlock.TILT, 1);
        world.setBlockAndUpdate(pos, block.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.WEST));
        //? if >=26.2 {
        /*var dye = Items.DYE.pick(DyeColor.CYAN);
        *///?} else
        var dye = Items.CYAN_DYE;
        var palette = new java.util.HashSet<Integer>();
        for (DyeColor color : DyeColor.values()) {
            var dyed = state.setValue(FloodLampBlock.COLOR, color);
            palette.add(FloodLampBlock.optics(pos, dyed).color());
        }
        if (palette.size() != 16) {
            throw new IllegalStateException("Every dye must produce a distinct spot color");
        }
        var stack = new ItemStack(dye, 2);
        FloodLampBlock.adjust(stack, world.getBlockState(pos), world, pos, player);
        int remaining = player.isCreative() ? 2 : 1;
        FloodLampBlock.adjust(stack, world.getBlockState(pos), world, pos, player);
        if (stack.getCount() != remaining) {
            throw new IllegalStateException("Only a new color should consume a dye in survival");
        }
        FloodLampBlock.adjust(ItemStack.EMPTY, world.getBlockState(pos), world, pos, player);
        if (world.getBlockState(pos) != state) {
            throw new IllegalStateException("Dye or tilt did not reach the server state");
        }
        if (!(world.getBlockEntity(pos) instanceof LampEntity lamp) || lamp.getType() != LampEntity.type()) {
            throw new IllegalStateException("The lamp needs its registered entity");
        }
        world.setBlockAndUpdate(pos.below(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        if (world.getBlockState(pos) != state.setValue(FloodLampBlock.LIT, true)
            || world.getBlockState(pos).getLightEmission() != FloodLamps.LOCAL_LIGHT) {
            throw new IllegalStateException("Power must switch on the configured lamp");
        }
        world.removeBlock(pos.below(), false);
        if (world.getBlockState(pos) != state || world.getBlockEntity(pos) != lamp
            || world.getBlockState(pos).getLightEmission() != 0) {
            throw new IllegalStateException("Switching off changed the fixture");
        }
        world.removeBlock(pos, false);
        if (!lamp.isRemoved() || world.getBlockEntity(pos) != null) {
            throw new IllegalStateException("Removed lamp still present");
        }
    }

    private static void markPlayed() {
        Path file = Path.of(System.getProperty("floodlamps.played"));
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, "1");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
