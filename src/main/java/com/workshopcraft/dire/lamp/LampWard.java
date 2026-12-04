package com.workshopcraft.dire.lamp;

import com.workshopcraft.dire.DireConfig;
import com.workshopcraft.dire.registry.DireContent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

// where the placed uranium lamps are, so natural hostile spawns inside their reach can be turned away
public final class LampWard {
    private static final Map<Level, Map<Long, Long>> LAMPS = new WeakHashMap<>();

    private LampWard() {}

    static synchronized void add(Level level, BlockPos pos) {
        LAMPS.computeIfAbsent(level, l -> new HashMap<>()).put(pos.asLong(), level.getGameTime());
    }

    public static boolean ignores(Entity e) {
        //? if >=1.21.2 {
        return e.is(DireContent.IGNORES_URANIUM_LAMP);
        //?} else {
        /*return e.getType().is(DireContent.IGNORES_URANIUM_LAMP);
        *///?}
    }

    public static synchronized boolean warded(Level level, double x, double y, double z) {
        Map<Long, Long> lamps = LAMPS.get(level);
        if (lamps == null || lamps.isEmpty()) return false;
        double r = DireConfig.uraniumLampRadius;
        long stale = level.getGameTime() - Math.max(2, DireConfig.uraniumLampTickInterval) * 3L - 40L;
        for (Iterator<Map.Entry<Long, Long>> it = lamps.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<Long, Long> e = it.next();
            BlockPos p = BlockPos.of(e.getKey());
            if (e.getValue() < stale || !level.isLoaded(p) || !level.getBlockState(p).is(DireContent.URANIUM_LAMP)) {
                it.remove();
                continue;
            }
            double dx = p.getX() + 0.5 - x, dy = p.getY() + 0.5 - y, dz = p.getZ() + 0.5 - z;
            if (dx * dx + dy * dy + dz * dz <= r * r) return true;
        }
        return false;
    }
}
