package com.workshopcraft.dire.corpse;

import com.workshopcraft.dire.Dire;
import com.workshopcraft.dire.DireConfig;
import com.workshopcraft.dire.gas.Gas;
import com.workshopcraft.dire.registry.DireContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
//? if >=1.20.5 {
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
//?}
//? if >=26.1 {
import net.minecraft.world.level.gamerules.GameRules;
//?} else {
/*import net.minecraft.world.level.GameRules;
*///?}

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

// mob corpses: made on death in place of the loot, harvested by hitting, despawn into normal drops
public final class Corpses {
    private static final Set<LivingEntity> CORPSED = Collections.newSetFromMap(new WeakHashMap<>());

    private Corpses() {}

    public static boolean corpsed(LivingEntity e) {
        return CORPSED.contains(e);
    }

    static boolean isType(Entity e, TagKey<EntityType<?>> tag) {
        //? if >=1.21.2 {
        return e.is(tag);
        //?} else {
        /*return e.getType().is(tag);
        *///?}
    }

    // called from LivingEntity.die just before the death loot drops
    public static void onDie(LivingEntity e, DamageSource source) {
        if (!(e.level() instanceof ServerLevel level) || e instanceof Player) return;
        if (!DireConfig.corpses || !DireConfig.mobCorpses || !isType(e, DireContent.LEAVES_CORPSE)) return;
        boolean byPlayer = source.getEntity() instanceof Player || e.getKillCredit() instanceof Player;
        if (!byPlayer && !DireConfig.corpsesFromUnattendedKills) return;
        CorpseKind kind = isType(e, DireContent.CORPSE_FLIPS) ? CorpseKind.SPIDER
                : isType(e, DireContent.CORPSE_BONE_PILE) ? CorpseKind.BONES
                : isType(e, DireContent.CORPSE_FALLS_SIDEWAYS) ? CorpseKind.FALL_SIDE : CorpseKind.FALL_BACK;
        float yaw = e.yBodyRot;
        float w = e.getBbWidth();
        float h = e.getBbHeight();
        if (e.getY() < PlayerCorpses.minY(level)) return;
        Vec3 at = safeSpot(level, e.position());
        CorpseEntity c = CorpseEntity.create(level, kind, at, yaw, w, h);
        c.setLook(EntityType.getKey(e.getType()).toString(), CorpseLook.capture(e));
        c.byPlayer = byPlayer;
        // the body ends up lying beside where it stood, so the hitbox sits on it
        Vec3 shift = fallShift(kind, yaw, h, c.side());
        c.place(at.x + shift.x, at.y, at.z + shift.z, yaw);
        int gas = gasFor(e);
        int puff = (int) Math.round(gas * DireConfig.corpseGasOnDeath);
        c.gasLeft = gas - puff;
        makeRoom(level, c.position());
        if (!level.addFreshEntity(c)) return;
        CORPSED.add(e);
        // the corpse takes over the death animation, so the mob itself goes next tick
        e.deathTime = Math.max(e.deathTime, 19);
        if (puff > 0) Gas.release(level, BlockPos.containing(e.getX(), e.getY() + h * 0.5, e.getZ()), puff);
    }

    // up out of lava or a wall, otherwise down onto the floor
    static Vec3 safeSpot(ServerLevel level, Vec3 pos) {
        BlockPos start = BlockPos.containing(pos);
        BlockPos b = start;
        int max = PlayerCorpses.maxY(level);
        for (int i = 0; i < 96 && b.getY() < max; i++) {
            if (!level.getFluidState(b).is(FluidTags.LAVA) && !level.getBlockState(b).isSuffocating(level, b)) break;
            b = b.above();
        }
        return b.equals(start) ? settle(level, pos) : new Vec3(pos.x, b.getY(), pos.z);
    }

    // drop to the floor (or a liquid surface) below, no further than 32 blocks
    static Vec3 settle(ServerLevel level, Vec3 pos) {
        BlockPos b = BlockPos.containing(pos);
        int min = PlayerCorpses.minY(level);
        for (int i = 0; i < 32; i++) {
            BlockPos below = b.below();
            if (below.getY() < min) return pos;
            if (!level.getBlockState(below).getCollisionShape(level, below).isEmpty() || !level.getFluidState(below).isEmpty()) {
                return i == 0 ? pos : new Vec3(pos.x, b.getY(), pos.z);
            }
            b = below;
        }
        return pos;
    }

    public static Vec3 fallShift(CorpseKind kind, float yaw, float h, int side) {
        double rad = Math.toRadians(yaw);
        double half = h / 2.0;
        return switch (kind) {
            case FALL_BACK, PLAYER -> new Vec3(Math.sin(rad) * half, 0, -Math.cos(rad) * half);
            case FALL_SIDE -> new Vec3(Math.cos(rad) * half * side, 0, Math.sin(rad) * half * side);
            default -> Vec3.ZERO;
        };
    }

    public static int gasFor(Entity e) {
        if (isType(e, DireContent.LARGE_GAS_SOURCES)) return DireConfig.creeperGasAmount;
        if (isType(e, DireContent.SMALL_GAS_SOURCES)) return DireConfig.zombieGasAmount;
        return 0;
    }

    private static void makeRoom(ServerLevel level, Vec3 at) {
        int cap = DireConfig.corpseCapCount;
        if (cap <= 0) return;
        double r = Math.max(1, DireConfig.corpseCapRadius);
        List<CorpseEntity> near = level.getEntitiesOfClass(CorpseEntity.class, new AABB(at.x - r, at.y - r, at.z - r, at.x + r, at.y + r, at.z + r),
                c -> c.kind() != CorpseKind.PLAYER && !c.isRemoved());
        if (near.size() < cap) return;
        near.sort(Comparator.comparingLong(CorpseEntity::born));
        for (int i = 0; i <= near.size() - cap; i++) despawn(level, near.get(i));
    }

    public static void despawn(ServerLevel level, CorpseEntity c) {
        if (c.isRemoved()) return;
        if (DireConfig.corpseDespawnDropsLoot && mobLoot(level)) dropLoot(level, c, null);
        c.discard();
    }

    static void hit(ServerLevel level, CorpseEntity c, Player player) {
        if (c.isRemoved()) return;
        int hits = c.hits() + 1;
        c.setHits(hits);
        boolean bones = c.kind() == CorpseKind.BONES;
        level.playSound(null, c.getX(), c.getY(), c.getZ(), bones ? SoundEvents.BONE_BLOCK_BREAK : SoundEvents.SLIME_BLOCK_BREAK, SoundSource.NEUTRAL, 0.8F,
                0.8F + level.getRandom().nextFloat() * 0.3F);
        level.sendParticles(bones ? ParticleTypes.POOF : ParticleTypes.DAMAGE_INDICATOR, c.getX(), c.getY() + 0.3, c.getZ(), 4, 0.3, 0.1, 0.3, 0.02);
        if (hits < Math.max(1, DireConfig.corpseHarvestHits)) return;
        if (mobLoot(level)) {
            dropLoot(level, c, player);
            extraDrops(level, c, player);
        }
        c.discard();
    }

    // hook for tool-specific extras, e.g. a sword on a spider; rolls dire:corpse/<mob> when the tool is in dire:corpse_cutting_tools
    static void extraDrops(ServerLevel level, CorpseEntity c, Player player) {
        if (!player.getMainHandItem().is(DireContent.CORPSE_CUTTING_TOOLS)) return;
        EntityType<?> type = CorpseLook.type(c.mobId());
        if (type == null) return;
        var key = EntityType.getKey(type);
        LivingEntity dummy = dummy(level, c, player);
        if (dummy == null) return;
        roll(level, dummy, Dire.id("corpse/" + key.getNamespace() + "/" + key.getPath()), level.damageSources().playerAttack(player), player);
    }

    static void dropLoot(ServerLevel level, CorpseEntity c, @Nullable Player player) {
        LivingEntity dummy = dummy(level, c, player);
        if (dummy == null) return;
        DamageSource src = player != null ? level.damageSources().playerAttack(player) : level.damageSources().generic();
        //? if >=26.1 {
        dummy.getLootTable().ifPresent(key -> roll(level, dummy, key.identifier(), src, player));
        //?} else if >=1.20.5 {
        /*roll(level, dummy, dummy.getLootTable().location(), src, player);
        *///?} else {
        /*roll(level, dummy, dummy.getLootTable(), src, player);
        *///?}
    }

    private static @Nullable LivingEntity dummy(ServerLevel level, CorpseEntity c, @Nullable Player player) {
        if (!(CorpseLook.make(level, c.mobId(), c.look()) instanceof LivingEntity e)) return null;
        e.setPos(c.getX(), c.getY() + 0.3, c.getZ());
        if (player != null) {
            //? if >=26.1 {
            e.setLastHurtByPlayer(player, 100);
            //?} else {
            /*e.setLastHurtByPlayer(player);
            *///?}
        }
        return e;
    }

    private static void roll(ServerLevel level, LivingEntity dummy, net.minecraft.resources.Identifier id, DamageSource src, @Nullable Player player) {
        //? if >=1.20.5 {
        LootTable table = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, id));
        //?} else {
        /*LootTable table = level.getServer().getLootData().getLootTable(id);
        *///?}
        if (table == LootTable.EMPTY) return;
        LootParams.Builder b = new LootParams.Builder(level)
                .withParameter(LootContextParams.THIS_ENTITY, dummy)
                .withParameter(LootContextParams.ORIGIN, dummy.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE, src)
                //? if >=1.20.5 {
                .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, src.getEntity())
                .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, src.getDirectEntity());
                //?} else {
                /*.withOptionalParameter(LootContextParams.KILLER_ENTITY, src.getEntity())
                .withOptionalParameter(LootContextParams.DIRECT_KILLER_ENTITY, src.getDirectEntity());
                *///?}
        if (player != null) b = b.withParameter(LootContextParams.LAST_DAMAGE_PLAYER, player).withLuck(player.getLuck());
        LootParams params = b.create(LootContextParamSets.ENTITY);
        //? if >=26.1 {
        table.getRandomItems(params, dummy.getLootTableSeed(), stack -> dummy.spawnAtLocation(level, stack));
        //?} else {
        /*table.getRandomItems(params, dummy.getLootTableSeed(), dummy::spawnAtLocation);
        *///?}
    }

    static boolean mobLoot(ServerLevel level) {
        //? if >=26.1 {
        return level.getGameRules().get(GameRules.MOB_DROPS);
        //?} else {
        /*return level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT);
        *///?}
    }
}
