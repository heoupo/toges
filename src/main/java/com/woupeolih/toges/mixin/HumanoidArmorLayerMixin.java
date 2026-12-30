package com.woupeolih.toges.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.woupeolih.toges.entity.SigmaPigEntity;
import com.woupeolih.toges.entity.summoned.MuscleLightningstoneCubeWingEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerMixin<T extends LivingEntity, M extends HumanoidModel<T>, A extends HumanoidModel<T>> extends RenderLayer<T, M> {

    public HumanoidArmorLayerMixin(RenderLayerParent<T, M> renderLayerParent) {
        super(renderLayerParent);
    }

    @Inject(method = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;FFFFFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;setPartVisibility(Lnet/minecraft/client/model/HumanoidModel;Lnet/minecraft/world/entity/EquipmentSlot;)V"))
    public void renderArmorPieceAdd(PoseStack poseStack, MultiBufferSource multiBufferSource, T t, EquipmentSlot equipmentSlot, int n, A a, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (t instanceof SigmaPigEntity) {
            a.leftArm.yScale *= 1.15f;
            a.rightArm.yScale *= 1.15f;
            a.leftLeg.yScale *= 1.15f;
            a.rightLeg.yScale *= 1.15f;
            a.body.xScale *= 1.25f;
            a.body.yScale *= 1.3f;
            a.body.zScale *= 2f;
        }
        if (t instanceof MuscleLightningstoneCubeWingEntity) {
            a.head.xScale *= 2.0f;
            a.head.yScale *= 2.0f;
            a.head.zScale *= 2.0f;
            a.leftArm.xScale *= 4.0f;
            a.leftArm.yScale *= 4.0f;
            a.leftArm.zScale *= 4.0f;
            a.rightArm.xScale *= 4.0f;
            a.rightArm.yScale *= 4.0f;
            a.rightArm.zScale *= 4.0f;
            a.leftLeg.xScale *= 4.0f;
            a.leftLeg.yScale *= 2.67f;
            a.leftLeg.zScale *= 4.0f;
            a.rightLeg.xScale *= 4.0f;
            a.rightLeg.yScale *= 2.67f;
            a.rightLeg.zScale *= 4.0f;
            a.body.xScale *= 4.0f;
            a.body.yScale *= 4.0f;
            a.body.zScale *= 8.0f;
        }
    }
}
