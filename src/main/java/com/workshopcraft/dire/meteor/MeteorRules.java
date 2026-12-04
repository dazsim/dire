package com.workshopcraft.dire.meteor;

import com.workshopcraft.dire.DireConfig;
import com.workshopcraft.dire.gas.Gas;
import com.workshopcraft.dire.registry.DireContent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;

// what one meteor may break or place, and the Meteoric Iron shield
public final class MeteorRules {
    private final ServerLevel level;
    private final MeteorSize size;
    private Player fake;
    private boolean fakeLooked;
    private final Map<Long, Boolean> claims = new HashMap<>();

    public MeteorRules(ServerLevel level, MeteorSize size) {
        this.level = level;
        this.size = size;
    }

    public static boolean airLike(BlockState st) {
        return st.isAir() || Gas.isGas(st);
    }

    public static boolean isLiquid(BlockState st) {
        return st.getBlock() instanceof LiquidBlock;
    }

    public static boolean isTree(BlockState st) {
        return st.is(BlockTags.LEAVES) || st.is(BlockTags.LOGS);
    }

    public boolean tooHard(BlockPos pos, BlockState st) {
        float h = st.getDestroySpeed(level, pos);
        return h < 0.0F || h >= 50.0F || st.is(DireContent.METEORIC_IRON_BLOCK);
    }

    public boolean mayBreak(BlockPos pos, BlockState st) {
        if (airLike(st) || isLiquid(st)) return false;
        String mode = DireConfig.meteorBlockDamage;
        if (mode.equals("off")) return false;
        if ((size == MeteorSize.SMALL || mode.equals("leaves_logs")) && !isTree(st)) return false;
        if (tooHard(pos, st)) return false;
        return !isProtected(pos, st);
    }

    // placing meteor rock: into air, plants and water, or over anything it could break
    public boolean mayReplace(BlockPos pos, BlockState st) {
        if (airLike(st) || st.canBeReplaced()) return !isProtected(pos, st);
        return mayBreak(pos, st);
    }

    public boolean isProtected(BlockPos pos, BlockState st) {
        Player p = fake();
        if (p == null) return false;
        if (DireConfig.meteorRespectSpawnProtection && level.getServer().isUnderSpawnProtection(level, pos, p)) return true;
        if (DireConfig.meteorRespectClaims) {
            long key = ((long) (pos.getX() >> 4) << 32) | ((pos.getZ() >> 4) & 0xFFFFFFFFL);
            Boolean ok = claims.get(key);
            if (ok == null) {
                try {
                    ok = MeteorPlatform.breakCheck.allowed(level, pos, st, p);
                } catch (RuntimeException ex) {
                    ok = true;
                }
                claims.put(key, ok);
            }
            return !ok;
        }
        return false;
    }

    private Player fake() {
        if (!fakeLooked) {
            fakeLooked = true;
            try {
                fake = MeteorPlatform.fakePlayer.apply(level);
            } catch (RuntimeException ex) {
                fake = null;
            }
        }
        return fake;
    }

    // a Block of Meteoric Iron within the shield radius of the meteor's surface
    public static boolean shielded(ServerLevel level, Vec3 c, double bodyRadius) {
        double reach = Math.max(0, DireConfig.meteoricIronShieldRadius) + bodyRadius + 0.5;
        int x0 = (int) Math.floor(c.x - reach), x1 = (int) Math.floor(c.x + reach);
        int y0 = (int) Math.floor(c.y - reach), y1 = (int) Math.floor(c.y + reach);
        int z0 = (int) Math.floor(c.z - reach), z1 = (int) Math.floor(c.z + reach);
        double r2 = reach * reach;
        for (int cx = x0 >> 4; cx <= x1 >> 4; cx++) {
            for (int cz = z0 >> 4; cz <= z1 >> 4; cz++) {
                if (!level.hasChunk(cx, cz)) continue;
                LevelChunk chunk = level.getChunk(cx, cz);
                LevelChunkSection[] sections = chunk.getSections();
                for (int sy = y0 >> 4; sy <= y1 >> 4; sy++) {
                    int idx = level.getSectionIndexFromSectionY(sy);
                    if (idx < 0 || idx >= sections.length) continue;
                    LevelChunkSection s = sections[idx];
                    if (s.hasOnlyAir() || !s.maybeHas(st -> st.is(DireContent.METEORIC_IRON_BLOCK))) continue;
                    for (int x = Math.max(x0, cx << 4); x <= Math.min(x1, (cx << 4) + 15); x++) {
                        for (int z = Math.max(z0, cz << 4); z <= Math.min(z1, (cz << 4) + 15); z++) {
                            for (int y = Math.max(y0, sy << 4); y <= Math.min(y1, (sy << 4) + 15); y++) {
                                double dx = x + 0.5 - c.x, dy = y + 0.5 - c.y, dz = z + 0.5 - c.z;
                                if (dx * dx + dy * dy + dz * dz > r2) continue;
                                if (s.getBlockState(x & 15, y & 15, z & 15).is(DireContent.METEORIC_IRON_BLOCK)) return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }
}
