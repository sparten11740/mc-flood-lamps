package dev.floodlamps.mc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.floodlamps.mc.FloodLampBlock;
import dev.floodlamps.mc.LampEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.joml.Quaternionf;
//? if >=1.21.11 {
/*import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
*///?} else {
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
//?}
//? if >=26.1 {
/*import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.state.level.CameraRenderState;
*///?} else if >=1.21.11
/*import net.minecraft.client.renderer.state.CameraRenderState;*/

/** Draw the moving parts about the same pivot as the spot. The base stays in the chunk mesh. */
public final class FixtureRenderer implements
    //? if >=1.21.11 {
    /*BlockEntityRenderer<LampEntity, FixtureRenderer.State> {
    *///?} else
    BlockEntityRenderer<LampEntity> {
    private static final int FULL = 0xF000F0;

    private static BlockState part(BlockState state, int index) {
        return state.setValue(BlockStateProperties.FACING, Direction.NORTH).setValue(FloodLampBlock.PART, index);
    }

    private static Quaternionf pose(LampEntity lamp) {
        var mount = lamp.getBlockState().getValue(BlockStateProperties.FACING);
        var aim = lamp.displayAim();
        float base = mount.getStepY() == 0 ? 180 - mount.toYRot() : 0;
        return new Quaternionf().rotationYXZ((float) Math.toRadians(base - aim.pan()),
            (float) Math.toRadians(90 * mount.getStepY() + aim.tilt()), 0);
    }

    private static void pivot(PoseStack stack, Quaternionf rotation) {
        stack.pushPose();
        stack.translate(.5, .5, .5);
        //? if >=26.3 {
        /*stack.rotate(rotation);
        *///?} else
        stack.mulPose(rotation);
        stack.translate(-.5, -.5, -.5);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }

    //? if >=26.4 {
    /*public static BlockEntityRendererProvider<LampEntity, State> provider() {
        return FixtureRenderer::new;
    }
    *///?}

    //? if >=26.1 {
    /*private final BlockModelResolver models;

    public FixtureRenderer(BlockEntityRendererProvider.Context context) {
        models = context.blockModelResolver();
    }

    public static final class State extends BlockEntityRenderState {
        private final BlockModelRenderState head = new BlockModelRenderState();
        private final BlockModelRenderState lens = new BlockModelRenderState();
        private Quaternionf pose;
        private int brightness;
    }
    *///?} else if >=1.21.11 {
    /*public FixtureRenderer(BlockEntityRendererProvider.Context context) {
    }

    public static final class State extends BlockEntityRenderState {
        private BlockState head;
        private BlockState lens;
        private Quaternionf pose;
        private int brightness;
    }
    *///?} else {
    private final BlockRenderDispatcher models;

    public FixtureRenderer(BlockEntityRendererProvider.Context context) {
        models = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(LampEntity lamp, float ticks, PoseStack stack, MultiBufferSource buffers,
        int light, int overlay) {
        var state = lamp.getBlockState();
        pivot(stack, pose(lamp));
        models.renderSingleBlock(part(state, 1), stack, buffers, light, overlay);
        int brightness = state.getValue(FloodLampBlock.LIT) ? FULL : light;
        models.renderSingleBlock(part(state, 2), stack, buffers, brightness, overlay);
        stack.popPose();
    }
    //?}

    //? if >=1.21.11 {
    /*@Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(LampEntity lamp, State state, float ticks, Vec3 eye,
        ModelFeatureRenderer.CrumblingOverlay overlay) {
        BlockEntityRenderer.super.extractRenderState(lamp, state, ticks, eye, overlay);
        var block = lamp.getBlockState();
        state.pose = pose(lamp);
        state.brightness = block.getValue(FloodLampBlock.LIT) ? FULL : state.lightCoords;
    *///?}
    //? if >=26.1 {
    /*    var context = BlockDisplayContext.create();
        models.update(state.head, part(block, 1), context);
        models.update(state.lens, part(block, 2), context);
    *///?} else if >=1.21.11 {
    /*    state.head = part(block, 1);
        state.lens = part(block, 2);
    *///?}
    //? if >=1.21.11 {
    /*}

    @Override
    public void submit(State state, PoseStack stack, SubmitNodeCollector output, CameraRenderState camera) {
        pivot(stack, state.pose);
        int overlay = OverlayTexture.NO_OVERLAY;
    *///?}
    //? if >=26.1 {
    /*    state.head.submit(stack, output, state.lightCoords, overlay, 0);
        state.lens.submit(stack, output, state.brightness, overlay, 0);
    *///?} else if >=1.21.11 {
    /*    output.submitBlock(stack, state.head, state.lightCoords, overlay, 0);
        output.submitBlock(stack, state.lens, state.brightness, overlay, 0);
    *///?}
    //? if >=1.21.11 {
    /*    stack.popPose();
    }
    *///?}
}
