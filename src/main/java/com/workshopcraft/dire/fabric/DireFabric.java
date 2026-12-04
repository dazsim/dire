package com.workshopcraft.dire.fabric;

//? if fabric {
import com.workshopcraft.dire.Dire;
import com.workshopcraft.dire.gas.GasEvents;
import com.workshopcraft.dire.registry.DireContent;
import net.fabricmc.api.ModInitializer;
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
        //? if >=26.1 {
        CreativeModeTabEvents.modifyOutputEvent(DireContent.COMBAT_TAB).register(e -> e.accept(DireContent.GAS_MASK));
        CreativeModeTabEvents.modifyOutputEvent(DireContent.INGREDIENTS_TAB).register(e -> e.accept(DireContent.BOTTLE_OF_GAS));
        //?} else {
        /*ItemGroupEvents.modifyEntriesEvent(DireContent.COMBAT_TAB).register(e -> e.accept(DireContent.GAS_MASK));
        ItemGroupEvents.modifyEntriesEvent(DireContent.INGREDIENTS_TAB).register(e -> e.accept(DireContent.BOTTLE_OF_GAS));
        *///?}
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> GasEvents.onDeath(entity));
        //? if >=1.21.2 {
        UseItemCallback.EVENT.register((player, level, hand) ->
                GasEvents.fillBottle(player, level, hand) ? InteractionResult.SUCCESS : InteractionResult.PASS);
        //?} else {
        /*UseItemCallback.EVENT.register((player, level, hand) ->
                GasEvents.fillBottle(player, level, hand) ? InteractionResultHolder.success(player.getItemInHand(hand)) : InteractionResultHolder.pass(player.getItemInHand(hand)));
        *///?}
        UseBlockCallback.EVENT.register((player, level, hand, hit) ->
                GasEvents.lightGas(player, level, hand, hit) || GasEvents.fillBottle(player, level, hand) ? InteractionResult.SUCCESS : InteractionResult.PASS);
    }
}
//?}
