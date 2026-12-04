package com.workshopcraft.dire.armor;

import com.workshopcraft.dire.DireConfig;
import com.workshopcraft.dire.registry.DireContent;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
//? if >=1.20.5 {
import net.minecraft.core.component.DataComponents;
//?}
//? if >=1.21.2 {
import net.minecraft.world.item.equipment.Equippable;
//?} else {
/*import net.minecraft.world.item.ArmorItem;
*///?}
//? if <1.20.5 {
/*import net.minecraft.nbt.CompoundTag;
*///?} else {
import net.minecraft.util.Unit;
//?}

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;

// Masks, filters and Meteoric Iron reinforcement: item data, gas protection and impact protection.
public final class DireArmor {
    public static final Style ACCENT = Style.EMPTY.withColor(TextColor.fromRgb(0xA08A4E));
    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final Map<LivingEntity, Long> LAST_WEAR = new WeakHashMap<>();

    private DireArmor() {}

    public static boolean takesFilter(ItemStack stack) {
        return stack.getItem() instanceof MaskItem;
    }

    public static boolean isMask(ItemStack stack) {
        return stack.is(DireContent.GAS_MASK) || takesFilter(stack);
    }

    public static FilterKind filterKind(ItemStack stack) {
        for (Map.Entry<FilterKind, Item> e : DireContent.FILTERS.entrySet()) if (stack.is(e.getValue())) return e.getKey();
        return null;
    }

    // item data

    public static FilterState filter(ItemStack stack) {
        //? if >=1.20.5 {
        return stack.get(DireContent.FILTER_COMPONENT);
        //?} else {
        /*CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains("DireFilter", 10)) return null;
        CompoundTag f = tag.getCompound("DireFilter");
        return new FilterState(f.getString("Kind"), f.getInt("Used"));
        *///?}
    }

    public static void setFilter(ItemStack stack, FilterState state) {
        //? if >=1.20.5 {
        if (state == null) stack.remove(DireContent.FILTER_COMPONENT);
        else stack.set(DireContent.FILTER_COMPONENT, state);
        //?} else {
        /*if (state == null) {
            stack.removeTagKey("DireFilter");
            return;
        }
        CompoundTag f = new CompoundTag();
        f.putString("Kind", state.kind());
        f.putInt("Used", state.used());
        stack.getOrCreateTag().put("DireFilter", f);
        *///?}
    }

    public static boolean isReinforced(ItemStack stack) {
        //? if >=1.20.5 {
        return stack.has(DireContent.REINFORCED_COMPONENT);
        //?} else {
        /*CompoundTag tag = stack.getTag();
        return tag != null && tag.getBoolean("DireReinforced");
        *///?}
    }

    public static void setReinforced(ItemStack stack) {
        //? if >=1.20.5 {
        int max = stack.getMaxDamage();
        if (max > 0) stack.set(DataComponents.MAX_DAMAGE, reinforcedMaxDamage(max));
        stack.set(DireContent.REINFORCED_COMPONENT, Unit.INSTANCE);
        //?} else {
        /*stack.getOrCreateTag().putBoolean("DireReinforced", true);
        *///?}
    }

    public static int reinforcedMaxDamage(int max) {
        return max + (int) Math.round(max * Math.max(0.0, DireConfig.reinforcedDurabilityBonus));
    }

    public static boolean isArmorPiece(ItemStack stack) {
        //? if >=1.21.2 {
        Equippable eq = stack.get(DataComponents.EQUIPPABLE);
        return eq != null && eq.slot().getType() == EquipmentSlot.Type.HUMANOID_ARMOR && stack.isDamageableItem();
        //?} else {
        /*return stack.getItem() instanceof ArmorItem && stack.isDamageableItem();
        *///?}
    }

    public static boolean canReinforce(ItemStack stack) {
        return !stack.isEmpty() && !stack.is(DireContent.GAS_MASK) && !isReinforced(stack) && isArmorPiece(stack);
    }

    // filters in and out

    // Takes the filter out of a mask. A spent filter is thrown away.
    public static ItemStack takeFilter(ItemStack mask) {
        FilterState f = filter(mask);
        if (f == null) return ItemStack.EMPTY;
        setFilter(mask, null);
        FilterKind k = f.filterKind();
        if (k == null || f.spent()) return ItemStack.EMPTY;
        ItemStack out = new ItemStack(DireContent.FILTERS.get(k));
        out.setDamageValue(Math.min(f.used(), out.getMaxDamage() - 1));
        return out;
    }

    // Puts one filter into the mask; returns the filter that was in it before, if still good.
    public static ItemStack insertFilter(ItemStack mask, ItemStack filter) {
        FilterKind k = filterKind(filter);
        ItemStack old = takeFilter(mask);
        setFilter(mask, new FilterState(k.id, filter.getDamageValue()));
        return old;
    }

    // Right-click in an inventory with a filter on the cursor (insert or swap), or with an empty cursor (take out).
    public static boolean clickMask(ItemStack mask, ItemStack carried, Player player, Consumer<ItemStack> setCarried) {
        if (!takesFilter(mask) || mask.getCount() != 1) return false;
        if (carried.isEmpty()) {
            if (filter(mask) == null) return false;
            setCarried.accept(takeFilter(mask));
        } else if (filterKind(carried) != null && carried.getCount() == 1) {
            setCarried.accept(insertFilter(mask, carried));
        } else {
            return false;
        }
        player.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + player.level().getRandom().nextFloat() * 0.4F);
        return true;
    }

    // Right-click in the world with a mask in one hand and a filter in the other.
    public static boolean useInHand(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return false;
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        boolean maskInMain = takesFilter(main);
        ItemStack mask = maskInMain ? main : off;
        ItemStack filter = maskInMain ? off : main;
        if (!takesFilter(mask) || mask.getCount() != 1 || filterKind(filter) == null || filter.getCount() != 1) return false;
        if (!player.level().isClientSide()) {
            player.setItemInHand(maskInMain ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND, insertFilter(mask, filter));
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BUNDLE_INSERT, SoundSource.PLAYERS, 0.8F, 1.0F);
        }
        return true;
    }

    // gas

    // Share of gas damage the head item stops, 0 when it is not a mask.
    public static double gasCut(ItemStack head) {
        if (head.is(DireContent.GAS_MASK)) return clamp(DireConfig.leatherMaskGasCut);
        if (!takesFilter(head)) return 0.0;
        FilterState f = filter(head);
        if (f == null || f.spent() || f.filterKind() == null) return clamp(DireConfig.leatherMaskGasCut);
        return clamp(Math.max(f.filterKind().cut(), DireConfig.leatherMaskGasCut));
    }

    // One second in gas: wears the mask and its filter, at most once per game tick.
    public static void wearMask(LivingEntity entity, ItemStack head) {
        long now = entity.level().getGameTime();
        Long last = LAST_WEAR.put(entity, now);
        if (last != null && last == now) return;
        FilterState f = filter(head);
        if (f != null && !f.spent()) setFilter(head, new FilterState(f.kind(), f.used() + 1));
        if (DireConfig.gasMaskWearPerSecond > 0) {
            //? if >=1.20.5 {
            head.hurtAndBreak(DireConfig.gasMaskWearPerSecond, entity, EquipmentSlot.HEAD);
            //?} else {
            /*head.hurtAndBreak(DireConfig.gasMaskWearPerSecond, entity, e -> e.broadcastBreakEvent(EquipmentSlot.HEAD));
            *///?}
        }
    }

    private static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    // impacts

    public static float impactDamage(LivingEntity entity, DamageSource source, float amount) {
        if (amount <= 0 || DireConfig.reinforcedImpactCutPerPiece <= 0) return amount;
        Entity attacker = source.getEntity();
        //? if >=1.21.2 {
        boolean rammer = attacker != null && attacker.is(DireContent.RAMMING_MOBS);
        //?} else {
        /*boolean rammer = attacker != null && attacker.getType().is(DireContent.RAMMING_MOBS);
        *///?}
        boolean impact = rammer || source.is(DireContent.REINFORCEMENT_RESISTS);
        if (!impact) return amount;
        int pieces = 0;
        for (EquipmentSlot slot : ARMOR) if (isReinforced(entity.getItemBySlot(slot))) pieces++;
        if (pieces == 0) return amount;
        return amount * (float) (1.0 - Math.min(0.9, pieces * DireConfig.reinforcedImpactCutPerPiece));
    }

    // tooltips

    public static void appendTooltip(ItemStack stack, List<Component> lines) {
        if (takesFilter(stack)) {
            FilterState f = filter(stack);
            FilterKind k = f == null ? null : f.filterKind();
            if (k == null) {
                lines.add(Component.translatable("tooltip.dire.no_filter").withStyle(ChatFormatting.GRAY));
            } else if (f.spent()) {
                lines.add(Component.translatable("tooltip.dire.filter_spent", Component.translatable("item.dire." + k.id)).withStyle(ChatFormatting.GRAY));
            } else {
                lines.add(Component.translatable("tooltip.dire.filter", Component.translatable("item.dire." + k.id), time(f.remaining())).withStyle(ChatFormatting.GRAY));
            }
        } else if (stack.is(DireContent.GAS_MASK)) {
            lines.add(Component.translatable("tooltip.dire.leather_mask").withStyle(ChatFormatting.GRAY));
        }
        FilterKind k = filterKind(stack);
        if (k != null) {
            int left = Math.max(0, stack.getMaxDamage() - stack.getDamageValue());
            lines.add(Component.translatable("tooltip.dire.filter_item", Math.round(k.cut() * 100), time(left)).withStyle(ChatFormatting.GRAY));
        }
        if (isReinforced(stack)) lines.add(Component.translatable("tooltip.dire.reinforced").withStyle(ACCENT));
    }

    private static String time(int seconds) {
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }
}
