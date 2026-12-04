package com.workshopcraft.dire.meteor;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
//? if >=26.1 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?} else {
/*import net.minecraft.nbt.CompoundTag;
*///?}
//? if <1.20.5 {
/*import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
*///?}

import java.util.function.BiConsumer;

public class MeteorEntity extends Entity {
    private static final EntityDataAccessor<Integer> SIZE = SynchedEntityData.defineId(MeteorEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> LANDED = SynchedEntityData.defineId(MeteorEntity.class, EntityDataSerializers.BOOLEAN);
    private static final int LINGER_TICKS = 40;

    public static EntityType<MeteorEntity> TYPE;
    // client side hook for the landing shake, set by the client entrypoints
    public static BiConsumer<MeteorEntity, Float> landedHook = (e, f) -> {};

    private MeteorFlight flight;
    private int landedTicks;
    private boolean landSeen;

    public MeteorEntity(EntityType<? extends MeteorEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public static MeteorEntity launch(ServerLevel level, MeteorSize size, Vec3 start, Vec3 dir) {
        MeteorEntity e = new MeteorEntity(TYPE, level);
        e.entityData.set(SIZE, size.ordinal());
        e.refreshDimensions();
        e.flight = new MeteorFlight(level, size, start, dir, e);
        e.placeAt(start);
        level.addFreshEntity(e);
        level.playSound(null, start.x, start.y, start.z, SoundEvents.BLAZE_SHOOT, SoundSource.WEATHER, 10.0F, 0.4F);
        return e;
    }

    public MeteorSize size() {
        return MeteorSize.byId(entityData.get(SIZE));
    }

    public boolean landed() {
        return entityData.get(LANDED);
    }

    public float diameter() {
        return size() == MeteorSize.SMALL ? 0.8F : (float) (size().radius * 2.0);
    }

    private void placeAt(Vec3 center) {
        setPos(center.x, center.y - diameter() / 2.0, center.z);
    }

    @Override
    public void tick() {
        if (level().isClientSide()) {
            clientTick();
            return;
        }
        if (flight == null) {
            discard();
            return;
        }
        if (!landed()) {
            Vec3 before = flight.pos;
            boolean flying = flight.tick();
            setDeltaMovement(flight.pos.subtract(before));
            placeAt(flight.pos);
            if (flying && tickCount % 5 == 0) {
                level().playSound(null, getX(), getY(), getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.WEATHER, size() == MeteorSize.SMALL ? 3.0F : 6.0F, 0.5F);
            }
            if (!flying) {
                entityData.set(LANDED, true);
                setDeltaMovement(Vec3.ZERO);
            }
        } else if (++landedTicks > LINGER_TICKS) {
            discard();
        }
    }

    private void clientTick() {
        Level level = level();
        RandomSource rnd = random;
        double r = diameter() / 2.0;
        double cy = getY() + r;
        if (landed()) {
            if (!landSeen) {
                landSeen = true;
                landedHook.accept(this, (float) size().radius);
            }
            if (size() != MeteorSize.SMALL && landedTicks++ < 30 && rnd.nextInt(2) == 0) {
                level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true,
                        getX() + (rnd.nextDouble() - 0.5) * r * 2, cy + r, getZ() + (rnd.nextDouble() - 0.5) * r * 2, 0.0, 0.08, 0.0);
            }
            return;
        }
        Vec3 now = new Vec3(getX(), cy, getZ());
        Vec3 prev = new Vec3(xo, yo + r, zo);
        int n = switch (size()) {
            case SMALL -> 4;
            case MEDIUM -> 20;
            case LARGE -> 32;
        };
        for (int i = 0; i < n; i++) {
            double t = rnd.nextDouble();
            double x = prev.x + (now.x - prev.x) * t + (rnd.nextDouble() - 0.5) * r * 1.4;
            double y = prev.y + (now.y - prev.y) * t + (rnd.nextDouble() - 0.5) * r * 1.4;
            double z = prev.z + (now.z - prev.z) * t + (rnd.nextDouble() - 0.5) * r * 1.4;
            level.addAlwaysVisibleParticle(ParticleTypes.FLAME, true, x, y, z, (rnd.nextDouble() - 0.5) * 0.05, 0.02, (rnd.nextDouble() - 0.5) * 0.05);
            if (i % 2 == 0) level.addAlwaysVisibleParticle(ParticleTypes.LARGE_SMOKE, true, x, y, z, 0.0, 0.03, 0.0);
            if (i % 4 == 0) level.addAlwaysVisibleParticle(ParticleTypes.LAVA, true, x, y, z, 0.0, 0.0, 0.0);
            if (i % 3 == 0) level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, x, y, z, 0.0, 0.01, 0.0);
        }
        if (size() != MeteorSize.SMALL || tickCount % 2 == 0) {
            level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, prev.x, prev.y, prev.z, 0.0, 0.01, 0.0);
        }
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        float d = diameter();
        return EntityDimensions.scalable(d, d);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (SIZE.equals(key)) refreshDimensions();
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double dist) {
        return dist < 512.0 * 512.0;
    }

    @Override
    public boolean displayFireAnimation() {
        return !landed();
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    //? if >=1.20.5 {
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(SIZE, 0);
        builder.define(LANDED, false);
    }
    //?} else {
    /*@Override
    protected void defineSynchedData() {
        entityData.define(SIZE, 0);
        entityData.define(LANDED, false);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return new ClientboundAddEntityPacket(this);
    }
    *///?}

    //? if >=1.21.2 {
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }
    //?} else {
    /*@Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }
    *///?}

    //? if >=26.1 {
    @Override
    protected void readAdditionalSaveData(ValueInput input) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
    }
    //?} else {
    /*@Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
    *///?}
}
