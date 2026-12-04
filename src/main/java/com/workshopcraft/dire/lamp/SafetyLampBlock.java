package com.workshopcraft.dire.lamp;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

// a Davy lamp: the flame sits behind iron mesh, so it never lights gas, and it burns green when gas is about
public class SafetyLampBlock extends LanternBlock {
    public static final IntegerProperty GAS = IntegerProperty.create("gas", 0, 3);

    public SafetyLampBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(GAS, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(GAS);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!level.isClientSide() && !oldState.is(this)) level.scheduleTick(pos, this, 10);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int gas = GasSense.level(level, pos);
        if (gas != state.getValue(GAS)) level.setBlock(pos, state.setValue(GAS, gas), Block.UPDATE_CLIENTS);
        level.scheduleTick(pos, this, gas > 0 ? 10 : 20);
    }
}
