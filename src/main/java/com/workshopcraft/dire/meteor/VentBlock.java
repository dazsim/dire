package com.workshopcraft.dire.meteor;

import com.workshopcraft.dire.DireConfig;
import com.workshopcraft.dire.DireRadiation;
import com.workshopcraft.dire.gas.Gas;
import com.workshopcraft.dire.registry.DireContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

// a crack in a large meteor that keeps breathing out gas and radiation until it is mined
public class VentBlock extends Block {
    public VentBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!level.isClientSide() && !oldState.is(this)) level.scheduleTick(pos, this, DireConfig.meteorVentIntervalTicks);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos up = pos.above();
        if (MeteorRules.airLike(level.getBlockState(up))) Gas.release(level, up, DireConfig.meteorVentGasAmount);
        int r = DireConfig.meteorVentRadiationRadius;
        if (r > 0 && DireConfig.meteorVentRadiationSeconds > 0) {
            AABB box = new AABB(pos).inflate(r);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive)) {
                if (e instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
                if (e.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > r * r) continue;
                DireRadiation.expose(e, DireConfig.meteorVentRadiationSeconds * 20, Math.max(1, DireConfig.meteorVentRadiationLevel));
            }
        }
        level.scheduleTick(pos, this, DireConfig.meteorVentIntervalTicks);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!MeteorRules.airLike(level.getBlockState(pos.above())) && !level.getBlockState(pos.above()).canBeReplaced()) return;
        double x = pos.getX() + 0.5, y = pos.getY() + 1.0, z = pos.getZ() + 0.5;
        for (int i = 0; i < 3; i++) {
            level.addAlwaysVisibleParticle(DireContent.VENT_PLUME, x + (random.nextDouble() - 0.5) * 0.6, y + random.nextDouble() * 0.3,
                    z + (random.nextDouble() - 0.5) * 0.6, 0.0, 0.0, 0.0);
        }
        if (random.nextInt(3) == 0) {
            level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, x + (random.nextDouble() - 0.5) * 0.4, y, z + (random.nextDouble() - 0.5) * 0.4,
                    0.0, 0.05, 0.0);
        }
        if (random.nextInt(6) == 0) level.addParticle(ParticleTypes.LAVA, x, y, z, 0.0, 0.0, 0.0);
    }
}
