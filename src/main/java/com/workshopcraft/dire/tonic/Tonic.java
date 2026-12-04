package com.workshopcraft.dire.tonic;

import com.workshopcraft.dire.registry.DireContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;

// bicarb tonic: salt and a calcite block thrown into a full water cauldron, then bottled
public final class Tonic {
    private Tonic() {}

    // called from every item entity tick, cheap until the item actually sits in a full water cauldron
    public static void itemTick(ItemEntity item) {
        if (item.tickCount % 10 != 0 || !(item.level() instanceof ServerLevel level) || item.isRemoved()) return;
        ItemStack stack = item.getItem();
        boolean salt = stack.is(DireContent.TONIC_SALT);
        if (!salt && !stack.is(DireContent.TONIC_MINERAL)) return;
        BlockPos pos = item.blockPosition();
        BlockState state = level.getBlockState(pos);
        if (!state.is(Blocks.WATER_CAULDRON) || state.getValue(LayeredCauldronBlock.LEVEL) < 3) return;
        List<ItemEntity> others = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos), e -> e != item && e.isAlive()
                && e.getItem().is(salt ? DireContent.TONIC_MINERAL : DireContent.TONIC_SALT));
        if (others.isEmpty()) return;
        shrink(item);
        shrink(others.get(0));
        level.setBlockAndUpdate(pos, DireContent.TONIC_CAULDRON.defaultBlockState());
        level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0F, 1.2F);
        level.sendParticles(ParticleTypes.BUBBLE_POP, pos.getX() + 0.5, pos.getY() + 0.95, pos.getZ() + 0.5, 12, 0.25, 0.05, 0.25, 0.02);
    }

    private static void shrink(ItemEntity e) {
        ItemStack s = e.getItem().copy();
        s.shrink(1);
        if (s.isEmpty()) e.discard();
        else e.setItem(s);
    }

    // glass bottle on a tonic cauldron
    public static boolean useOnBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(Items.GLASS_BOTTLE) || player.isSpectator()) return false;
        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        if (!state.is(DireContent.TONIC_CAULDRON)) return false;
        if (level.isClientSide()) return true;
        player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(DireContent.BICARB_TONIC)));
        int left = state.getValue(TonicCauldronBlock.LEVEL) - 1;
        level.setBlockAndUpdate(pos, left > 0 ? state.setValue(TonicCauldronBlock.LEVEL, left) : Blocks.CAULDRON.defaultBlockState());
        level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
        return true;
    }
}
