package com.workshopcraft.dire.forge;

//? if forge {
/*import com.workshopcraft.dire.armor.DireArmor;
import com.workshopcraft.dire.client.GasWispParticle;
import com.workshopcraft.dire.client.LampClient;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import com.workshopcraft.dire.client.CorpseRenderer;
import com.workshopcraft.dire.client.MeteorRenderer;
import com.workshopcraft.dire.corpse.CorpseEntity;
import com.workshopcraft.dire.client.MeteorShake;
import com.workshopcraft.dire.meteor.MeteorEntity;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.TickEvent;
import com.workshopcraft.dire.registry.DireContent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.IEventBus;

public final class DireForgeClient {
    private DireForgeClient() {}

    static void init(IEventBus modBus) {
        modBus.addListener((RegisterParticleProvidersEvent e) -> {
            e.registerSpriteSet(DireContent.GAS_WISP, GasWispParticle.Provider::new);
            e.registerSpriteSet(DireContent.VENT_PLUME, GasWispParticle.Provider::plume);
        });
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
            e.registerEntityRenderer(MeteorEntity.TYPE, MeteorRenderer::new);
            e.registerEntityRenderer(CorpseEntity.TYPE, CorpseRenderer::new);
        });
        MeteorEntity.landedHook = MeteorShake::start;
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> {
            if (e.phase != TickEvent.Phase.END) return;
            MeteorShake.tick();
            LampClient.tick();
        });
        modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() ->
                ItemProperties.register(DireContent.SAFETY_LAMP_ITEM, LampClient.GAS_NEARBY, LampClient.PROPERTY)));
        MinecraftForge.EVENT_BUS.addListener((ItemTooltipEvent e) -> DireArmor.appendTooltip(e.getItemStack(), e.getToolTip()));
    }
}
*///?}
