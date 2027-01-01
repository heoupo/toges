//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.woupeolih.toges.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.model.ChadWolfModel;
import com.woupeolih.toges.client.model.ChadWolfRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.ColorCollection;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class ChadWolfCollarLayer extends RenderLayer<ChadWolfRenderState, ChadWolfModel<ChadWolfRenderState>> {
    private static final Identifier WOLF_COLLAR_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID,"textures/entity/chad_wolf/chad_wolf_collar.png");
    private static final Identifier WOLF_BABY_COLLAR_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID,"textures/entity/chad_wolf/chad_wolf_collar_baby.png");
    private static final ColorCollection<Integer> COLLAR_COLORS= CommonColors.TEXTURE_TINT_COLORS;;

    public ChadWolfCollarLayer(RenderLayerParent<ChadWolfRenderState, ChadWolfModel<ChadWolfRenderState>> renderer) {
        super(renderer);
    }

    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, ChadWolfRenderState state, float yRot, float xRot) {
        DyeColor collarColor = state.collarColor;
        if (collarColor != null && !state.isInvisible) {
            int color = COLLAR_COLORS.pick(collarColor);
            Identifier collarLocation = state.isBaby ? WOLF_BABY_COLLAR_LOCATION : WOLF_COLLAR_LOCATION;
            submitNodeCollector.order(1).submitModel(this.getParentModel(), state, poseStack, RenderTypes.entityCutout(collarLocation), lightCoords, OverlayTexture.NO_OVERLAY, color, (UvMapping)null, state.outlineColor);
        }

    }
}
