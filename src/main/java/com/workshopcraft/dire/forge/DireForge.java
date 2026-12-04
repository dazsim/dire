package com.workshopcraft.dire.forge;

//? if forge {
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
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.server.ServerLifecycleHooks;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.RegisterEvent;

@Mod(Dire.MOD_ID)
public class DireForge {
    public DireForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        Dire.init(FMLPaths.CONFIGDIR.get());
        modBus.addListener(DireForge::onRegister);
        modBus.addListener(DireForge::onTabs);
        MinecraftForge.EVENT_BUS.addListener(DireForge::onDeath);
        MinecraftForge.EVENT_BUS.addListener(DireForge::onUseItem);
        MinecraftForge.EVENT_BUS.addListener(DireForge::onUseBlock);
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent e) -> {
            if (e.phase == TickEvent.Phase.END && ServerLifecycleHooks.getCurrentServer() != null) Dire.serverTick(ServerLifecycleHooks.getCurrentServer());
        });
        MinecraftForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> MeteorWork.clear());
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> MeteorCommand.register(e.getDispatcher()));
        MeteorPlatform.fakePlayer = FakePlayerFactory::getMinecraft;
        MeteorPlatform.breakCheck = (level, pos, state, player) -> !MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos, state, player));
        if (FMLEnvironment.dist == Dist.CLIENT) DireForgeClient.init(modBus);
    }

    private static void onRegister(RegisterEvent e) {
        e.register(Registries.BLOCK, h -> DireContent.registerBlocks(h::register));
        e.register(Registries.ITEM, h -> DireContent.registerItems(h::register));
        e.register(Registries.PARTICLE_TYPE, h -> DireContent.registerParticles(h::register));
        e.register(Registries.ENTITY_TYPE, h -> DireContent.registerEntityTypes(h::register));
        e.register(Registries.RECIPE_SERIALIZER, h -> DireContent.registerRecipeSerializers(h::register));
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
