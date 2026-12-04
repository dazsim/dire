package com.workshopcraft.dire.meteor;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Function;

// loader specific bits, filled in by each loader entrypoint
public final class MeteorPlatform {
    public interface BreakCheck {
        boolean allowed(ServerLevel level, BlockPos pos, BlockState state, Player player);
    }

    public static Function<ServerLevel, Player> fakePlayer = level -> null;
    public static BreakCheck breakCheck = (level, pos, state, player) -> true;

    private MeteorPlatform() {}
}
