package com.woupeolih.toges.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.woupeolih.toges.client.model.ChuckleVanguardModel;
import com.woupeolih.toges.client.model.ChuckleVanguardShieldModel;
import com.woupeolih.toges.client.model.TemperedChuckleVanguardModel;
import com.woupeolih.toges.client.model.TemperedChuckleVanguardShieldModel;
import com.woupeolih.toges.entity.ChuckleVanguardEntity;
import com.woupeolih.toges.entity.summoned.TemperedChuckleVanguardEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

public class TemperedShieldLayer extends RenderLayer<TemperedChuckleVanguardEntity, TemperedChuckleVanguardModel<TemperedChuckleVanguardEntity>> {
    private final TemperedChuckleVanguardShieldModel<TemperedChuckleVanguardEntity> model;
    private final ResourceLocation textureLocation;
    public TemperedShieldLayer(RenderLayerParent<TemperedChuckleVanguardEntity, TemperedChuckleVanguardModel<TemperedChuckleVanguardEntity>> renderLayerParent, EntityModelSet entityModelSet, ResourceLocation resourceLocation) {
        super(renderLayerParent);
        this.model = new TemperedChuckleVanguardShieldModel(entityModelSet.bakeLayer(TemperedChuckleVanguardShieldModel.LAYER_LOCATION));
        this.textureLocation = resourceLocation;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource multiBufferSource, int n, TemperedChuckleVanguardEntity t, float f, float f2, float f3, float f4, float f5, float f6) {
        Minecraft minecraft = Minecraft.getInstance();
        boolean bl = minecraft.shouldEntityAppearGlowing(t) && t.isInvisible();
        if (t.isInvisible() && !bl) {
            return;
        }
        if (!t.isShield()) {
            return;
        }
        if (t.isLeftHanded()){
            this.model.left_shield.visible =false;
            this.model.right_shield.visible =true;
        }
        else {
            this.model.right_shield.visible =false;
            this.model.left_shield.visible =true;
        }
        this.getParentModel().copyPropertiesTo(this.model);
        this.model.prepareMobModel(t, f, f2, f3);
        this.model.setupAnim(t, f, f2, f4, f5, f6);
        VertexConsumer vertexConsumer = multiBufferSource.getBuffer(RenderType.entityCutout(this.textureLocation));
        this.model.renderToBuffer(poseStack, vertexConsumer, n, LivingEntityRenderer.getOverlayCoords(t, 0.0f), 1.0f, 1.0f, 1.0f, 1.0f);
    }
}

