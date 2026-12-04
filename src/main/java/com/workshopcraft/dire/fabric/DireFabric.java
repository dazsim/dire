package com.workshopcraft.dire.fabric;

//? if fabric {
import com.workshopcraft.dire.Dire;
import com.workshopcraft.dire.armor.DireArmor;
import com.workshopcraft.dire.gas.GasEvents;
import com.workshopcraft.dire.meteor.MeteorCommand;
import com.workshopcraft.dire.meteor.MeteorPlatform;
import com.workshopcraft.dire.meteor.MeteorWork;
import com.workshopcraft.dire.registry.DireContent;
import com.workshopcraft.dire.tonic.Tonic;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.InteractionResult;
//? if >=26.1 {
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
//?} else {
/*import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
*///?}
//? if <1.21.2 {
/*import net.minecraft.world.InteractionResultHolder;
*///?}

public class DireFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Dire.init(FabricLoader.getInstance().getConfigDir());
        DireContent.registerAllDirect();
        for (var tab : DireContent.TABS) {
            //? if >=26.1 {
            CreativeModeTabEvents.modifyOutputEvent(tab).register(e -> DireContent.tabItems(tab).forEach(e::accept));
            //?} else {
            /*ItemGroupEvents.modifyEntriesEvent(tab).register(e -> DireContent.tabItems(tab).forEach(e::accept));
            *///?}
        }
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> GasEvents.onDeath(entity));
        //? if >=1.21.2 {
        UseItemCallback.EVENT.register((player, level, hand) ->
                DireArmor.useInHand(player, hand) || GasEvents.fillBottle(player, level, hand) ? InteractionResult.SUCCESS : InteractionResult.PASS);
        //?} else {
        /*UseItemCallback.EVENT.register((player, level, hand) ->
                DireArmor.useInHand(player, hand) || GasEvents.fillBottle(player, level, hand) ? InteractionResultHolder.success(player.getItemInHand(hand)) : InteractionResultHolder.pass(player.getItemInHand(hand)));
        *///?}
        UseBlockCallback.EVENT.register((player, level, hand, hit) ->
                Tonic.useOnBlock(player, level, hand, hit) || GasEvents.lightGas(player, level, hand, hit) || GasEvents.fillBottle(player, level, hand) ? InteractionResult.SUCCESS : InteractionResult.PASS);
        MeteorPlatform.fakePlayer = FakePlayer::get;
        MeteorPlatform.breakCheck = (level, pos, state, player) ->
                PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(level, player, pos, state, level.getBlockEntity(pos));
        ServerTickEvents.END_SERVER_TICK.register(Dire::serverTick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> MeteorWork.clear());
        CommandRegistrationCallback.EVENT.register((dispatcher, registries, env) -> MeteorCommand.register(dispatcher));
    }
}
//?}
