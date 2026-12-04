package com.workshopcraft.dire.neoforge;

//? if neoforge {
/*import com.workshopcraft.dire.Dire;
import com.workshopcraft.dire.armor.DireArmor;
import com.workshopcraft.dire.gas.GasEvents;
import com.workshopcraft.dire.meteor.MeteorCommand;
import com.workshopcraft.dire.meteor.MeteorPlatform;
import com.workshopcraft.dire.meteor.MeteorWork;
import com.workshopcraft.dire.registry.DireContent;
import com.workshopcraft.dire.tonic.Tonic;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
//? if >=26.1 {
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
//?} else {
/^import net.neoforged.neoforge.event.level.BlockEvent;
^///?}
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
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
        /^DireContent.armorMaterials().keySet().forEach(id -> DireContent.MATERIALS.put(id, DeferredHolder.create(Registries.ARMOR_MATERIAL, Dire.id(id))));
        ^///?}
        modBus.addListener(DireNeoForge::onRegister);
        modBus.addListener(DireNeoForge::onTabs);
        NeoForge.EVENT_BUS.addListener(DireNeoForge::onDeath);
        NeoForge.EVENT_BUS.addListener(DireNeoForge::onUseItem);
        NeoForge.EVENT_BUS.addListener(DireNeoForge::onUseBlock);
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> Dire.serverTick(e.getServer()));
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> MeteorWork.clear());
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> MeteorCommand.register(e.getDispatcher()));
        MeteorPlatform.fakePlayer = FakePlayerFactory::getMinecraft;
        //? if >=26.1 {
        MeteorPlatform.breakCheck = (level, pos, state, player) -> !NeoForge.EVENT_BUS.post(new BreakBlockEvent(level, pos, state, player)).isCanceled();
        //?} else {
        /^MeteorPlatform.breakCheck = (level, pos, state, player) -> !NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos, state, player)).isCanceled();
        ^///?}
    }

    private static void onRegister(RegisterEvent e) {
        //? if <1.21.2 {
        /^e.register(Registries.ARMOR_MATERIAL, h -> DireContent.armorMaterials().forEach((id, m) -> h.register(Dire.id(id), m)));
        ^///?}
        e.register(Registries.DATA_COMPONENT_TYPE, h -> DireContent.registerComponents(h::register));
        e.register(Registries.RECIPE_SERIALIZER, h -> DireContent.registerRecipeSerializers(h::register));
        e.register(Registries.BLOCK, h -> DireContent.registerBlocks(h::register));
        e.register(Registries.ITEM, h -> DireContent.registerItems(h::register));
        e.register(Registries.PARTICLE_TYPE, h -> DireContent.registerParticles(h::register));
        e.register(Registries.ENTITY_TYPE, h -> DireContent.registerEntityTypes(h::register));
    }

    private static void onTabs(BuildCreativeModeTabContentsEvent e) {
        DireContent.tabItems(e.getTabKey()).forEach(e::accept);
    }

    private static void onDeath(LivingDeathEvent e) {
        if (!e.isCanceled()) GasEvents.onDeath(e.getEntity());
    }

    private static void onUseItem(PlayerInteractEvent.RightClickItem e) {
        if (DireArmor.useInHand(e.getEntity(), e.getHand()) || GasEvents.fillBottle(e.getEntity(), e.getLevel(), e.getHand())) {
            e.setCanceled(true);
            e.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    private static void onUseBlock(PlayerInteractEvent.RightClickBlock e) {
        if (Tonic.useOnBlock(e.getEntity(), e.getLevel(), e.getHand(), e.getHitVec())
                || GasEvents.lightGas(e.getEntity(), e.getLevel(), e.getHand(), e.getHitVec())
                || GasEvents.fillBottle(e.getEntity(), e.getLevel(), e.getHand())) {
            e.setCanceled(true);
            e.setCancellationResult(InteractionResult.SUCCESS);
        }
    }
}
*///?}
