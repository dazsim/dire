package com.workshopcraft.dire.corpse;

import com.workshopcraft.dire.DireConfig;
import com.workshopcraft.dire.gas.Gas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
//? if >=26.1 {
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?} else {
/*import net.minecraft.nbt.CompoundTag;
*///?}
//? if >=1.20.5 {
import net.minecraft.world.level.Explosion;
//?}
//? if <1.20.5 {
/*import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
*///?}

import java.util.UUID;

// a dead mob or player lying where it fell; scripted animation only, no physics
public class CorpseEntity extends Entity {
    public static final int FALL_TICKS = 16;
    public static final int SPIDER_FLIP_TICKS = 12;
    public static final int GLOW_TICKS = 60;
    public static final int COLLAPSE_TICKS = 12;

    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(CorpseEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> MOB = SynchedEntityData.defineId(CorpseEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> LOOK = SynchedEntityData.defineId(CorpseEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Long> BORN = SynchedEntityData.defineId(CorpseEntity.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Float> WIDTH = SynchedEntityData.defineId(CorpseEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> HEIGHT = SynchedEntityData.defineId(CorpseEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> HITS = SynchedEntityData.defineId(CorpseEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SIDE = SynchedEntityData.defineId(CorpseEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> OWNER_NAME = SynchedEntityData.defineId(CorpseEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> OWNER_ID = SynchedEntityData.defineId(CorpseEntity.class, EntityDataSerializers.STRING);

    public static EntityType<CorpseEntity> TYPE;

    // client only: the stand-in mob or player the renderer draws
    public @Nullable Entity clientDummy;
    public boolean clientDummyFailed;

    boolean byPlayer;
    int gasLeft;
    @Nullable UUID storeId;
    @Nullable UUID ownerId;
    boolean recovered;

    public CorpseEntity(EntityType<? extends CorpseEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    static CorpseEntity create(ServerLevel level, CorpseKind kind, Vec3 pos, float yaw, float w, float h) {
        CorpseEntity c = new CorpseEntity(TYPE, level);
        c.entityData.set(KIND, kind.ordinal());
        c.entityData.set(BORN, level.getGameTime());
        c.entityData.set(WIDTH, w);
        c.entityData.set(HEIGHT, h);
        c.entityData.set(SIDE, level.getRandom().nextBoolean() ? 1 : -1);
        c.place(pos.x, pos.y, pos.z, yaw);
        c.refreshDimensions();
        return c;
    }

    void place(double x, double y, double z, float yaw) {
        //? if >=26.1 {
        snapTo(x, y, z, yaw, 0.0F);
        //?} else {
        /*moveTo(x, y, z, yaw, 0.0F);
        *///?}
    }

    void setLook(String mob, String look) {
        entityData.set(MOB, mob);
        entityData.set(LOOK, look);
    }

    void setOwner(UUID id, String name) {
        ownerId = id;
        entityData.set(OWNER_ID, id.toString());
        entityData.set(OWNER_NAME, name);
    }

    public CorpseKind kind() {
        return CorpseKind.byId(entityData.get(KIND));
    }

    public String mobId() {
        return entityData.get(MOB);
    }

    public String look() {
        return entityData.get(LOOK);
    }

    public float mobWidth() {
        return entityData.get(WIDTH);
    }

    public float mobHeight() {
        return entityData.get(HEIGHT);
    }

    public int hits() {
        return entityData.get(HITS);
    }

    void setHits(int n) {
        entityData.set(HITS, n);
    }

    public int side() {
        return entityData.get(SIDE) < 0 ? -1 : 1;
    }

    public String ownerName() {
        return entityData.get(OWNER_NAME);
    }

    public @Nullable UUID ownerUuid() {
        if (ownerId != null) return ownerId;
        try {
            String s = entityData.get(OWNER_ID);
            return s.isEmpty() ? null : UUID.fromString(s);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public long born() {
        return entityData.get(BORN);
    }

    public float age(float partialTicks) {
        return Math.max(0.0F, (float) (level().getGameTime() - born()) + partialTicks);
    }

    public long ageTicks() {
        return Math.max(0L, level().getGameTime() - born());
    }

    // 0 fresh to 1 about to despawn
    public float rot(float partialTicks) {
        int life = kind() == CorpseKind.PLAYER ? 20 * 60 * 20 : Math.max(1, DireConfig.corpseDespawnSeconds * 20);
        return Mth.clamp(age(partialTicks) / life, 0.0F, 1.0F);
    }

    public boolean bonePile(float partialTicks) {
        return kind() == CorpseKind.BONES && age(partialTicks) >= GLOW_TICKS + COLLAPSE_TICKS;
    }

    public boolean glowing(float partialTicks) {
        return kind() == CorpseKind.BONES && age(partialTicks) < GLOW_TICKS + COLLAPSE_TICKS / 2.0F;
    }

    public boolean gassing() {
        return gasLeft > 0 && hits() == 0;
    }

    @Override
    public void tick() {
        xo = getX();
        yo = getY();
        zo = getZ();
        yRotO = getYRot();
        if (level().isClientSide()) {
            clientTick();
            return;
        }
        ServerLevel level = (ServerLevel) level();
        long age = ageTicks();
        if (kind() == CorpseKind.PLAYER) {
            if (age % 100 == 7 && !PlayerCorpses.stillStored(this)) {
                recovered = true;
                discard();
                return;
            }
            if (DireConfig.playerCorpseGas) outgas(level, age);
            if (DireConfig.playerCorpseDespawnMinutes > 0 && age > DireConfig.playerCorpseDespawnMinutes * 1200L) PlayerCorpses.despawn(this);
            return;
        }
        outgas(level, age);
        if (age > DireConfig.corpseDespawnSeconds * 20L) Corpses.despawn(level, this);
    }

    private void outgas(ServerLevel level, long age) {
        if (!gassing() || age < FALL_TICKS) return;
        int every = Math.max(20, DireConfig.corpseGasPulseTicks);
        if (age % every != 0) return;
        int amount = Math.min(gasLeft, Math.max(1, DireConfig.corpseGasPerPulse));
        gasLeft -= amount;
        Gas.release(level, BlockPos.containing(getX(), getY() + 0.3, getZ()), amount);
    }

    private void clientTick() {
        Level level = level();
        RandomSource rnd = random;
        float age = age(0.0F);
        CorpseKind kind = kind();
        if (kind == CorpseKind.BONES) {
            if (age < GLOW_TICKS && rnd.nextInt(3) == 0) {
                level.addParticle(ParticleTypes.HAPPY_VILLAGER, getX() + (rnd.nextDouble() - 0.5) * 0.8, getY() + rnd.nextDouble() * mobHeight(),
                        getZ() + (rnd.nextDouble() - 0.5) * 0.8, 0.0, 0.02, 0.0);
            }
            if (age >= GLOW_TICKS && age < GLOW_TICKS + COLLAPSE_TICKS && rnd.nextInt(2) == 0) {
                level.addParticle(ParticleTypes.POOF, getX() + (rnd.nextDouble() - 0.5) * 0.8, getY() + 0.3, getZ() + (rnd.nextDouble() - 0.5) * 0.8, 0.0, 0.02, 0.0);
            }
            return;
        }
        if (kind == CorpseKind.SPIDER && clientDummy instanceof LivingEntity spider) {
            float twitch = age < 80 ? (1.0F - age / 80.0F) * (((int) (age / 3) + getId()) % 4 == 0 ? 1.2F : 0.15F) : 0.0F;
            //? if >=26.1 {
            spider.walkAnimation.update(twitch, 0.6F, 1.0F);
            //?} else {
            /*spider.walkAnimation.update(twitch, 0.6F);
            *///?}
        }
        if (age > FALL_TICKS && rnd.nextInt(Math.max(4, (int) (40 - rot(0.0F) * 30))) == 0) {
            double r = Math.max(0.4, mobHeight() * 0.4);
            level.addParticle(ParticleTypes.MYCELIUM, getX() + (rnd.nextDouble() - 0.5) * r * 2, getY() + 0.2 + rnd.nextDouble() * 0.4,
                    getZ() + (rnd.nextDouble() - 0.5) * r * 2, 0.0, 0.03, 0.0);
        }
    }

    @Override
    public boolean skipAttackInteraction(Entity attacker) {
        if (attacker instanceof Player player && !level().isClientSide() && kind() != CorpseKind.PLAYER) {
            Corpses.hit((ServerLevel) level(), this, player);
        }
        return true;
    }

    //? if >=26.1 {
    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        return use(player);
    }
    //?} else {
    /*@Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        return use(player);
    }
    *///?}

    private InteractionResult use(Player player) {
        if (kind() != CorpseKind.PLAYER) return InteractionResult.PASS;
        if (!level().isClientSide()) PlayerCorpses.recover(this, player);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        if (!level().isClientSide() && kind() == CorpseKind.PLAYER && !recovered && reason.shouldDestroy()) {
            recovered = true;
            PlayerCorpses.dropAll(this);
        }
        super.remove(reason);
    }

    @Override
    public boolean isCurrentlyGlowing() {
        return glowing(0.0F) || super.isCurrentlyGlowing();
    }

    @Override
    public int getTeamColor() {
        return kind() == CorpseKind.BONES ? 0x7CFF4A : super.getTeamColor();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        float w = mobWidth();
        float h = mobHeight();
        return switch (kind()) {
            case SPIDER -> EntityDimensions.scalable(Math.max(0.5F, w), Math.max(0.4F, h * 0.8F));
            case BONES -> EntityDimensions.scalable(Math.max(0.8F, w), 0.6F);
            default -> EntityDimensions.scalable(Mth.clamp(Math.max(w, h) * 0.9F, 0.5F, 2.0F), 0.5F);
        };
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (KIND.equals(key) || WIDTH.equals(key) || HEIGHT.equals(key)) refreshDimensions();
        if (MOB.equals(key) || LOOK.equals(key) || OWNER_ID.equals(key)) {
            clientDummy = null;
            clientDummyFailed = false;
        }
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean canBeHitByProjectile() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double dist) {
        return dist < 96.0 * 96.0;
    }

    //? if >=1.20.5 {
    @Override
    public boolean ignoreExplosion(Explosion explosion) {
        return true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(KIND, 0);
        builder.define(MOB, "");
        builder.define(LOOK, "");
        builder.define(BORN, 0L);
        builder.define(WIDTH, 0.6F);
        builder.define(HEIGHT, 1.8F);
        builder.define(HITS, 0);
        builder.define(SIDE, 1);
        builder.define(OWNER_NAME, "");
        builder.define(OWNER_ID, "");
    }
    //?} else {
    /*@Override
    public boolean ignoreExplosion() {
        return true;
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(KIND, 0);
        entityData.define(MOB, "");
        entityData.define(LOOK, "");
        entityData.define(BORN, 0L);
        entityData.define(WIDTH, 0.6F);
        entityData.define(HEIGHT, 1.8F);
        entityData.define(HITS, 0);
        entityData.define(SIDE, 1);
        entityData.define(OWNER_NAME, "");
        entityData.define(OWNER_ID, "");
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
    protected void readAdditionalSaveData(ValueInput in) {
        entityData.set(KIND, in.getIntOr("Kind", 0));
        entityData.set(MOB, in.getStringOr("Mob", ""));
        entityData.set(LOOK, in.getStringOr("Look", ""));
        entityData.set(BORN, in.getLongOr("Born", 0L));
        entityData.set(WIDTH, in.getFloatOr("Width", 0.6F));
        entityData.set(HEIGHT, in.getFloatOr("Height", 1.8F));
        entityData.set(HITS, in.getIntOr("Hits", 0));
        entityData.set(SIDE, in.getIntOr("Side", 1));
        entityData.set(OWNER_NAME, in.getStringOr("OwnerName", ""));
        byPlayer = in.getBooleanOr("ByPlayer", false);
        gasLeft = in.getIntOr("GasLeft", 0);
        storeId = in.read("Store", UUIDUtil.CODEC).orElse(null);
        in.read("Owner", UUIDUtil.CODEC).ifPresent(id -> setOwner(id, ownerName()));
        refreshDimensions();
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        out.putInt("Kind", entityData.get(KIND));
        out.putString("Mob", mobId());
        out.putString("Look", look());
        out.putLong("Born", born());
        out.putFloat("Width", mobWidth());
        out.putFloat("Height", mobHeight());
        out.putInt("Hits", hits());
        out.putInt("Side", side());
        out.putString("OwnerName", ownerName());
        out.putBoolean("ByPlayer", byPlayer);
        out.putInt("GasLeft", gasLeft);
        if (storeId != null) out.store("Store", UUIDUtil.CODEC, storeId);
        if (ownerId != null) out.store("Owner", UUIDUtil.CODEC, ownerId);
    }
    //?} else {
    /*@Override
    protected void readAdditionalSaveData(CompoundTag in) {
        entityData.set(KIND, in.getInt("Kind"));
        entityData.set(MOB, in.getString("Mob"));
        entityData.set(LOOK, in.getString("Look"));
        entityData.set(BORN, in.getLong("Born"));
        entityData.set(WIDTH, in.contains("Width") ? in.getFloat("Width") : 0.6F);
        entityData.set(HEIGHT, in.contains("Height") ? in.getFloat("Height") : 1.8F);
        entityData.set(HITS, in.getInt("Hits"));
        entityData.set(SIDE, in.contains("Side") ? in.getInt("Side") : 1);
        entityData.set(OWNER_NAME, in.getString("OwnerName"));
        byPlayer = in.getBoolean("ByPlayer");
        gasLeft = in.getInt("GasLeft");
        storeId = in.hasUUID("Store") ? in.getUUID("Store") : null;
        if (in.hasUUID("Owner")) setOwner(in.getUUID("Owner"), ownerName());
        refreshDimensions();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag out) {
        out.putInt("Kind", entityData.get(KIND));
        out.putString("Mob", mobId());
        out.putString("Look", look());
        out.putLong("Born", born());
        out.putFloat("Width", mobWidth());
        out.putFloat("Height", mobHeight());
        out.putInt("Hits", hits());
        out.putInt("Side", side());
        out.putString("OwnerName", ownerName());
        out.putBoolean("ByPlayer", byPlayer);
        out.putInt("GasLeft", gasLeft);
        if (storeId != null) out.putUUID("Store", storeId);
        if (ownerId != null) out.putUUID("Owner", ownerId);
    }
    *///?}
}
