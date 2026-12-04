package com.workshopcraft.dire.lamp;

import com.workshopcraft.dire.gas.GasBlock;
import com.workshopcraft.dire.gas.Gas;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

// how much gas is around a point, as a lamp flame level 0 to 3
public final class GasSense {
    public static final int RADIUS = 2;

    private GasSense() {}

    public static int level(Level level, BlockPos center) {
        return level(level, center, center);
    }

    // sums gas strength in the box around both points (feet and eyes for a player)
    public static int level(Level level, BlockPos a, BlockPos b) {
        int total = 0;
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        int minY = Math.min(a.getY(), b.getY()) - RADIUS, maxY = Math.max(a.getY(), b.getY()) + RADIUS;
        for (int y = minY; y <= maxY; y++) {
            for (int x = a.getX() - RADIUS; x <= a.getX() + RADIUS; x++) {
                for (int z = a.getZ() - RADIUS; z <= a.getZ() + RADIUS; z++) {
                    BlockState s = level.getBlockState(m.set(x, y, z));
                    if (Gas.isGas(s)) total += s.getValue(GasBlock.LEVEL);
                }
            }
        }
        if (total <= 0) return 0;
        if (total < 8) return 1;
        return total < 24 ? 2 : 3;
    }
}
