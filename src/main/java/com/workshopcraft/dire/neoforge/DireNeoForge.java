package com.workshopcraft.dire.neoforge;

//? if neoforge {
/*import com.workshopcraft.dire.Dire;
import com.workshopcraft.dire.gas.GasEvents;
import com.workshopcraft.dire.registry.DireContent;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
//? if <1.21.2 {
/^import net.neoforged.neoforge.registries.DeferredHolder;
^///?}

@Mod(Dire.MOD_ID)
public class DireNeoForge {
    public DireNeoForge(IEventBus modBus) {
        Dire.init(FMLPaths.CONFIGDIR.get());
        //? if <1.21.2 {
        /^DireContent.GAS_MASK_MATERIAL = DeferredHolder.create(Registries.ARMOR_MATERIAL, Dire.id("gas_mask"));
        ^///?}
        modBus.addListener(DireNeoForge::onRegister);
        modBus.addListener(DireNeoForge::onTabs);
        NeoForge.EVENT_BUS.addListener(DireNeoForge::onDeath);
        NeoForge.EVENT_BUS.addListener(DireNeoForge::onUseItem);
        NeoForge.EVENT_BUS.addListener(DireNeoForge::onUseBlock);
    }

    private static void onRegister(RegisterEvent e) {
        //? if <1.21.2 {
        /^e.register(Registries.ARMOR_MATERIAL, h -> h.register(Dire.id("gas_mask"), DireContent.gasMaskMaterial()));
        ^///?}
        e.register(Registries.BLOCK, h -> DireContent.registerBlocks(h::register));
        e.register(Registries.ITEM, h -> DireContent.registerItems(h::register));
        e.register(Registries.PARTICLE_TYPE, h -> DireContent.registerParticles(h::register));
    }

    private static void onTabs(BuildCreativeModeTabContentsEvent e) {
        if (e.getTabKey() == DireContent.COMBAT_TAB) e.accept(DireContent.GAS_MASK);
        if (e.getTabKey() == DireContent.INGREDIENTS_TAB) e.accept(DireContent.BOTTLE_OF_GAS);
    }

    private static void onDeath(LivingDeathEvent e) {
        if (!e.isCanceled()) GasEvents.onDeath(e.getEntity());
    }

    private static void onUseItem(PlayerInteractEvent.RightClickItem e) {
        if (GasEvents.fillBottle(e.getEntity(), e.getLevel(), e.getHand())) {
            e.setCanceled(true);
            e.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    private static void onUseBlock(PlayerInteractEvent.RightClickBlock e) {
        if (GasEvents.lightGas(e.getEntity(), e.getLevel(), e.getHand(), e.getHitVec())
                || GasEvents.fillBottle(e.getEntity(), e.getLevel(), e.getHand())) {
            e.setCanceled(true);
            e.setCancellationResult(InteractionResult.SUCCESS);
        }
    }
}
*///?}
