package com.woupeolih.toges.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.model.BlockEntityModel;
import com.woupeolih.toges.entity.projectile.RollingEastLightningstoneEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/**
 * 26.4.1 RenderPearl：模型渲染改走 {@code SubmitNodeCollector#submitModel}，
 * 自旋角在 {@code extractRenderState} 里根据速度算好放入 state。
 */
public class RollingEastLightningstoneEntityRenderer extends EntityRenderer<RollingEastLightningstoneEntity, RollingEastLightningstoneEntityRenderer.RollingState> {
    private final BlockEntityModel model;
    private static final Identifier LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/projectiles/rolling_east_lightningstone.png");

    public RollingEastLightningstoneEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new BlockEntityModel(context.bakeLayer(BlockEntityModel.LAYER_LOCATION));
    }

    @Override
    public RollingState createRenderState() {
        return new RollingState();
    }

    @Override
    public void extractRenderState(RollingEastLightningstoneEntity entity, RollingState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        if (entity.getDeltaMovement().lengthSqr() > 0) {
            double velocity = entity.getDeltaMovement().length();
            state.spinning = true;
            state.spinAngle = (entity.tickCount + partialTicks) * 10.0f * (float) velocity;
        } else {
            state.spinning = false;
        }
    }

    @Override
    public void submit(RollingState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        poseStack.pushPose();
        if (state.spinning) {
            poseStack.rotateDegrees(Axis.YP, state.spinAngle);
        }
        submitNodeCollector.submitModel(this.model, state, poseStack, RenderTypes.entityCutout(LOCATION),
                state.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, state.outlineColor);
        poseStack.popPose();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }

    public Identifier getTextureLocation(RollingState state) {
        return LOCATION;
    }

    public static class RollingState extends EntityRenderState {
        public boolean spinning;
        public float spinAngle;
    }
}
