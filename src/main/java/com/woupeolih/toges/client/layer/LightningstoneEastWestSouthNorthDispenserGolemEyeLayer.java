package com.woupeolih.toges.client.layer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.model.LightningstoneEastWestSouthNorthDispenserGolemModel;
import com.woupeolih.toges.entity.summoned.LightningstoneEastWestSouthNorthDispenserGolemEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class LightningstoneEastWestSouthNorthDispenserGolemEyeLayer<T extends LightningstoneEastWestSouthNorthDispenserGolemEntity, M extends LightningstoneEastWestSouthNorthDispenserGolemModel<T>> extends RenderLayer<T, M> {
    private static final RenderType LIGHT_EYE = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(Toges.MODID,"textures/entity/lightningstone_east_west_south_north_dispenser_golem/lightningstone_east_west_south_north_dispenser_golem_glow.png"));
    private static final RenderType REDSTONE_LIGHT_EYE = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(Toges.MODID,"textures/entity/lightningstone_east_west_south_north_dispenser_golem/redstone_east_west_south_north_dispenser_golem_glow.png"));
    public LightningstoneEastWestSouthNorthDispenserGolemEyeLayer(RenderLayerParent<T, M> p_117507_) {
        super(p_117507_);
    }
    public void render(@NotNull PoseStack p_116983_, MultiBufferSource p_116984_, int p_116985_, T t, float p_116987_, float p_116988_, float p_116989_, float p_116990_, float p_116991_, float p_116992_) {
        VertexConsumer $$10 = p_116984_.getBuffer(this.renderType(t));
        this.getParentModel().renderToBuffer(p_116983_, $$10, 15728640, OverlayTexture.NO_OVERLAY, -1);
    }

    public RenderType renderType(LightningstoneEastWestSouthNorthDispenserGolemEntity entity) {
        String string = ChatFormatting.stripFormatting(entity.getName().getString());
        if ("红石东西南北发射器傀儡".equals(string) || "Redstone East West South North Dispenser Golem".equals(string)) {
            return REDSTONE_LIGHT_EYE;
        }
    return LIGHT_EYE;}
}
