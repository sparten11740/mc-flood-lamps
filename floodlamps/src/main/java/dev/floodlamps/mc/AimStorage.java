package dev.floodlamps.mc;

import dev.floodlamps.Aim;
import dev.floodlamps.Stencil;
import dev.floodlamps.LampSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
//? if >=26.4 {
/*import net.minecraft.core.HolderGetter.Provider;
*///?} else if >=1.21
import net.minecraft.core.HolderLookup.Provider;
//? if >=1.21.11 {
/*import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
*///?}

/** Persist and synchronize the same settings for chunk loads, late joiners and incremental updates. */
abstract class AimStorage extends BlockEntity {
    private LampSettings saved;

    AimStorage(BlockPos pos, BlockState state) {
        super(LampEntity.type(), pos, state);
    }

    public final Aim aim() {
        return settings().aim();
    }

    public final LampSettings settings() {
        if (saved == null) {
            saved = LampSettings.load(original(), false, LampSettings.DEFAULT);
        }
        return saved;
    }

    private Aim original() {
        return Aim.original(getBlockState().getValue(FloodLampBlock.TILT));
    }

    public final boolean vertical() {
        return getBlockState().getValue(BlockStateProperties.FACING).getStepY() != 0;
    }

    private void restore(Aim aim, boolean power, String tint) {
        store(LampSettings.load(aim.valid(vertical()) ? aim : original(), power, tint));
    }

    final void store(LampSettings value) {
        boolean changed = saved == null || !saved.aim().equals(value.aim());
        saved = value;
        settingsUpdated(changed);
    }

    abstract void settingsUpdated(boolean aimChanged);

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    //? if >=1.21 {
    public CompoundTag getUpdateTag(Provider registries) {
        return saveWithoutMetadata(registries);
    }
    //?} else {
    /*public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }
    *///?}

    @Override
    //? if >=1.21.11 {
    /*protected void saveAdditional(ValueOutput tag) {
        super.saveAdditional(tag);
    *///?} else if >=1.21 {
    protected void saveAdditional(CompoundTag tag, Provider registries) {
        super.saveAdditional(tag, registries);
    //?} else {
    /*protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
    *///?}
        if (saved != null) {
            tag.putFloat("Pan", saved.aim().pan());
            tag.putFloat("Tilt", saved.aim().tilt());
            tag.putFloat("Width", saved.aim().width());
            tag.putString("Stencil", saved.aim().stencil().id());
            tag.putBoolean("ScriptPower", saved.power());
            tag.putString("Tint", saved.tint());
        }
    }

    @Override
    //? if >=1.21.11 {
    /*protected void loadAdditional(ValueInput tag) {
        super.loadAdditional(tag);
        restore(new Aim(tag.getFloatOr("Pan", 0), tag.getFloatOr("Tilt", 0), tag.getFloatOr("Width", 0),
            Stencil.load(tag.getStringOr("Stencil", ""))),
            tag.getBooleanOr("ScriptPower", false), tag.getStringOr("Tint", ""));
    *///?} else {
    //? if >=1.21 {
    protected void loadAdditional(CompoundTag tag, Provider registries) {
        super.loadAdditional(tag, registries);
    //?} else {
    /*public void load(CompoundTag tag) {
        super.load(tag);
    *///?}
        restore(new Aim(tag.getFloat("Pan"), tag.getFloat("Tilt"), tag.getFloat("Width"),
            Stencil.load(tag.getString("Stencil"))),
            tag.getBoolean("ScriptPower"), tag.getString("Tint"));
    //?}
    }
}
