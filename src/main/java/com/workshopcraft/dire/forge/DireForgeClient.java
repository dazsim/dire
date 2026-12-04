package com.workshopcraft.dire.forge;

//? if forge {
/*import com.workshopcraft.dire.armor.DireArmor;
import com.workshopcraft.dire.client.GasWispParticle;
import com.workshopcraft.dire.registry.DireContent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.IEventBus;

public final class DireForgeClient {
    private DireForgeClient() {}

    static void init(IEventBus modBus) {
        modBus.addListener((RegisterParticleProvidersEvent e) -> e.registerSpriteSet(DireContent.GAS_WISP, GasWispParticle.Provider::new));
        MinecraftForge.EVENT_BUS.addListener((ItemTooltipEvent e) -> DireArmor.appendTooltip(e.getItemStack(), e.getToolTip()));
    }
}
*///?}
