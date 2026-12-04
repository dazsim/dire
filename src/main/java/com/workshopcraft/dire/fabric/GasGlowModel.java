package com.workshopcraft.dire.fabric;

//? if fabric && <26.1 {
/*import com.workshopcraft.dire.Dire;
import com.workshopcraft.dire.gas.GasBlock;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelIdentifier;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

// Old versions have no light_emission in block models; this gives gas the same glow through the Fabric renderer
public class GasGlowModel extends ForwardingBakedModel {
    private static final int[] LIGHT = {0, 7, 8, 8, 9, 9, 10, 10, 11};

    public GasGlowModel(BakedModel model) {
        this.wrapped = model;
    }

    public static BakedModel wrap(BakedModel model, ModelModifier.AfterBake.Context context) {
        //? if >=1.21 {
        ModelIdentifier id = context.topLevelId();
        boolean gas = id != null && id.id().equals(Dire.id("gas"));
        //?} else {
        /^boolean gas = context.id() instanceof ModelIdentifier id && id.getNamespace().equals(Dire.MOD_ID) && id.getPath().equals("gas");
        ^///?}
        return gas ? new GasGlowModel(model) : model;
    }

    @Override
    public boolean isVanillaAdapter() {
        return false;
    }

    @Override
    public void emitBlockQuads(BlockAndTintGetter level, BlockState state, BlockPos pos, Supplier<RandomSource> random, RenderContext context) {
        int light = LightTexture.pack(state.getBlock() instanceof GasBlock ? LIGHT[state.getValue(GasBlock.LEVEL)] : 0, 0);
        context.pushTransform(quad -> {
            for (int i = 0; i < 4; i++) quad.lightmap(i, light);
            return true;
        });
        super.emitBlockQuads(level, state, pos, random, context);
        context.popTransform();
    }
}
*///?}
