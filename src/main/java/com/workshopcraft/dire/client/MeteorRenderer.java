package com.workshopcraft.dire.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.workshopcraft.dire.meteor.MeteorEntity;
import com.workshopcraft.dire.registry.DireContent;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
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

//? if >=26.1 {
public class MeteorRenderer extends EntityRenderer<MeteorEntity, MeteorRenderer.State> {
    private final BlockModelResolver blocks;

    public static class State extends EntityRenderState {
        public final BlockModelRenderState block = new BlockModelRenderState();
        public float diameter;
        public float spin;
        public boolean landed;
    }

    public MeteorRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
        this.blocks = context.getBlockModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(MeteorEntity entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.diameter = entity.diameter();
        state.spin = (entity.tickCount + partialTicks) * 9.0F;
        state.landed = entity.landed();
        blocks.update(state.block, DireContent.METEOR_CORE.defaultBlockState(), TntRenderer.BLOCK_DISPLAY_CONTEXT);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.landed && !state.block.isEmpty()) {
            pose.pushPose();
            spinAndScale(pose, state.diameter, state.spin);
            state.block.submit(pose, collector, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, state.outlineColor);
            pose.popPose();
        }
        super.submit(state, pose, collector, camera);
    }
//?} else {
/*public class MeteorRenderer extends EntityRenderer<MeteorEntity> {
    private final BlockRenderDispatcher blocks;

    public MeteorRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
        this.blocks = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(MeteorEntity entity, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light) {
        if (!entity.landed()) {
            pose.pushPose();
            spinAndScale(pose, entity.diameter(), (entity.tickCount + partialTicks) * 9.0F);
            blocks.renderSingleBlock(DireContent.METEOR_CORE.defaultBlockState(), pose, buffers, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        super.render(entity, yaw, partialTicks, pose, buffers, light);
    }

    @Override
    public Identifier getTextureLocation(MeteorEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
*///?}

    private static void spinAndScale(PoseStack pose, float d, float spin) {
        pose.translate(0.0F, d / 2.0F, 0.0F);
        //? if >=26.3 {
        /*pose.rotateDegrees(Axis.YP, spin);
        pose.rotateDegrees(Axis.XP, spin * 0.7F);
        *///?} else {
        pose.mulPose(Axis.YP.rotationDegrees(spin));
        pose.mulPose(Axis.XP.rotationDegrees(spin * 0.7F));
        //?}
        pose.scale(d, d, d);
        pose.translate(-0.5F, -0.5F, -0.5F);
    }
}
