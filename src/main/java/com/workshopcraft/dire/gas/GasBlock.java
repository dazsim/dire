package com.workshopcraft.dire.gas;

import com.workshopcraft.dire.DireConfig;
import com.workshopcraft.dire.registry.DireContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
//? if >=1.20.5
import net.minecraft.world.level.LevelReader;
//? if >=1.21.2 {
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.ScheduledTickAccess;
//?} else {
/*import net.minecraft.world.level.LevelAccessor;
*///?}
//? if >=1.20.5 && <26.3 {
import com.mojang.serialization.MapCodec;
//?}
//? if >=1.20.5 {
import java.util.function.BiConsumer;
//?}

public class GasBlock extends Block {
    //? if >=1.20.5 && <26.3
    public static final MapCodec<GasBlock> CODEC = simpleCodec(GasBlock::new);
    public static final int MAX_LEVEL = 8;
    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 1, MAX_LEVEL);
    public static final EnumProperty<GasPhase> PHASE = EnumProperty.create("phase", GasPhase.class);

    public GasBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LEVEL, 1).setValue(PHASE, GasPhase.IDLE));
    }

    //? if >=1.20.5 && <26.3 {
    @Override
    public MapCodec<GasBlock> codec() {
        return CODEC;
    }
    //?}

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LEVEL, PHASE);
    }

    public BlockState withLevel(int level) {
        return defaultBlockState().setValue(LEVEL, level);
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState neighbour, Direction direction) {
        return neighbour.is(this) || super.skipRendering(state, neighbour, direction);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    //? if >=1.21.2 {
    @Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return true;
    }
    //?} else {
    /*@Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }
    *///?}

    //? if >=1.20.5 {
    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return true;
    }
    //?} else {
    /*@Override
    public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {
        return true;
    }
    *///?}

    //? if >=1.21.2 {
    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return ItemStack.EMPTY;
    }
    //?} else if >=1.20.5 {
    /*@Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return ItemStack.EMPTY;
    }
    *///?} else {
    /*@Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return ItemStack.EMPTY;
    }
    *///?}

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (level instanceof ServerLevel server) Gas.onPlaced(server, pos, state, oldState);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Gas.tick(level, pos, state, random);
    }

    //? if >=1.21.2 {
    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction,
                                     BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
    //?} else {
    /*@Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbourState, LevelAccessor level,
                                  BlockPos pos, BlockPos neighbourPos) {
    *///?}
        if (state.getValue(PHASE) == GasPhase.IDLE && DireConfig.explosionsEnabled) {
            Gas.Flame flame = Gas.flame(neighbourState);
            if (flame == Gas.Flame.FIRE || (flame == Gas.Flame.TORCH && DireConfig.torchesIgnite)) {
                return state.setValue(PHASE, GasPhase.FUSE);
            }
        }
        return state;
    }

    //? if >=1.21.5 {
    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean isPrecise) {
    //?} else {
    /*@Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
    *///?}
        if (!(level instanceof ServerLevel server)) return;
        if (DireConfig.explosionsEnabled && state.getValue(PHASE) == GasPhase.IDLE
                && (entity.isOnFire() || (entity instanceof LivingEntity held && holdsFlame(held)))) {
            Gas.startFuse(server, pos, state);
        }
        if (entity instanceof LivingEntity living && (living.tickCount + living.getId()) % 20 == 0) {
            Gas.hurt(server, living, state.getValue(LEVEL));
        }
    }

    // Checked every 4 ticks; covers every gas block the entity's box touches (feet and head).
    private static boolean holdsFlame(LivingEntity entity) {
        if (!DireConfig.heldTorchIgnites || (entity.tickCount + entity.getId()) % 4 != 0) return false;
        return entity.getMainHandItem().is(DireContent.HELD_IGNITES_GAS) || entity.getOffhandItem().is(DireContent.HELD_IGNITES_GAS);
    }

    //? if >=1.21.2 {
    @Override
    protected void onExplosionHit(BlockState state, ServerLevel level, BlockPos pos, Explosion explosion, BiConsumer<ItemStack, BlockPos> onHit) {
        if (DireConfig.explosionsEnabled) {
            if (state.getValue(PHASE) != GasPhase.BURN) level.setBlock(pos, state.setValue(PHASE, GasPhase.BURN), Block.UPDATE_CLIENTS);
        } else {
            level.removeBlock(pos, false);
        }
    }
    //?} else if >=1.20.5 {
    /*@Override
    protected void onExplosionHit(BlockState state, Level level, BlockPos pos, Explosion explosion, BiConsumer<ItemStack, BlockPos> onHit) {
        if (DireConfig.explosionsEnabled) {
            if (state.getValue(PHASE) != GasPhase.BURN) level.setBlock(pos, state.setValue(PHASE, GasPhase.BURN), Block.UPDATE_CLIENTS);
        } else {
            level.removeBlock(pos, false);
        }
    }
    *///?} else {
    /*private static long explodedPos = Long.MIN_VALUE;
    private static int explodedLevel;

    // 1.20.1 has no explosion hook before removal: remember the level here, put burning gas back in wasExploded
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!level.isClientSide() && newState.isAir() && state.getValue(PHASE) != GasPhase.BURN) {
            explodedPos = pos.asLong();
            explodedLevel = state.getValue(LEVEL);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public void wasExploded(Level level, BlockPos pos, Explosion explosion) {
        if (explodedPos != pos.asLong()) return;
        explodedPos = Long.MIN_VALUE;
        if (DireConfig.explosionsEnabled && level.getBlockState(pos).isAir()) {
            level.setBlock(pos, withLevel(explodedLevel).setValue(PHASE, GasPhase.BURN), Block.UPDATE_CLIENTS);
        }
    }
    *///?}

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        int lvl = state.getValue(LEVEL);
        boolean top = !level.getBlockState(pos.above()).is(this);
        if (random.nextInt(top ? 16 : 48) <= lvl) {
            double y = top ? 0.5 + random.nextDouble() * 0.7 : random.nextDouble();
            level.addParticle(DireContent.GAS_WISP, pos.getX() + random.nextDouble(), pos.getY() + y, pos.getZ() + random.nextDouble(), 0.0, 0.0, 0.0);
        }
        if (state.getValue(PHASE) == GasPhase.FUSE && random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.SMOKE, pos.getX() + random.nextDouble(), pos.getY() + random.nextDouble(), pos.getZ() + random.nextDouble(), 0.0, 0.02, 0.0);
        }
    }
}
