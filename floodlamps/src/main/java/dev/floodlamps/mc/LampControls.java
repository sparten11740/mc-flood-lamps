package dev.floodlamps.mc;

import dev.floodlamps.Aim;
import dev.floodlamps.LampSettings;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Server-side reads and atomic edits. Each adapter is responsible for granting access to its target. */
public final class LampControls {
    private LampControls() {
    }

    public static LampEntity at(Level world, BlockPos pos) {
        if (!(world instanceof ServerLevel server) || !server.getServer().isSameThread()
            || !server.getWorldBorder().isWithinBounds(pos) || !server.hasChunkAt(pos)
            || !(server.getBlockEntity(pos) instanceof LampEntity lamp) || lamp.isRemoved()
            || lamp.getLevel() != world || !lamp.getBlockPos().equals(pos)) {
            throw new IllegalArgumentException("No loaded flood lamp at that position");
        }
        return lamp;
    }

    private static void check(LampEntity lamp) {
        if (at(lamp.getLevel(), lamp.getBlockPos()) != lamp) {
            throw new IllegalArgumentException("The lamp has been replaced");
        }
    }

    public static Map<String, Object> get(LampEntity lamp) {
        check(lamp);
        var settings = lamp.settings();
        var state = lamp.getBlockState();
        var result = new LinkedHashMap<String, Object>();
        result.put("pan", settings.aim().pan());
        result.put("tilt", settings.aim().tilt());
        result.put("aperture", settings.aim().width());
        result.put("power", settings.power());
        result.put("lit", state.getValue(FloodLampBlock.LIT));
        result.put("color", lamp.displayState().getValue(FloodLampBlock.COLOR).getSerializedName());
        result.put("tint", settings.tint());
        result.put("dye", state.getValue(FloodLampBlock.COLOR).getSerializedName());
        result.put("facing", state.getValue(BlockStateProperties.FACING).getSerializedName());
        return result;
    }

    public static Map<String, Object> set(LampEntity lamp, Map<?, ?> fields) {
        check(lamp);
        var current = lamp.settings();
        var next = current.edit(fields, lamp.vertical());
        var state = lamp.getBlockState();
        if (fields.containsKey("power")) {
            boolean on = next.power() || lamp.getLevel().hasNeighborSignal(lamp.getBlockPos());
            state = state.setValue(FloodLampBlock.LIT, on);
        }
        if (!next.equals(current) || state != lamp.getBlockState()) {
            commit(lamp, next, state);
        }
        return get(lamp);
    }

    static void aim(LampEntity lamp, Aim aim) {
        var old = lamp.settings();
        commit(lamp, new LampSettings(aim, old.power(), old.tint()), lamp.getBlockState());
        lamp.settingsUpdated(true);
    }

    /** Applying the existing dye removes a filter without consuming another dye. */
    static boolean dye(LampEntity lamp, BlockState state) {
        var old = lamp.settings();
        boolean changed = state != lamp.getBlockState();
        if (changed || !old.tint().equals(LampSettings.DEFAULT)) {
            commit(lamp, new LampSettings(old.aim(), old.power(), LampSettings.DEFAULT), state);
        }
        return changed;
    }

    private static void commit(LampEntity lamp, LampSettings next, BlockState state) {
        var world = lamp.getLevel();
        var pos = lamp.getBlockPos();
        var before = lamp.getBlockState();
        var previous = lamp.settings();
        lamp.store(next);
        if (state != before && !world.setBlock(pos, state, Block.UPDATE_ALL)) {
            lamp.store(previous);
            throw new IllegalArgumentException("The lamp could not be updated");
        }
        lamp.setChanged();
        if (state == before) {
            world.sendBlockUpdated(pos, before, state, Block.UPDATE_CLIENTS);
        }
    }
}
