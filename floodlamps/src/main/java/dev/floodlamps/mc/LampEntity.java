package dev.floodlamps.mc;

import dev.floodlamps.Aim;
import dev.floodlamps.FloodLamps;
import dev.floodlamps.LampEffect;
import dev.floodlamps.Optics;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.LoggerFactory;

/** The client previews an edit without changing the saved orientation or the power state. */
public final class LampEntity extends AimStorage {
    private static final int UPDATE_TIMEOUT = 40;
    private static volatile Consumer<LampEntity> editor;
    private Aim preview;
    private Aim pending;
    private int pendingTicks;
    private static Supplier<BlockEntityType<LampEntity>> registeredType;
    private static volatile Function<Level, LampEffect> factory;
    private LampEffect light;
    private Level effectLevel;
    private BlockState last;
    private Optics optics;

    public LampEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    /** Loader adapters supply the type lazily so deferred registries can finish first. */
    public static void register(String loader, Supplier<BlockEntityType<LampEntity>> type) {
        registeredType = type;
        LoggerFactory.getLogger(FloodLamps.MOD_ID).info("Flood Lamps loaded on {}", loader);
    }

    public static BlockEntityType<LampEntity> type() {
        return registeredType.get();
    }

    public static void install(Function<Level, LampEffect> create) {
        factory = create;
    }

    public static void installEditor(Consumer<LampEntity> open) {
        editor = open;
    }

    void openEditor() {
        if (editor != null && pending == null) {
            editor.accept(this);
        }
    }

    /** The renderer and beam share the filter. The block keeps the physical dye underneath it. */
    public BlockState displayState() {
        var state = getBlockState();
        String tint = settings().tint();
        if (dev.floodlamps.LampSettings.DEFAULT.equals(tint)) {
            return state;
        }
        var color = FloodLampBlock.COLOR.getValue(tint).orElseThrow();
        return state.setValue(FloodLampBlock.COLOR, color);
    }

    public Aim displayAim() {
        if (preview != null) {
            return preview;
        }
        return pending == null ? aim() : pending;
    }

    public void preview(Aim value) {
        Aim previous = displayAim();
        preview = value;
        if (previous.equals(displayAim())) {
            return;
        }
        last = null;
        // Mouse input moves the camera between ticks. Submit the same pose before the next frame.
        // Only the normal client tick can acquire a light or advance the server acknowledgement timer.
        var state = getBlockState();
        if (light != null && effectLevel == getLevel() && !isRemoved() && state.getValue(FloodLampBlock.LIT)) {
            refresh(state);
        }
    }

    /** Keep the beam still after backing out until the server updates us or the request times out. */
    public void awaitUpdate(Aim submitted) {
        pending = submitted;
        pendingTicks = UPDATE_TIMEOUT;
        last = null;
    }

    @Override
    void settingsUpdated(boolean aimChanged) {
        last = null;
        if (aimChanged) {
            pending = null;
            pendingTicks = 0;
        }
    }

    void clientTick(Level world, BlockState state) {
        if (pending != null && --pendingTicks == 0) {
            settingsUpdated(true);
        }
        if (factory == null || !state.getValue(FloodLampBlock.LIT) || isRemoved()) {
            release();
            return;
        }
        if (effectLevel != world) {
            release();
            light = factory.apply(world);
            if (light == null) {
                return;
            }
            effectLevel = world;
        }
        refresh(state);
    }

    private void refresh(BlockState state) {
        if (last != state) {
            last = state;
            optics = FloodLampBlock.optics(getBlockPos(), displayState(), displayAim());
        }
        light.tick(optics);
    }

    private void release() {
        if (light != null) {
            light.clear();
            light = null;
            effectLevel = null;
            last = null;
            optics = null;
        }
    }

    @Override
    public void setRemoved() {
        preview = null;
        settingsUpdated(true);
        release();
        super.setRemoved();
    }
}
