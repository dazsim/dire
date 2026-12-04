package com.workshopcraft.dire.client;

import com.workshopcraft.dire.Dire;
import com.workshopcraft.dire.lamp.GasSense;
import com.workshopcraft.dire.registry.DireContent;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
//? if >=26.1 {
import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
//?} else {
/*import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
*///?}

// the held safety lamp looks at the gas around the local player; vanilla has no moving block light, so held it only changes its look
public final class LampClient {
    public static final Identifier GAS_NEARBY = Dire.id("gas_nearby");
    private static int heldGas;

    private LampClient() {}

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        Player p = mc.player;
        if (p == null || mc.level == null) {
            heldGas = 0;
            return;
        }
        if (p.tickCount % 5 != 0) return;
        boolean holding = p.getMainHandItem().is(DireContent.SAFETY_LAMP_ITEM) || p.getOffhandItem().is(DireContent.SAFETY_LAMP_ITEM);
        heldGas = holding ? GasSense.level(mc.level, p.blockPosition(), BlockPos.containing(p.getEyePosition())) : 0;
    }

    static int gasFor(Object owner) {
        return owner != null && owner == Minecraft.getInstance().player ? heldGas : 0;
    }

    //? if >=26.1 {
    public record GasNearby() implements RangeSelectItemModelProperty {
        public static final MapCodec<GasNearby> CODEC = MapCodec.unit(new GasNearby());

        @Override
        public float get(ItemStack stack, ClientLevel level, ItemOwner owner, int seed) {
            return gasFor(owner);
        }

        @Override
        public MapCodec<GasNearby> type() {
            return CODEC;
        }
    }
    //?} else {
    /*public static final ClampedItemPropertyFunction PROPERTY = (stack, level, entity, seed) -> gasFor(entity) / 3.0F;
    *///?}
}
