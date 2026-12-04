package com.workshopcraft.dire.meteor;

import com.workshopcraft.dire.DireConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

// block changes from meteors, spread over ticks with a per tick cap
public final class MeteorWork {
    private static final Map<ServerLevel, ArrayDeque<Job>> QUEUES = new WeakHashMap<>();
    private static final ItemStack TOOL = new ItemStack(Items.DIAMOND_PICKAXE);

    private MeteorWork() {}

    public static void tick(MinecraftServer server) {
        if (QUEUES.isEmpty()) return;
        for (ServerLevel level : server.getAllLevels()) {
            ArrayDeque<Job> q = QUEUES.get(level);
            if (q == null || q.isEmpty()) continue;
            int budget = DireConfig.meteorBlocksPerTick;
            var it = q.iterator();
            while (it.hasNext() && budget > 0) {
                Job j = it.next();
                if (!j.tasks.isEmpty()) budget -= j.run(budget);
                if (j.finished()) it.remove();
            }
        }
    }

    public static void clear() {
        QUEUES.clear();
    }

    public static Job start(ServerLevel level, MeteorRules rules) {
        Job j = new Job(level, rules);
        QUEUES.computeIfAbsent(level, l -> new ArrayDeque<>()).add(j);
        return j;
    }

    private record Task(BlockPos pos, BlockState state, Runnable run) {}

    public static final class Job {
        final ServerLevel level;
        final MeteorRules rules;
        final ArrayDeque<Task> tasks = new ArrayDeque<>();
        private final Set<Long> queued = new HashSet<>();
        private final List<ItemStack> drops = new ArrayList<>();
        private boolean sealed;
        private int effects;

        Job(ServerLevel level, MeteorRules rules) {
            this.level = level;
            this.rules = rules;
        }

        public boolean isQueued(BlockPos p) {
            return queued.contains(p.asLong());
        }

        public void breakAt(BlockPos p) {
            if (queued.add(p.asLong())) tasks.add(new Task(p.immutable(), null, null));
        }

        public void place(BlockPos p, BlockState s) {
            queued.add(p.asLong());
            tasks.add(new Task(p.immutable(), s, null));
        }

        public void then(Runnable r) {
            tasks.add(new Task(null, null, r));
        }

        // no more tasks will be added once the queue drains
        public void seal() {
            sealed = true;
        }

        boolean finished() {
            return sealed && tasks.isEmpty();
        }

        int run(int budget) {
            int used = 0;
            while (used < budget && !tasks.isEmpty()) {
                Task t = tasks.poll();
                used++;
                if (t.run != null) t.run.run();
                else if (t.state != null) doPlace(t.pos, t.state);
                else doBreak(t.pos);
            }
            return Math.max(1, used);
        }

        private void doBreak(BlockPos p) {
            if (!level.isLoaded(p)) return;
            BlockState st = level.getBlockState(p);
            if (!rules.mayBreak(p, st)) return;
            BlockEntity be = st.hasBlockEntity() ? level.getBlockEntity(p) : null;
            for (ItemStack s : Block.getDrops(st, level, p, be, null, TOOL)) addDrop(s);
            if ((effects++ & 7) == 0) level.levelEvent(2001, p, Block.getId(st));
            level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }

        private void doPlace(BlockPos p, BlockState s) {
            if (!level.isLoaded(p)) return;
            BlockState st = level.getBlockState(p);
            if (st == s || !rules.mayReplace(p, st)) return;
            level.setBlock(p, s, Block.UPDATE_ALL);
        }

        public void addDrop(ItemStack s) {
            if (s.isEmpty()) return;
            for (ItemStack d : drops) {
                //? if >=1.20.5 {
                boolean same = ItemStack.isSameItemSameComponents(d, s);
                //?} else {
                /*boolean same = ItemStack.isSameItemSameTags(d, s);
                *///?}
                if (same) {
                    d.grow(s.getCount());
                    return;
                }
            }
            drops.add(s.copy());
        }

        public void spawnDrops(Vec3 at) {
            for (ItemStack d : drops) {
                int left = d.getCount();
                while (left > 0) {
                    int n = Math.min(left, d.getMaxStackSize());
                    left -= n;
                    ItemStack one = d.copy();
                    one.setCount(n);
                    double dx = (level.getRandom().nextDouble() - 0.5) * 2.0, dz = (level.getRandom().nextDouble() - 0.5) * 2.0;
                    ItemEntity e = new ItemEntity(level, at.x + dx, at.y, at.z + dz, one);
                    e.setDefaultPickUpDelay();
                    level.addFreshEntity(e);
                }
            }
            drops.clear();
        }
    }
}
