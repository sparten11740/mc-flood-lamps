package dev.floodlamps.mc;

import dev.floodlamps.Aim;
import dev.floodlamps.FloodLamps;
import dev.floodlamps.Optics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
//? if >=26.4 {
/*import net.minecraft.world.level.block.sounds.BlockSoundSets;
*///?} else
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
//? if >=1.21 && <1.21.2
import net.minecraft.world.ItemInteractionResult;

/** A pivoting fixture. The mount faces out from the clicked surface and redstone drives the lamp. */
public final class FloodLampBlock extends Block implements EntityBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final EnumProperty<DyeColor> COLOR = EnumProperty.create("color", DyeColor.class);
    public static final IntegerProperty TILT = IntegerProperty.create("tilt", 0, 2);
    // Only the base is placed. The renderer requests two unplaced states for its moving parts.
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, 2);
    private static final VoxelShape HEAD = Block.box(1, 1, 1, 15, 15, 15);

    public static ResourceLocation id(String name) {
        //? if >=1.21 {
        return ResourceLocation.fromNamespaceAndPath(FloodLamps.MOD_ID, name);
        //?} else
        /*return new ResourceLocation(FloodLamps.MOD_ID, name);*/
    }

    public static Item item(String name, Block block) {
        Item.Properties item = new Item.Properties();
        //? if >=1.21.2
        /*item.setId(ResourceKey.create(Registries.ITEM, id(name))).useBlockDescriptionPrefix();*/
        return new BlockItem(block, item);
    }

    private static Properties propertiesForLamp(String name) {
        Properties lamp = Properties.of().strength(1.5F).noOcclusion()
            //? if >=26.4 {
            /*.sound(BlockSoundSets.METAL)
            *///?} else
            .sound(SoundType.METAL)
            .lightLevel(state -> state.getValue(LIT) ? FloodLamps.LOCAL_LIGHT : 0);
        //? if >=1.21.2
        /*lamp.setId(ResourceKey.create(Registries.BLOCK, id(name)));*/
        return lamp;
    }

    public FloodLampBlock(String name) {
        super(propertiesForLamp(name));
        registerDefaultState(stateDefinition.any().setValue(BlockStateProperties.FACING, Direction.NORTH)
            .setValue(PART, 0).setValue(TILT, 0).setValue(LIT, false).setValue(COLOR, DyeColor.WHITE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.FACING, TILT, COLOR, LIT, PART);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return HEAD;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean on = context.getLevel().hasNeighborSignal(context.getClickedPos());
        return defaultBlockState().setValue(BlockStateProperties.FACING, context.getClickedFace()).setValue(LIT, on);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
        //? if >=1.21.2 {
        /*net.minecraft.world.level.redstone.Orientation from, boolean moving) {
        *///?} else
        BlockPos from, boolean moving) {
        updatePower(level, pos, state);
    }

    /** Item data can restore a script input after the placement state has been chosen. */
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
        net.minecraft.world.entity.LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        updatePower(level, pos, level.getBlockState(pos));
    }

    private static void updatePower(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide() || !(state.getBlock() instanceof FloodLampBlock)) {
            return;
        }
        boolean on = level.hasNeighborSignal(pos)
            || level.getBlockEntity(pos) instanceof LampEntity lamp && lamp.settings().power();
        if (on != state.getValue(LIT)) {
            level.setBlock(pos, state.setValue(LIT, on), Block.UPDATE_ALL);
        }
    }

    public static Optics optics(BlockPos pos, BlockState state) {
        return optics(pos, state, Aim.original(state.getValue(TILT)));
    }

    public static Optics optics(BlockPos pos, BlockState state, Aim aim) {
        Direction face = state.getValue(BlockStateProperties.FACING);
        var normal = new Optics.Vector(face.getStepX(), face.getStepY(), face.getStepZ());
        var center = new Optics.Vector(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5);
        return Optics.aim(center, normal, aim, state.getValue(COLOR).getSerializedName());
    }

    /** Only an empty main hand opens an edit. Dyes and ordinary item use stay independent. */
    public static boolean adjust(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player) {
        //? if >=26.1 {
        /*DyeColor dye = stack.get(net.minecraft.core.component.DataComponents.DYE);
        *///?} else
        DyeColor dye = stack.getItem() instanceof net.minecraft.world.item.DyeItem item ? item.getDyeColor() : null;
        BlockState next;
        if (dye != null) {
            next = state.setValue(COLOR, dye);
        } else if (stack.isEmpty() && player.getMainHandItem().isEmpty() && player.mayBuild()
            && level.getBlockEntity(pos) instanceof LampEntity lamp) {
            if (level.isClientSide()) {
                lamp.openEditor();
            } else if (player instanceof ServerPlayer server) {
                AimMessage.begin(server, lamp);
            }
            return true;
        } else {
            return false;
        }
        if (!level.isClientSide() && player.mayBuild() && level.getBlockEntity(pos) instanceof LampEntity lamp
            && LampControls.dye(lamp, next) && !player.isCreative()) {
            stack.shrink(1);
        }
        return true;
    }

    //? if <1.21 {
    /*@Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
        BlockHitResult hit) {
        return adjust(player.getItemInHand(hand), state, level, pos, player)
            ? InteractionResult.sidedSuccess(level.isClientSide()) : InteractionResult.PASS;
    }
    *///?} else {
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
        BlockHitResult hit) {
        return adjust(player.getMainHandItem(), state, level, pos, player)
            ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    //? if >=1.21.2 {
    /*@Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
        Player player, InteractionHand hand, BlockHitResult hit) {
        return adjust(stack, state, level, pos, player) ? InteractionResult.SUCCESS
            : InteractionResult.TRY_WITH_EMPTY_HAND;
    }
    *///?} else {
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
        Player player, InteractionHand hand, BlockHitResult hit) {
        return adjust(stack, state, level, pos, player) ? ItemInteractionResult.sidedSuccess(level.isClientSide())
            : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
    //?}
    //?}

    @Override
    public LampEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LampEntity(pos, state);
    }

    @Override
    public <T extends net.minecraft.world.level.block.entity.BlockEntity> BlockEntityTicker<T> getTicker(
        Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() && type == LampEntity.type() ? (world, pos, current, entity) ->
            ((LampEntity) entity).clientTick(world, current) : null;
    }
}
