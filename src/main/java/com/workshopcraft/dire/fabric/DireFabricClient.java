package com.workshopcraft.dire.fabric;

//? if fabric {
import com.workshopcraft.dire.client.GasWispParticle;
import com.workshopcraft.dire.registry.DireContent;
import net.fabricmc.api.ClientModInitializer;
//? if >=26.1 {
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
//?} else {
/*import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.renderer.RenderType;
*///?}

public class DireFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        //? if >=26.1 {
        ParticleProviderRegistry.getInstance().register(DireContent.GAS_WISP, GasWispParticle.Provider::new);
        //?} else {
        /*ParticleFactoryRegistry.getInstance().register(DireContent.GAS_WISP, GasWispParticle.Provider::new);
        BlockRenderLayerMap.INSTANCE.putBlock(DireContent.GAS, RenderType.translucent());
        ModelLoadingPlugin.register(ctx -> ctx.modifyModelAfterBake().register(GasGlowModel::wrap));
        *///?}
    }
}
//?}
