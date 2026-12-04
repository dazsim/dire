package com.workshopcraft.dire.tonic;

import com.workshopcraft.dire.DireConfig;
import com.workshopcraft.dire.DireRadiation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
//? if <1.21.2 {
/*import net.minecraft.stats.Stats;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
*///?}

// drinking it clears radiation; milk does not
public class TonicItem extends Item {
    public TonicItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide()) {
            DireRadiation.cure(entity);
            if (DireConfig.tonicNauseaSeconds > 0) {
                //? if >=1.21.2 {
                entity.addEffect(new MobEffectInstance(MobEffects.NAUSEA, DireConfig.tonicNauseaSeconds * 20));
                //?} else {
                /*entity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, DireConfig.tonicNauseaSeconds * 20));
                *///?}
            }
        }
        //? if >=1.21.2 {
        return super.finishUsingItem(stack, level, entity);
        //?} else {
        /*if (entity instanceof ServerPlayer sp) sp.awardStat(Stats.ITEM_USED.get(this));
        if (entity instanceof Player p && p.getAbilities().instabuild) return stack;
        stack.shrink(1);
        if (stack.isEmpty()) return new ItemStack(Items.GLASS_BOTTLE);
        if (entity instanceof Player p && !p.getInventory().add(new ItemStack(Items.GLASS_BOTTLE))) p.drop(new ItemStack(Items.GLASS_BOTTLE), false);
        return stack;
        *///?}
    }
    //? if <1.21.2 {

    /*@Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    //? if >=1.20.5 {
    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 32;
    }
    //?} else {
    /^@Override
    public int getUseDuration(ItemStack stack) {
        return 32;
    }
    ^///?}

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return ItemUtils.startUsingInstantly(level, player, hand);
    }
    *///?}
}
