package com.workshopcraft.dire.meteor;

import com.workshopcraft.dire.gas.Gas;
import com.workshopcraft.dire.registry.DireContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// one meteor's path: flight, ploughing, landing. Used by the entity and by instant catch-up strikes.
public final class MeteorFlight {
    private static final int MAX_STEPS = 6000;

    public final ServerLevel level;
    public final MeteorSize size;
    private final @Nullable Entity entity;
    private final MeteorRules rules;
    private final MeteorWork.Job job;
    private final Set<Integer> hit = new HashSet<>();
    private final double speed0;
    private final double trench;
    public Vec3 pos;
    private Vec3 dir;
    private double speed;
    private boolean contact;
    private boolean mustLand;
    private double travelled;
    private double nextGas;
    private int steps;
    public boolean done;
    public boolean shattered;

    public MeteorFlight(ServerLevel level, MeteorSize size, Vec3 start, Vec3 dir, @Nullable Entity entity) {
        this.level = level;
        this.size = size;
        this.entity = entity;
        this.pos = start;
        this.dir = dir.normalize();
        this.speed0 = size.speed;
        this.speed = size.speed;
        this.trench = size.trenchMin + level.getRandom().nextInt(size.trenchMax - size.trenchMin + 1);
        this.rules = new MeteorRules(level, size);
        this.job = MeteorWork.start(level, rules);
    }

    public Vec3 dir() {
        return dir;
    }

    // advance one tick, false once it has landed or shattered
    public boolean tick() {
        double left = speed;
        while (left > 1.0E-6 && !done) {
            double s = Math.min(0.5, left);
            left -= s;
            step(s);
        }
        return !done;
    }

    public void runToEnd() {
        while (!done) tick();
    }

    private void step(double s) {
        if (++steps > MAX_STEPS) {
            land();
            return;
        }
        Vec3 next = pos.add(dir.scale(s));
        BlockPos np = BlockPos.containing(next);
        if (!level.isLoaded(np)) {
            if (contact) land();
            else abort();
            return;
        }
        if (next.y < minY() + 1) {
            land();
            return;
        }
        if (MeteorRules.shielded(level, next, size.radius)) {
            shatter(next);
            return;
        }
        hitEntities(next);

        double r = size.radius;
        double reach = r + 0.35;
        int lo = (int) Math.floor(-reach), hi = (int) Math.ceil(reach);
        int ground = 0, blocked = 0, cells = 0;
        List<BlockPos> toBreak = new ArrayList<>();
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int dx = lo; dx <= hi; dx++) {
            for (int dy = lo; dy <= hi; dy++) {
                for (int dz = lo; dz <= hi; dz++) {
                    m.set(np.getX() + dx, np.getY() + dy, np.getZ() + dz);
                    double cx = m.getX() + 0.5 - next.x, cy = m.getY() + 0.5 - next.y, cz = m.getZ() + 0.5 - next.z;
                    if (cx * cx + cy * cy + cz * cz > reach * reach) continue;
                    cells++;
                    if (job.isQueued(m)) continue;
                    BlockState st = level.getBlockState(m);
                    if (MeteorRules.airLike(st) || MeteorRules.isLiquid(st)) continue;
                    boolean soft = st.getCollisionShape(level, m).isEmpty();
                    if (soft) {
                        if (size != MeteorSize.SMALL && rules.mayBreak(m, st)) toBreak.add(m.immutable());
                        continue;
                    }
                    if (MeteorRules.isTree(st)) {
                        if (rules.mayBreak(m, st)) toBreak.add(m.immutable());
                        else blocked++;
                        continue;
                    }
                    ground++;
                    if (size != MeteorSize.SMALL && rules.mayBreak(m, st)) toBreak.add(m.immutable());
                    else blocked++;
                }
            }
        }

        if (size == MeteorSize.SMALL) {
            if (ground > 0 || blocked > 0) {
                land();
                return;
            }
        } else {
            if (blocked > Math.max(1, cells * 0.12)) {
                if (!contact) firstContact(pos);
                land();
                return;
            }
            if (ground > 0 && !contact) firstContact(next);
        }
        toBreak.forEach(job::breakAt);
        pos = next;
        if (!contact) return;

        travelled += s;
        if (ground == 0) {
            dir = new Vec3(dir.x, dir.y - 0.03, dir.z).normalize();
        } else {
            speed = Math.max(0.35, speed0 * (1.0 - 0.8 * travelled / trench));
            if (mustLand) {
                land();
                return;
            }
        }
        if (travelled >= nextGas) {
            nextGas = travelled + 3.0;
            BlockPos at = BlockPos.containing(pos.subtract(dir.scale(r + 1.0)));
            job.then(() -> Gas.release(level, at, size == MeteorSize.LARGE ? 6 : 3));
        }
        if (travelled >= trench) {
            if (ground > 0) land();
            else mustLand = true;
        }
    }

    private int minY() {
        //? if >=1.21.2 {
        return level.getMinY();
        //?} else {
        /*return level.getMinBuildHeight();
        *///?}
    }

    private void firstContact(Vec3 at) {
        contact = true;
        Vec3 flat = new Vec3(dir.x, 0.0, dir.z);
        if (flat.lengthSqr() < 1.0E-4) flat = new Vec3(1.0, 0.0, 0.0);
        dir = flat.normalize().scale(0.99).add(0.0, -0.1, 0.0).normalize();
        level.explode(entity, damageSource(), null, at.x, at.y, at.z, size.blastPower, false, Level.ExplosionInteraction.NONE);
        float vol = size == MeteorSize.LARGE ? 12.0F : 6.0F;
        level.playSound(null, at.x, at.y, at.z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, vol, 0.55F);
        level.sendParticles(ParticleTypes.LAVA, at.x, at.y, at.z, 30, size.radius, size.radius * 0.5, size.radius, 0.1);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y + size.radius, at.z, 20, size.radius, 1.0, size.radius, 0.02);
    }

    public DamageSource damageSource() {
        //? if >=1.21.2 {
        var holder = level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(DireContent.METEOR_DAMAGE);
        //?} else {
        /*var holder = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DireContent.METEOR_DAMAGE);
        *///?}
        return entity != null ? new DamageSource(holder, entity) : new DamageSource(holder);
    }

    private void hitEntities(Vec3 c) {
        double r = size.radius;
        AABB box = new AABB(c.x - r, c.y - r, c.z - r, c.x + r, c.y + r, c.z + r).inflate(0.4);
        for (Entity e : level.getEntities(entity, box, e -> e instanceof LivingEntity && e.isAlive())) {
            if (hit.contains(e.getId())) continue;
            AABB b = e.getBoundingBox();
            double dx = Math.max(Math.max(b.minX - c.x, 0.0), c.x - b.maxX);
            double dy = Math.max(Math.max(b.minY - c.y, 0.0), c.y - b.maxY);
            double dz = Math.max(Math.max(b.minZ - c.z, 0.0), c.z - b.maxZ);
            if (dx * dx + dy * dy + dz * dz > (r + 0.3) * (r + 0.3)) continue;
            hit.add(e.getId());
            //? if >=1.21.2 {
            e.hurtServer(level, damageSource(), size.damage());
            //?} else {
            /*e.hurt(damageSource(), size.damage());
            *///?}
            double k = size == MeteorSize.SMALL ? 0.6 : 1.5;
            e.push(dir.x * k, 0.4, dir.z * k);
            //? if >=26.3 {
            /*e.needsSync = true;
            *///?} else {
            e.hurtMarked = true;
            //?}
        }
    }

    private void shatter(Vec3 at) {
        done = true;
        shattered = true;
        pos = at;
        double r = Math.max(1.0, size.radius);
        level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y, at.z, 4 + (int) r * 2, r * 0.6, r * 0.6, r * 0.6, 0.0);
        level.sendParticles(ParticleTypes.LAVA, at.x, at.y, at.z, 25, r, r, r, 0.2);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, 40, r, r, r, 0.05);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 4.0F, 0.5F);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 4.0F, 0.6F);
        int count = switch (size) {
            case SMALL -> 1;
            case MEDIUM -> 3;
            case LARGE -> 6;
        };
        ItemEntity drop = new ItemEntity(level, at.x, at.y, at.z, new ItemStack(DireContent.RAW_METEORIC_IRON, count));
        drop.setDefaultPickUpDelay();
        level.addFreshEntity(drop);
        job.seal();
    }

    // flew into unloaded chunks before touching the ground: it just burns up
    private void abort() {
        done = true;
        job.seal();
    }

    private void land() {
        done = true;
        if (size == MeteorSize.SMALL) landSmall();
        else landBig();
        job.seal();
    }

    private void landSmall() {
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 2.0F, 0.5F);
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.5F, 0.8F);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.x, pos.y, pos.z, 12, 0.3, 0.3, 0.3, 0.02);
        level.sendParticles(ParticleTypes.LAVA, pos.x, pos.y, pos.z, 6, 0.2, 0.2, 0.2, 0.1);
        BlockPos p = BlockPos.containing(pos);
        for (int i = 0; i < 4; i++) {
            BlockState st = level.getBlockState(p);
            boolean occupied = !level.getEntitiesOfClass(LivingEntity.class, new AABB(p)).isEmpty();
            if (!occupied && (job.isQueued(p) || MeteorRules.airLike(st) || st.canBeReplaced())) {
                job.place(p, DireContent.METEORIC_IRON_ORE.defaultBlockState());
                break;
            }
            p = BlockPos.containing(pos.subtract(dir.scale(i + 1)));
        }
        Vec3 at = pos.add(0.0, 1.0, 0.0);
        job.then(() -> job.spawnDrops(at));
    }

    private void landBig() {
        double br = size.radius, cr = size.craterRadius;
        // a bowl cut down from the ground around the rest point, with the ball sunk in its floor
        double gy = groundAround(pos, cr + 1.0);
        double depth = br + 1.0;
        Vec3 c = new Vec3(pos.x, gy - depth + br * 0.6, pos.z);
        BlockPos cp = BlockPos.containing(c);
        int R = (int) Math.ceil(cr) + 1;
        int top0 = (int) Math.ceil(gy + cr);
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int y = top0; y >= (int) Math.floor(gy - depth) - 1; y--) {
            for (int dx = -R; dx <= R; dx++) {
                for (int dz = -R; dz <= R; dz++) {
                    m.set(cp.getX() + dx, y, cp.getZ() + dz);
                    double hx = m.getX() + 0.5 - c.x, hz = m.getZ() + 0.5 - c.z;
                    double d2 = (hx * hx + hz * hz) / (cr * cr);
                    if (d2 > 1.0) continue;
                    if (m.getY() + 0.5 < gy - depth * (1.0 - d2)) continue;
                    if (dist2(m, c) <= br * br) continue;
                    job.breakAt(m.immutable());
                }
            }
        }

        double oreShare = size == MeteorSize.LARGE ? 0.45 : 0.35;
        int B = (int) Math.ceil(br) + 1;
        List<BlockPos> top = new ArrayList<>();
        for (int dx = -B; dx <= B; dx++) {
            for (int dy = -B; dy <= B; dy++) {
                for (int dz = -B; dz <= B; dz++) {
                    m.set(cp.getX() + dx, cp.getY() + dy, cp.getZ() + dz);
                    if (dist2(m, c) > br * br) continue;
                    BlockState rock;
                    if (level.getRandom().nextDouble() < oreShare) {
                        rock = level.getRandom().nextDouble() < com.workshopcraft.dire.DireConfig.meteorUraniumOreChance
                                ? DireContent.METEORIC_URANIUM_ORE.defaultBlockState() : DireContent.METEORIC_IRON_ORE.defaultBlockState();
                    } else {
                        rock = Blocks.STONE.defaultBlockState();
                    }
                    job.place(m.immutable(), rock);
                    if (m.getY() + 0.5 > c.y + br * 0.3 && dist2(m.above(), c) > br * br) top.add(m.immutable());
                }
            }
        }

        if (size == MeteorSize.LARGE && !top.isEmpty()) {
            java.util.Collections.shuffle(top, new java.util.Random(level.getRandom().nextLong()));
            for (int i = 0; i < Math.min(4, top.size()); i++) job.place(top.get(i), DireContent.METEOR_VENT.defaultBlockState());
        }

        Vec3 dropAt = c.add(0.0, br + 1.0, 0.0);
        BlockPos gasAt = BlockPos.containing(dropAt);
        int gas = size == MeteorSize.LARGE ? 48 : 32;
        job.then(() -> {
            job.spawnDrops(dropAt);
            Gas.release(level, gasAt, gas);
            level.playSound(null, c.x, c.y, c.z, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 4.0F, 0.5F);
        });
    }

    // surface height around a point: median of the solid ground on a ring
    private double groundAround(Vec3 at, double ring) {
        List<Integer> hs = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4.0;
            int x = (int) Math.floor(at.x + Math.cos(a) * ring), z = (int) Math.floor(at.z + Math.sin(a) * ring);
            if (!level.isLoaded(new BlockPos(x, (int) at.y, z))) continue;
            hs.add(level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z));
        }
        if (hs.isEmpty()) return at.y;
        java.util.Collections.sort(hs);
        double h = hs.get(hs.size() / 2);
        return Mth.clamp(h, at.y - size.radius - 3.0, at.y + size.radius + 3.0);
    }

    private static double dist2(BlockPos p, Vec3 c) {
        double x = p.getX() + 0.5 - c.x, y = p.getY() + 0.5 - c.y, z = p.getZ() + 0.5 - c.z;
        return x * x + y * y + z * z;
    }

    // random entry direction, 20 to 40 degrees below the horizon
    public static Vec3 randomDir(net.minecraft.util.RandomSource random, float yawDeg) {
        double pitch = Math.toRadians(20.0 + random.nextDouble() * 20.0);
        double yaw = Math.toRadians(yawDeg);
        double h = Math.cos(pitch);
        return new Vec3(-Mth.sin((float) yaw) * h, -Math.sin(pitch), Mth.cos((float) yaw) * h);
    }
}
