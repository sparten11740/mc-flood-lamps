//? if <1.21.2 {
package dev.floodlamps.platform.fabric.client;

import dev.floodlamps.FloodLamps;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

/** Older Fabric games ignore element emission. Mark only powered lens quads while building the chunk mesh. */
final class LegacyLensModel extends ForwardingBakedModel {
    private final RenderContext.QuadTransform glow;

    static void register() {
        ModelLoadingPlugin.register(plugin -> plugin.modifyModelAfterBake().register(LegacyLensModel::wrap));
    }

    private static BakedModel wrap(BakedModel model, ModelModifier.AfterBake.Context context) {
        //? if >=1.21 {
        var id = context.resourceId();
        //?} else
        /*var id = context.id();*/
        if (model == null || id == null || !FloodLamps.MOD_ID.equals(id.getNamespace())
            || !id.getPath().startsWith("block/lens_") || id.getPath().endsWith("_off")) {
            return model;
        }
        var renderer = RendererAccess.INSTANCE.getRenderer();
        if (renderer == null) {
            return model;
        }
        var material = renderer.materialFinder().emissive(true).disableDiffuse(true)
            .ambientOcclusion(TriState.FALSE).find();
        return new LegacyLensModel(model, material);
    }

    private LegacyLensModel(BakedModel model, RenderMaterial material) {
        //? if >=1.21 {
        super(model);
        //?} else
        /*this.wrapped = model;*/
        glow = quad -> {
            quad.material(material);
            return true;
        };
    }

    @Override
    public boolean isVanillaAdapter() {
        return false;
    }

    @Override
    public void emitBlockQuads(BlockAndTintGetter view, BlockState state, BlockPos pos,
        Supplier<RandomSource> random, RenderContext context) {
        context.pushTransform(glow);
        try {
            super.emitBlockQuads(view, state, pos, random, context);
        } finally {
            context.popTransform();
        }
    }
}
//?}
