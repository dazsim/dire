package com.workshopcraft.dire.lamp;

import com.workshopcraft.dire.DireConfig;
import com.workshopcraft.dire.DireRadiation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// a lamp lit by a uranium nugget: never goes out, keeps hostile mobs away and gives off a little radiation
public class UraniumLampBlock extends LanternBlock {
    public UraniumLampBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!level.isClientSide() && !oldState.is(this)) {
            LampWard.add(level, pos);
            level.scheduleTick(pos, this, 1);
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int every = Math.max(2, DireConfig.uraniumLampTickInterval);
        level.scheduleTick(pos, this, every);
        LampWard.add(level, pos);
        Vec3 c = Vec3.atCenterOf(pos);
        double r = DireConfig.uraniumLampRadius;
        if (r <= 0 || !level.hasNearbyAlivePlayer(c.x, c.y, c.z, r + 32.0)) return;
        for (Mob mob : level.getEntitiesOfClass(Mob.class, new AABB(pos).inflate(r), m -> m.isAlive() && m instanceof Enemy)) {
            if (LampWard.ignores(mob)) continue;
            Vec3 d = mob.position().subtract(c);
            double dist = d.length();
            if (dist > r) continue;
            Vec3 out = new Vec3(d.x, 0.0, d.z);
            if (out.lengthSqr() < 1.0E-4) out = new Vec3(random.nextDouble() - 0.5, 0.0, random.nextDouble() - 0.5);
            out = out.normalize();
            double k = 0.35 + 0.45 * (1.0 - dist / r);
            mob.push(out.x * k, mob.onGround() ? 0.25 : 0.0, out.z * k);
            //? if >=26.3 {
            /*mob.needsSync = true;
            *///?} else {
            mob.hurtMarked = true;
            //?}
            if (mob.getTarget() != null && mob.getTarget().distanceToSqr(c) < r * r) mob.setTarget(null);
            if (mob instanceof PathfinderMob pm) {
                Vec3 to = c.add(out.scale(r + 4.0));
                pm.getNavigation().moveTo(to.x, mob.getY(), to.z, 1.3);
            }
        }
        int rr = DireConfig.uraniumLampRadiationRadius;
        if (DireConfig.uraniumLampRadiation && rr > 0) {
            for (Player p : level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(rr), Player::isAlive)) {
                if (p.isCreative() || p.isSpectator() || p.distanceToSqr(c) > rr * rr) continue;
                DireRadiation.expose(p, DireConfig.uraniumLampRadiationSeconds * 20, Math.max(1, DireConfig.uraniumLampRadiationLevel));
            }
        }
    }
}
