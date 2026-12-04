package com.workshopcraft.dire.fabric;

//? if fabric {
import com.workshopcraft.dire.client.GasWispParticle;
import com.workshopcraft.dire.client.MeteorRenderer;
import com.workshopcraft.dire.client.MeteorShake;
import com.workshopcraft.dire.meteor.MeteorEntity;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import com.workshopcraft.dire.registry.DireContent;
import com.workshopcraft.dire.armor.DireArmor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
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
        //? if >=1.20.5 {
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> DireArmor.appendTooltip(stack, lines));
        //?} else {
        /*ItemTooltipCallback.EVENT.register((stack, context, lines) -> DireArmor.appendTooltip(stack, lines));
        *///?}
        EntityRendererRegistry.register(MeteorEntity.TYPE, MeteorRenderer::new);
        MeteorEntity.landedHook = MeteorShake::start;
        ClientTickEvents.END_CLIENT_TICK.register(client -> MeteorShake.tick());
        //? if >=26.1 {
        ParticleProviderRegistry.getInstance().register(DireContent.GAS_WISP, GasWispParticle.Provider::new);
        ParticleProviderRegistry.getInstance().register(DireContent.VENT_PLUME, GasWispParticle.Provider::plume);
        //?} else {
        /*ParticleFactoryRegistry.getInstance().register(DireContent.GAS_WISP, GasWispParticle.Provider::new);
        ParticleFactoryRegistry.getInstance().register(DireContent.VENT_PLUME, GasWispParticle.Provider::plume);
        BlockRenderLayerMap.INSTANCE.putBlock(DireContent.GAS, RenderType.translucent());
        ModelLoadingPlugin.register(ctx -> ctx.modifyModelAfterBake().register(GasGlowModel::wrap));
        *///?}
    }
}
//?}
