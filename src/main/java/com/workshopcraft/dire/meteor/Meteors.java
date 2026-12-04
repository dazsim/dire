package com.workshopcraft.dire.meteor;

import com.workshopcraft.dire.Dire;
import com.workshopcraft.dire.DireConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

// meteor showers, strikes and launching
public final class Meteors {
    private static final long DAY = 24000L;
    private static final int CATCH_UP_PER_TICK = 2;

    private Meteors() {}

    public record Launch(Vec3 start, Vec3 dir, boolean live, int ticks) {}

    public static long clock(ServerLevel overworld) {
        //? if >=26.1 {
        return overworld.getOverworldClockTime();
        //?} else {
        /*return overworld.getDayTime();
        *///?}
    }

    public static void tick(MinecraftServer server) {
        MeteorWork.tick(server);
        ServerLevel ow = server.overworld();
        if (ow == null) return;
        MeteorData d = MeteorData.get(ow);
        long now = clock(ow);
        long day = Math.floorDiv(now, DAY);
        if (DireConfig.meteorsEnabled && server.getTickCount() % 20 == 0) {
            if (d.nextShowerDay < 0) {
                d.nextShowerDay = day + Math.max(1, DireConfig.meteorFirstShowerDays);
                d.changed();
            }
            if (day >= d.nextShowerDay - 7) planShower(d, ow, -1);
        }
        if (d.strikes.isEmpty()) return;
        long game = ow.getGameTime();
        int caught = 0;
        List<MeteorData.Strike> due = new ArrayList<>();
        for (Iterator<MeteorData.Strike> it = d.strikes.iterator(); it.hasNext(); ) {
            MeteorData.Strike s = it.next();
            if (s.command()) {
                if (game >= s.due()) {
                    due.add(s);
                    it.remove();
                }
                continue;
            }
            if (now < s.due()) continue;
            long late = now - s.due();
            if (!DireConfig.meteorsEnabled || late > DAY || (late > 600 && !DireConfig.meteorCatchUpWhileSleeping)) {
                it.remove();
                d.changed();
                continue;
            }
            if (late > 600) {
                if (caught >= CATCH_UP_PER_TICK) continue;
                caught++;
            }
            if (players(ow).isEmpty()) continue;
            due.add(s);
            it.remove();
        }
        if (due.isEmpty()) return;
        d.changed();
        for (MeteorData.Strike s : due) {
            try {
                if (s.command()) fireCommandStrike(server, s);
                else fireShowerStrike(ow, s, now - s.due() > 600);
            } catch (RuntimeException ex) {
                Dire.LOG.warn("Meteor strike failed", ex);
            }
        }
    }

    private static List<ServerPlayer> players(ServerLevel level) {
        List<ServerPlayer> out = new ArrayList<>();
        for (ServerPlayer p : level.players()) if (!p.isSpectator() && p.isAlive()) out.add(p);
        return out;
    }

    private static void fireShowerStrike(ServerLevel ow, MeteorData.Strike s, boolean catchUp) {
        List<ServerPlayer> ps = players(ow);
        if (ps.isEmpty()) return;
        RandomSource rnd = ow.getRandom();
        ServerPlayer p = ps.get(rnd.nextInt(ps.size()));
        MeteorSize size = MeteorSize.byId(s.size());
        for (int i = 0; i < 8; i++) {
            double a = rnd.nextDouble() * Math.PI * 2.0;
            double dist = DireConfig.meteorStrikeRadiusMin + rnd.nextDouble() * (DireConfig.meteorStrikeRadiusMax - DireConfig.meteorStrikeRadiusMin);
            int x = (int) Math.floor(p.getX() + Math.cos(a) * dist), z = (int) Math.floor(p.getZ() + Math.sin(a) * dist);
            BlockPos col = new BlockPos(x, (int) p.getY(), z);
            if (!ow.isLoaded(col)) continue;
            int y = ow.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            Vec3 target = new Vec3(x + 0.5, y + (size == MeteorSize.SMALL ? 0.5 : size.radius * 0.5), z + 0.5);
            fire(ow, size, target, !catchUp);
            return;
        }
    }

    private static void fireCommandStrike(MinecraftServer server, MeteorData.Strike s) {
        MeteorSize size = MeteorSize.byId(s.size());
        if (!s.target().isEmpty()) {
            Entity e = null;
            try {
                UUID id = UUID.fromString(s.target());
                ServerPlayer p = server.getPlayerList().getPlayer(id);
                if (p != null) e = p;
                else for (ServerLevel l : server.getAllLevels()) if ((e = l.getEntity(id)) != null) break;
            } catch (IllegalArgumentException ignored) {
            }
            if (e == null || !e.isAlive()) return;
            fire((ServerLevel) e.level(), size, aimAt(e), true);
            return;
        }
        Identifier dim = Identifier.tryParse(s.dim());
        ServerLevel level = dim == null ? null : server.getLevel(ResourceKey.create(Registries.DIMENSION, dim));
        if (level == null) return;
        BlockPos p = BlockPos.of(s.pos());
        fire(level, size, Vec3.atCenterOf(p), true);
    }

    public static Vec3 aimAt(Entity e) {
        return e.position().add(0.0, e.getBbHeight() * 0.5, 0.0);
    }

    // lands a meteor on target: a flying entity when the area is ticking, otherwise worked out instantly
    public static Launch fire(ServerLevel level, MeteorSize size, Vec3 target, boolean live) {
        RandomSource rnd = level.getRandom();
        boolean ticking = level.isPositionEntityTicking(BlockPos.containing(target));
        live = live && ticking;
        double dist = live ? DireConfig.meteorApproachBlocks : 48.0;
        Vec3 dir = null;
        int best = Integer.MAX_VALUE;
        float yaw0 = rnd.nextFloat() * 360.0F;
        for (int i = 0; i < 12 && best > 0; i++) {
            Vec3 d = MeteorFlight.randomDir(rnd, yaw0 + i * 30.0F);
            int score = obstruction(level, target, d, dist, size);
            if (score < best) {
                best = score;
                dir = d;
            }
        }
        double use = dist;
        while (use > 16.0 && !(live ? level.isPositionEntityTicking(BlockPos.containing(target.subtract(dir.scale(use))))
                : level.isLoaded(BlockPos.containing(target.subtract(dir.scale(use)))))) {
            use -= 8.0;
        }
        Vec3 start = target.subtract(dir.scale(use));
        if (live) {
            MeteorEntity.launch(level, size, start, dir);
        } else {
            new MeteorFlight(level, size, start, dir, null).runToEnd();
        }
        return new Launch(start, dir, live, (int) Math.ceil(use / size.speed));
    }

    private static int obstruction(ServerLevel level, Vec3 target, Vec3 dir, double dist, MeteorSize size) {
        int hits = 0;
        for (double t = size.radius + 6.0; t < dist; t += 2.0) {
            BlockPos p = BlockPos.containing(target.subtract(dir.scale(t)));
            if (!level.isLoaded(p)) continue;
            if (!MeteorRules.airLike(level.getBlockState(p))) hits++;
        }
        return hits;
    }

    public static void queueCommandStrike(ServerLevel level, MeteorSize size, Entity target, BlockPos pos, int delayTicks) {
        ServerLevel ow = level.getServer().overworld();
        MeteorData d = MeteorData.get(ow);
        //? if >=1.21.11 {
        String dim = level.dimension().identifier().toString();
        //?} else {
        /*String dim = level.dimension().location().toString();
        *///?}
        d.strikes.add(new MeteorData.Strike(ow.getGameTime() + delayTicks, true, size.ordinal(), dim,
                target == null ? "" : target.getUUID().toString(), pos == null ? Long.MIN_VALUE : pos.asLong()));
        d.changed();
    }

    // plans the next shower; forced is a size ordinal or -1 to roll
    public static void planShower(MeteorData d, ServerLevel ow, int forced) {
        RandomSource rnd = ow.getRandom();
        long now = clock(ow);
        long day = Math.floorDiv(now, DAY);
        long e = Math.max(d.nextShowerDay, day);
        int type = forced;
        if (type < 0) {
            double a = Math.max(0, DireConfig.meteorSmallShowerChance), b = Math.max(0, DireConfig.meteorMediumShowerChance),
                    c = Math.max(0, DireConfig.meteorLargeShowerChance);
            double roll = rnd.nextDouble() * Math.max(1.0E-9, a + b + c);
            type = roll < a ? 0 : roll < a + b ? 1 : 2;
        }
        List<long[]> plan = new ArrayList<>();
        if (type == 0) {
            add(plan, e - 1, 1 + rnd.nextInt(2), MeteorSize.SMALL);
            add(plan, e, 2 + rnd.nextInt(2), MeteorSize.SMALL);
        } else {
            int[] build = {1, 1, 2, 2, 3, 3, 4};
            for (int i = 0; i < 7; i++) add(plan, e - 7 + i, build[i], MeteorSize.SMALL);
            add(plan, e, 3 + rnd.nextInt(3), MeteorSize.SMALL);
            int[] tail = {3, 2, 1};
            for (int i = 0; i < 3; i++) add(plan, e + 1 + i, tail[i], MeteorSize.SMALL);
            if (type == 1) {
                add(plan, e, 1, MeteorSize.MEDIUM);
            } else {
                add(plan, e - 1 - rnd.nextInt(2), 1, MeteorSize.MEDIUM);
                add(plan, e, 1, MeteorSize.LARGE);
            }
        }
        for (long[] p : plan) {
            long when = p[0] * DAY + rnd.nextInt((int) DAY);
            MeteorSize size = MeteorSize.byId((int) p[1]);
            if (when < now + 100) {
                if (size == MeteorSize.SMALL) continue;
                when = now + 200 + rnd.nextInt(2400);
            }
            d.strikes.add(new MeteorData.Strike(when, false, size.ordinal(), "minecraft:overworld", "", Long.MIN_VALUE));
        }
        d.showerSize = type;
        d.showerDay = e;
        int gap = DireConfig.meteorShowerIntervalDays;
        int jitter = Math.max(0, DireConfig.meteorShowerJitterDays);
        if (jitter > 0) gap += rnd.nextInt(jitter * 2 + 1) - jitter;
        d.nextShowerDay = e + Math.max(11, gap);
        d.changed();
    }

    private static void add(List<long[]> plan, long day, int count, MeteorSize size) {
        for (int i = 0; i < count; i++) plan.add(new long[]{day, size.ordinal()});
    }

    public static long day(Level level) {
        return level instanceof ServerLevel s ? Math.floorDiv(clock(s.getServer().overworld()), DAY) : 0;
    }
}
