package com.workshopcraft.dire.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.workshopcraft.dire.Dire;
import com.workshopcraft.dire.armor.DireArmor;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=1.21.2 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
//?} else {
/*import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
*///?}

// Draws the Meteoric Iron plates as their own layer over any reinforced armour piece, after its trim.
//? if >=1.21.2 {
@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerMixin<S extends HumanoidRenderState, A extends HumanoidModel<S>> {
    @Unique
    private static final ResourceKey<EquipmentAsset> DIRE_REINFORCED = ResourceKey.create(EquipmentAssets.ROOT_ID, Dire.id("reinforced"));

    @Shadow
    @Final
    private EquipmentLayerRenderer equipmentRenderer;

    @Shadow
    private A getArmorModel(S state, EquipmentSlot slot) {
        throw new AssertionError();
    }

    @Inject(method = "renderArmorPiece", at = @At("TAIL"))
    private void dire$reinforced(PoseStack poseStack, SubmitNodeCollector collector, ItemStack stack, EquipmentSlot slot, int light, S state, CallbackInfo ci) {
        if (state.isBaby || !DireArmor.isReinforced(stack) || !HumanoidArmorLayer.shouldRender(stack, slot)) return;
        EquipmentClientInfo.LayerType type = slot == EquipmentSlot.LEGS ? EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS : EquipmentClientInfo.LayerType.HUMANOID;
        equipmentRenderer.renderLayers(type, DIRE_REINFORCED, getArmorModel(state, slot), state, ItemStack.EMPTY, poseStack, collector, light, null, state.outlineColor, 10);
    }
}
//?} else {
/*@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerMixin<T extends LivingEntity, M extends HumanoidModel<T>, A extends HumanoidModel<T>> extends RenderLayer<T, M> {
    @Unique
    private static final Identifier DIRE_OUTER = Dire.id("textures/models/armor/reinforced_layer_1.png");
    @Unique
    private static final Identifier DIRE_INNER = Dire.id("textures/models/armor/reinforced_layer_2.png");
    @Unique
    private static final EquipmentSlot[] DIRE_SLOTS = {EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.HEAD};

    private HumanoidArmorLayerMixin(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Shadow
    private A getArmorModel(EquipmentSlot slot) {
        throw new AssertionError();
    }

    @Shadow
    protected abstract void setPartVisibility(A model, EquipmentSlot slot);

    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V", at = @At("TAIL"))
    private void dire$reinforced(PoseStack pose, MultiBufferSource buffers, int light, T entity, float a, float b, float c, float d, float e, float f, CallbackInfo ci) {
        for (EquipmentSlot slot : DIRE_SLOTS) {
            ItemStack stack = entity.getItemBySlot(slot);
            if (!(stack.getItem() instanceof ArmorItem armor) || armor.getEquipmentSlot() != slot || !DireArmor.isReinforced(stack)) continue;
            A model = getArmorModel(slot);
            getParentModel().copyPropertiesTo(model);
            setPartVisibility(model, slot);
            VertexConsumer vc = buffers.getBuffer(RenderType.armorCutoutNoCull(slot == EquipmentSlot.LEGS ? DIRE_INNER : DIRE_OUTER));
            //? if >=1.21 {
            /^model.renderToBuffer(pose, vc, light, OverlayTexture.NO_OVERLAY);
            ^///?} else {
            /^model.renderToBuffer(pose, vc, light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            ^///?}
        }
    }
}
*///?}
