package com.workshopcraft.dire.neoforge;

//? if neoforge {
/*import com.workshopcraft.dire.Dire;
import com.workshopcraft.dire.armor.DireArmor;
import com.workshopcraft.dire.client.GasWispParticle;
import com.workshopcraft.dire.client.MeteorRenderer;
import com.workshopcraft.dire.client.MeteorShake;
import com.workshopcraft.dire.meteor.MeteorEntity;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import com.workshopcraft.dire.registry.DireContent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@Mod(value = Dire.MOD_ID, dist = Dist.CLIENT)
public class DireNeoForgeClient {
    public DireNeoForgeClient(IEventBus modBus) {
        modBus.addListener((RegisterParticleProvidersEvent e) -> {
            e.registerSpriteSet(DireContent.GAS_WISP, GasWispParticle.Provider::new);
            e.registerSpriteSet(DireContent.VENT_PLUME, GasWispParticle.Provider::plume);
        });
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(MeteorEntity.TYPE, MeteorRenderer::new));
        MeteorEntity.landedHook = MeteorShake::start;
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> MeteorShake.tick());
        NeoForge.EVENT_BUS.addListener((ItemTooltipEvent e) -> DireArmor.appendTooltip(e.getItemStack(), e.getToolTip()));
    }
}
*///?}
