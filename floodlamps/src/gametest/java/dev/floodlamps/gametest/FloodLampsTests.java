package dev.floodlamps.gametest;

import dev.floodlamps.Aim;
import dev.floodlamps.FloodLamps;
import dev.floodlamps.Stencil;
import dev.floodlamps.mc.AimMessage;
import dev.floodlamps.mc.FloodLampBlock;
import dev.floodlamps.mc.LampControls;
import dev.floodlamps.mc.LampEntity;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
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

    private static void craft(GameTestHelper helper, ServerPlayer player, String name) {
        var world = helper.getLevel();
        String grid = name.equals(FloodLamps.LAMP) ? "GGG" + "ILI" + " I " : " G " + "GLG" + "III";
        var slots = grid.chars().mapToObj(cell -> switch (cell) {
            case 'I' -> new ItemStack(Items.IRON_INGOT);
            case 'L' -> new ItemStack(Items.REDSTONE_LAMP);
            case 'G' -> new ItemStack(Items.GLASS_PANE);
            default -> ItemStack.EMPTY;
        }).toList();
        var recipes = world.getServer().getRecipeManager();
        //? if >=1.21 {
        var input = net.minecraft.world.item.crafting.CraftingInput.of(3, 3, slots);
        var recipe = recipes.getRecipeFor(RecipeType.CRAFTING, input, world).orElseThrow().value();
        //?} else {
        /*var input = new net.minecraft.world.inventory.TransientCraftingContainer(player.inventoryMenu, 3, 3);
        for (int i = 0; i < slots.size(); i++) {
            input.setItem(i, slots.get(i));
        }
        var recipe = recipes.getRecipeFor(RecipeType.CRAFTING, input, world).orElseThrow();
        *///?}
        //? if >=26.1
        /*var result = recipe.assemble(input);*/
        //? if <26.1
        var result = recipe.assemble(input, world.registryAccess());
        var id = BuiltInRegistries.ITEM.getKey(result.getItem());
        if (result.getCount() != 1 || !FloodLampBlock.id(name).equals(id)) {
            throw new IllegalStateException("Expected one " + name + " from the crafting table, got " + result);
        }
    }

    private static void exercise(GameTestHelper helper, ServerPlayer player, String name) {
        craft(helper, player, name);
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
            .setValue(FloodLampBlock.COLOR, DyeColor.CYAN);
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
        player.setPos(pos.getX() + .5, pos.getY(), pos.getZ() + 1.5);
        if (world.getBlockState(pos) != state) {
            throw new IllegalStateException("Dye or tilt did not reach the server state");
        }
        if (!(world.getBlockEntity(pos) instanceof LampEntity lamp) || lamp.getType() != LampEntity.type()) {
            throw new IllegalStateException("The lamp needs its registered entity");
        }
        var requested = new Aim(14.25F, -22.5F, 66.75F);
        var command = new AimMessage(pos, requested);
        if (command.apply(player)) {
            throw new IllegalStateException("Unsolicited settings accepted");
        }
        FloodLampBlock.adjust(ItemStack.EMPTY, state, world, pos, player);
        var invalid = new AimMessage(pos, new Aim(Float.NaN, 0, 88));
        if (invalid.apply(player) || command.apply(player) || !lamp.aim().equals(Aim.original(0))) {
            throw new IllegalStateException("Invalid edit or repeated edit accepted");
        }
        lamp.preview(requested);
        lamp.awaitUpdate(requested);
        lamp.preview(null);
        if (!lamp.displayAim().equals(requested) || !lamp.aim().equals(Aim.original(0))) {
            throw new IllegalStateException("Leaving aim mode must hold the beam without changing stored data");
        }
        FloodLampBlock.adjust(ItemStack.EMPTY, state, world, pos, player);
        if (!command.apply(player) || command.apply(player) || !lamp.aim().equals(requested)) {
            throw new IllegalStateException("Aim was not applied exactly once");
        }
        lamp.awaitUpdate(Aim.original(1));
        FloodLampBlock.adjust(ItemStack.EMPTY, state, world, pos, player);
        if (!command.apply(player) || !lamp.displayAim().equals(requested)) {
            throw new IllegalStateException("Server update did not replace pending aim");
        }
        //? if >=1.21 {
        var access = world.registryAccess();
        var copy = BlockEntity.loadStatic(pos, state, lamp.saveWithFullMetadata(access), access);
        //?} else
        /*var copy = BlockEntity.loadStatic(pos, state, lamp.saveWithFullMetadata());*/
        if (!(copy instanceof LampEntity saved) || !saved.aim().equals(requested)) {
            throw new IllegalStateException("Reload changed aim");
        }
        lamp.preview(Aim.original(2));
        if (lamp.displayAim().equals(requested) || !lamp.aim().equals(requested)) {
            throw new IllegalStateException("Preview changed saved settings");
        }
        lamp.preview(null);
        world.setBlockAndUpdate(pos.below(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        if (world.getBlockState(pos) != state.setValue(FloodLampBlock.LIT, true)
            || world.getBlockState(pos).getLightEmission() != FloodLamps.LOCAL_LIGHT) {
            throw new IllegalStateException("Power must switch on the configured lamp");
        }
        world.removeBlock(pos.below(), false);
        if (world.getBlockState(pos) != state || world.getBlockEntity(pos) != lamp
            || !lamp.displayAim().equals(requested)
            || world.getBlockState(pos).getLightEmission() != 0) {
            throw new IllegalStateException("Switching off changed the fixture");
        }
        FloodLampBlock.adjust(ItemStack.EMPTY, state, world, pos, player);
        player.setPos(pos.getX() + 64, pos.getY(), pos.getZ());
        if (new AimMessage(pos, Aim.original(2)).apply(player)) {
            throw new IllegalStateException("Remote edit accepted");
        }
        player.setPos(pos.getX() + .5, pos.getY(), pos.getZ() + 1.5);
        FloodLampBlock.adjust(ItemStack.EMPTY, state, world, pos, player);
        var masked = requested.withStencil(Stencil.BAT);
        if (!new AimMessage(pos, masked).apply(player) || !lamp.aim().equals(masked)) {
            throw new IllegalStateException("A mask-only edit did not reach the lamp");
        }
        scripts(player, lamp, stack);
        lamp.awaitUpdate(Aim.original(1));
        world.removeBlock(pos, false);
        if (!lamp.isRemoved() || world.getBlockEntity(pos) != null || !lamp.displayAim().equals(masked)) {
            throw new IllegalStateException("Removed lamp still present");
        }
        reject(lamp, Map.of("power", true));
    }

    private static void reject(LampEntity lamp, Map<String, ?> fields) {
        try {
            LampControls.set(lamp, fields);
            throw new IllegalStateException("Invalid script edit accepted");
        } catch (IllegalArgumentException expected) {
            // Expected server rejection.
        }
    }

    private static void scripts(ServerPlayer player, LampEntity lamp, ItemStack stack) {
        var pos = lamp.getBlockPos();
        var world = lamp.getLevel();
        var initial = LampControls.get(lamp);
        var original = lamp.aim();
        reject(lamp, Map.of("power", true, "color", "red", "pan", 90));
        if (!initial.equals(LampControls.get(lamp))) {
            throw new IllegalStateException("Invalid settings applied partially");
        }
        FloodLampBlock.adjust(ItemStack.EMPTY, lamp.getBlockState(), world, pos, player);
        var actual = LampControls.set(lamp, Map.of("power", true, "color", "red", "pan", 30.5));
        if (new AimMessage(pos, original).apply(player) || !Boolean.TRUE.equals(actual.get("lit"))
            || !"cyan".equals(actual.get("dye")) || !"red".equals(actual.get("color"))
            || lamp.aim().stencil() != Stencil.BAT || lamp.aim().pan() != 30.5F
            || lamp.aim().tilt() != original.tilt()) {
            throw new IllegalStateException("Scripted state was overwritten or incomplete");
        }
        var state = lamp.getBlockState();
        //? if >=1.21 {
        var access = world.registryAccess();
        var copy = BlockEntity.loadStatic(pos, state, lamp.saveWithFullMetadata(access), access);
        //?} else
        /*var copy = BlockEntity.loadStatic(pos, state, lamp.saveWithFullMetadata());*/
        if (!(copy instanceof LampEntity saved) || !saved.settings().equals(lamp.settings())) {
            throw new IllegalStateException("Script settings lost on reload");
        }
        world.setBlockAndUpdate(pos, state.setValue(FloodLampBlock.LIT, false));
        state.getBlock().setPlacedBy(world, pos, lamp.getBlockState(), player, ItemStack.EMPTY);
        if (!lamp.getBlockState().getValue(FloodLampBlock.LIT)) {
            throw new IllegalStateException("Copied power was not restored on placement");
        }
        lamp.awaitUpdate(original);
        LampControls.set(lamp, Map.of("color", "blue"));
        if (!lamp.displayAim().equals(original)) {
            throw new IllegalStateException("A tint update canceled a pending aim");
        }
        int count = stack.getCount();
        FloodLampBlock.adjust(stack, state, world, pos, player);
        if (stack.getCount() != count || !LampControls.get(lamp).get("color").equals("cyan")) {
            throw new IllegalStateException("Reapplying the base color should clear the tint for free");
        }
        world.setBlockAndUpdate(pos.below(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        world.removeBlock(pos.below(), false);
        if (!lamp.getBlockState().getValue(FloodLampBlock.LIT)) {
            throw new IllegalStateException("Script power lost on a neighbor change");
        }
        world.setBlockAndUpdate(pos.below(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        LampControls.set(lamp, Map.of("power", false, "pan", original.pan()));
        if (!lamp.getBlockState().getValue(FloodLampBlock.LIT)) {
            throw new IllegalStateException("Script release suppressed redstone");
        }
        world.removeBlock(pos.below(), false);
        if (!initial.equals(LampControls.get(lamp))) {
            throw new IllegalStateException("Script release did not restore manual controls");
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
