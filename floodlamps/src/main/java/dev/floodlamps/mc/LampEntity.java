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
    private static volatile Consumer<LampEntity> editor;
    private Aim preview;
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
        if (editor != null) {
            editor.accept(this);
        }
    }

    public Aim displayAim() {
        return preview == null ? aim() : preview;
    }

    public void preview(Aim value) {
        preview = value;
        invalidateOptics();
    }

    @Override
    void invalidateOptics() {
        last = null;
    }

    void clientTick(Level world, BlockState state) {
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
        if (last != state) {
            last = state;
            optics = FloodLampBlock.optics(getBlockPos(), state, displayAim());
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
        release();
        super.setRemoved();
    }
}
