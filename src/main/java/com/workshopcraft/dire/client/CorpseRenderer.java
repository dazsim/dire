package com.workshopcraft.dire.client;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.workshopcraft.dire.Dire;
import com.workshopcraft.dire.corpse.CorpseEntity;
import com.workshopcraft.dire.corpse.CorpseKind;
import com.workshopcraft.dire.corpse.CorpseLook;
import com.workshopcraft.dire.registry.DireContent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
//? if >=26.1 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.entity.TntRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.LightCoordsUtil;
//?} else {
/*import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
*///?}

import java.util.UUID;

// draws the dead mob with its own vanilla renderer, posed by a scripted fall, flip or collapse
//? if >=26.1 {
public class CorpseRenderer extends EntityRenderer<CorpseEntity, CorpseRenderer.State> {
    private final EntityRenderDispatcher dispatcher;
    private final BlockModelResolver blocks;

    public static class State extends EntityRenderState {
        public final BlockModelRenderState block = new BlockModelRenderState();
        public @Nullable EntityRenderState inner;
        public CorpseKind kind = CorpseKind.FALL_BACK;
        public float age;
        public float rot;
        public float yaw;
        public float width;
        public float height;
        public int side;
        public int hits;
        public boolean pile;
        public boolean glow;
    }

    public CorpseRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5F;
        this.dispatcher = context.getEntityRenderDispatcher();
        this.blocks = context.getBlockModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(CorpseEntity e, State s, float partialTicks) {
        super.extractRenderState(e, s, partialTicks);
        fill(e, s, partialTicks);
        s.inner = null;
        if (s.pile) {
            blocks.update(s.block, DireContent.BONE_PILE.defaultBlockState(), TntRenderer.BLOCK_DISPLAY_CONTEXT);
            return;
        }
        Entity d = dummy(e);
        if (d == null) return;
        moveDummy(d, e.getX(), e.getY(), e.getZ());
        try {
            EntityRenderState inner = dispatcher.extractEntity(d, partialTicks);
            inner.nameTag = null;
            inner.scoreText = null;
            inner.leashStates = null;
            inner.shadowPieces.clear();
            inner.displayFireAnimation = false;
            s.inner = inner;
        } catch (Exception ex) {
            Dire.LOG.warn("Could not draw corpse of {}", e.mobId(), ex);
            e.clientDummyFailed = true;
            e.clientDummy = null;
        }
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (s.pile && !s.block.isEmpty()) {
            pose.pushPose();
            posePile(pose, s.yaw, s.hits);
            s.block.submit(pose, collector, s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor);
            pose.popPose();
        } else if (s.inner != null) {
            EntityRenderState inner = s.inner;
            inner.lightCoords = s.glow ? LightCoordsUtil.FULL_BRIGHT : s.lightCoords;
            inner.outlineColor = s.outlineColor;
            pose.pushPose();
            poseBody(pose, s.kind, s.age, s.rot, s.yaw, s.width, s.height, s.side, s.hits);
            dispatcher.getRenderer(inner).submit(inner, pose, collector, camera);
            pose.popPose();
        }
        super.submit(s, pose, collector, camera);
    }

    private static void fill(CorpseEntity e, State s, float partialTicks) {
        s.kind = e.kind();
        s.age = e.age(partialTicks);
        s.rot = e.rot(partialTicks);
        s.yaw = e.getYRot();
        s.width = e.mobWidth();
        s.height = e.mobHeight();
        s.side = e.side();
        s.hits = e.hits();
        s.pile = e.bonePile(partialTicks);
        s.glow = e.glowing(partialTicks);
    }
//?} else {
/*public class CorpseRenderer extends EntityRenderer<CorpseEntity> {
    private final EntityRenderDispatcher dispatcher;
    private final BlockRenderDispatcher blocks;

    public CorpseRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5F;
        this.dispatcher = context.getEntityRenderDispatcher();
        this.blocks = context.getBlockRenderDispatcher();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Override
    public void render(CorpseEntity e, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light) {
        float age = e.age(partialTicks);
        if (e.bonePile(partialTicks)) {
            pose.pushPose();
            posePile(pose, e.getYRot(), e.hits());
            blocks.renderSingleBlock(DireContent.BONE_PILE.defaultBlockState(), pose, buffers, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        } else {
            Entity d = dummy(e);
            if (d != null) {
                // far off so vanilla skips its name tag; the pose stack already sits at the corpse
                moveDummy(d, e.getX(), e.getY() + 4096.0, e.getZ());
                pose.pushPose();
                poseBody(pose, e.kind(), age, e.rot(partialTicks), e.getYRot(), e.mobWidth(), e.mobHeight(), e.side(), e.hits());
                try {
                    EntityRenderer r = dispatcher.getRenderer(d);
                    r.render(d, 0.0F, partialTicks, pose, buffers, e.glowing(partialTicks) ? LightTexture.FULL_BRIGHT : light);
                } catch (Exception ex) {
                    Dire.LOG.warn("Could not draw corpse of {}", e.mobId(), ex);
                    e.clientDummyFailed = true;
                    e.clientDummy = null;
                }
                pose.popPose();
            }
        }
        super.render(e, yaw, partialTicks, pose, buffers, light);
    }

    @Override
    public Identifier getTextureLocation(CorpseEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
*///?}

    static @Nullable Entity dummy(CorpseEntity e) {
        if (e.clientDummy != null) return e.clientDummy;
        if (e.clientDummyFailed || !(e.level() instanceof ClientLevel level)) return null;
        Entity d;
        if (e.kind() == CorpseKind.PLAYER) {
            UUID id = e.ownerUuid();
            String name = e.ownerName().isEmpty() ? "Player" : e.ownerName();
            d = new CorpsePlayer(level, new GameProfile(id != null ? id : new UUID(0L, 0L), name));
        } else {
            d = CorpseLook.make(level, e.mobId(), e.look());
        }
        if (d == null) {
            e.clientDummyFailed = true;
            return null;
        }
        // a client-made entity has no id on newer versions; keep it clear of real ones
        d.setId(-1000000 - e.getId());
        d.setYRot(0.0F);
        d.setXRot(0.0F);
        d.yRotO = 0.0F;
        d.xRotO = 0.0F;
        if (d instanceof LivingEntity le) {
            le.yBodyRot = 0.0F;
            le.yBodyRotO = 0.0F;
            le.yHeadRot = 0.0F;
            le.yHeadRotO = 0.0F;
            le.hurtTime = 0;
            le.deathTime = 0;
        }
        e.clientDummy = d;
        return d;
    }

    // a stand-in player with every skin layer shown
    private static final class CorpsePlayer extends RemotePlayer {
        CorpsePlayer(ClientLevel level, GameProfile profile) {
            super(level, profile);
            getEntityData().set(DATA_PLAYER_MODE_CUSTOMISATION, (byte) 0x7F);
        }
    }

    private static void moveDummy(Entity d, double x, double y, double z) {
        d.setPos(x, y, z);
        d.xo = d.xOld = x;
        d.yo = d.yOld = y;
        d.zo = d.zOld = z;
    }

    private static void rot(PoseStack pose, Axis axis, float deg) {
        //? if >=26.3 {
        /*pose.rotateDegrees(axis, deg);
        *///?} else {
        pose.mulPose(axis.rotationDegrees(deg));
        //?}
    }

    // in the frame after the yaw turn the mob faces +Z with its feet on the origin
    static void poseBody(PoseStack pose, CorpseKind kind, float age, float rot, float yaw, float w, float h, int side, int hits) {
        rot(pose, Axis.YP, -yaw);
        float squash = Math.max(0.35F, 1.0F - 0.2F * hits);
        switch (kind) {
            case FALL_BACK, PLAYER, FALL_SIDE -> {
                float a = fallAngle(age);
                float lift = w * (kind == CorpseKind.FALL_SIDE ? 0.42F : 0.3F) * (a / 90.0F) - rot * 0.12F;
                if (kind == CorpseKind.FALL_SIDE) {
                    pose.translate(-side * h / 2.0F, lift, 0.0F);
                    rot(pose, Axis.ZP, -side * a);
                    pose.scale(squash, 1.0F, 1.0F);
                } else {
                    pose.translate(0.0F, lift, h / 2.0F);
                    rot(pose, Axis.XP, -a);
                    pose.scale(1.0F, 1.0F, squash);
                }
            }
            case SPIDER -> {
                float t = Mth.clamp(age / CorpseEntity.SPIDER_FLIP_TICKS, 0.0F, 1.0F);
                float flip = 180.0F * (1.0F - (1.0F - t) * (1.0F - t));
                float arc = 0.7F * Mth.sin(t * Mth.PI);
                float curl = Mth.clamp((age - 40.0F) / 60.0F, 0.0F, 1.0F) * 0.35F;
                pose.translate(0.0F, arc + h * 0.5F - rot * 0.1F, 0.0F);
                rot(pose, Axis.ZP, side * flip);
                pose.translate(0.0F, -h * 0.5F, 0.0F);
                pose.scale(1.0F - curl, squash, 1.0F - curl * 0.6F);
            }
            case BONES -> {
                if (age < CorpseEntity.GLOW_TICKS) {
                    rot(pose, Axis.ZP, Mth.sin(age * 2.3F) * 4.0F * (age / CorpseEntity.GLOW_TICKS));
                } else {
                    float k = Mth.clamp((age - CorpseEntity.GLOW_TICKS) / CorpseEntity.COLLAPSE_TICKS, 0.0F, 1.0F);
                    pose.scale(1.0F + 0.3F * k, Math.max(0.05F, 1.0F - k), 1.0F + 0.3F * k);
                }
            }
        }
    }

    static void posePile(PoseStack pose, float yaw, int hits) {
        rot(pose, Axis.YP, -yaw);
        pose.scale(0.9F, Math.max(0.35F, 1.0F - 0.2F * hits) * 0.9F, 0.9F);
        pose.translate(-0.5F, 0.0F, -0.5F);
    }

    // falls with growing speed, then a small bounce as it hits the ground
    static float fallAngle(float age) {
        float f = CorpseEntity.FALL_TICKS;
        if (age < f) {
            float t = age / f;
            return 90.0F * t * t;
        }
        if (age < f + 8.0F) return 90.0F - 7.0F * Mth.sin((age - f) / 8.0F * Mth.PI);
        return 90.0F;
    }
}
