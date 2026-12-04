package com.workshopcraft.dire.armor;

import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
//? if >=1.21.2 {
import net.minecraft.world.item.Item;
//?} else if >=1.20.5 {
/*import net.minecraft.core.Holder;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
*///?} else {
/*import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
*///?}

// A gas mask above leather: takes filters, right-click it in an inventory with a filter to swap.
//? if >=1.21.2 {
public class MaskItem extends Item {
    public final MaskTier tier;

    public MaskItem(MaskTier tier, Properties properties) {
        super(properties);
        this.tier = tier;
    }
//?} else if >=1.20.5 {
/*public class MaskItem extends ArmorItem {
    public final MaskTier tier;

    public MaskItem(MaskTier tier, Holder<ArmorMaterial> material, Properties properties) {
        super(material, Type.HELMET, properties);
        this.tier = tier;
    }
*///?} else {
/*public class MaskItem extends ArmorItem {
    public final MaskTier tier;

    public MaskItem(MaskTier tier, ArmorMaterial material, Properties properties) {
        super(material, Type.HELMET, properties);
        this.tier = tier;
    }
*///?}

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack self, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess carried) {
        if (action != ClickAction.SECONDARY || !slot.allowModification(player)) return false;
        return DireArmor.clickMask(self, other, player, carried::set);
    }
}
