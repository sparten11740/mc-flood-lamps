package dev.floodlamps.mc;

import dev.floodlamps.Aim;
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

/** Save only confirmed angles. The same tag serves chunk loads, late joiners and incremental updates. */
abstract class AimStorage extends BlockEntity {
    private Aim saved;

    AimStorage(BlockPos pos, BlockState state) {
        super(LampEntity.type(), pos, state);
    }

    public final Aim aim() {
        return saved == null ? Aim.original(getBlockState().getValue(FloodLampBlock.TILT)) : saved;
    }

    public final boolean vertical() {
        return getBlockState().getValue(BlockStateProperties.FACING).getStepY() != 0;
    }

    final void store(Aim aim) {
        saved = aim.valid(vertical()) ? aim : null;
        invalidateOptics();
    }

    abstract void invalidateOptics();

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
            tag.putFloat("Pan", saved.pan());
            tag.putFloat("Tilt", saved.tilt());
            tag.putFloat("Width", saved.width());
        }
    }

    @Override
    //? if >=1.21.11 {
    /*protected void loadAdditional(ValueInput tag) {
        super.loadAdditional(tag);
        store(new Aim(tag.getFloatOr("Pan", 0), tag.getFloatOr("Tilt", 0), tag.getFloatOr("Width", 0)));
    *///?} else {
    //? if >=1.21 {
    protected void loadAdditional(CompoundTag tag, Provider registries) {
        super.loadAdditional(tag, registries);
    //?} else {
    /*public void load(CompoundTag tag) {
        super.load(tag);
    *///?}
        store(new Aim(tag.getFloat("Pan"), tag.getFloat("Tilt"), tag.getFloat("Width")));
    //?}
    }
}
