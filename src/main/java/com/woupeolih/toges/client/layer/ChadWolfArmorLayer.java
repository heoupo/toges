package com.woupeolih.toges.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.model.ChadWolfModel;
import com.woupeolih.toges.client.model.ChadWolfRenderState;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Crackiness;
import net.minecraft.world.entity.Crackiness.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.Map;

public class ChadWolfArmorLayer extends RenderLayer<ChadWolfRenderState, ChadWolfModel<ChadWolfRenderState>> {

    private static final ResourceKey<EquipmentAsset> CHAD_WOLF_ARMOR_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID,
                    Identifier.fromNamespaceAndPath(Toges.MODID, "chad_wolf_armor"));

    private static final Map<Level, Identifier> ARMOR_CRACK_LOCATIONS = Map.of(
            Level.LOW, Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/chad_wolf/chad_wolf_armor_crackiness_low.png"),
            Level.MEDIUM, Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/chad_wolf/chad_wolf_armor_crackiness_medium.png"),
            Level.HIGH, Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/chad_wolf/chad_wolf_armor_crackiness_high.png")
    );

    private final Model<ChadWolfRenderState> armorModel;
    private final EquipmentLayerRenderer equipmentRenderer;

    public ChadWolfArmorLayer(
            RenderLayerParent<ChadWolfRenderState, ChadWolfModel<ChadWolfRenderState>> parent,
            Model<ChadWolfRenderState> armorModel,
            EquipmentLayerRenderer equipmentRenderer
    ) {
        super(parent);
        this.armorModel = armorModel;
        this.equipmentRenderer = equipmentRenderer;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords,
                       ChadWolfRenderState state, float yRot, float xRot) {
        ItemStack armorItem = state.bodyArmorItem;
        if (armorItem.isEmpty() || state.isBaby) {
            return;
        }

        Equippable equippable = armorItem.get(DataComponents.EQUIPPABLE);
        if (equippable == null || equippable.assetId().isEmpty()) {
            return;
        }

        int nextOrder = this.equipmentRenderer.renderLayers(
                EquipmentClientInfo.LayerType.WOLF_BODY,
                CHAD_WOLF_ARMOR_ASSET,
                this.armorModel,
                state,
                armorItem,
                poseStack,
                collector,
                lightCoords,
                state.outlineColor
        );
        this.maybeRenderCracks(poseStack, collector, lightCoords, armorItem, this.armorModel, state, nextOrder);
    }

    private void maybeRenderCracks(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords,
                                   ItemStack armorItem, Model<ChadWolfRenderState> model,
                                   ChadWolfRenderState state, int nextOrder) {
        Level crackiness = Crackiness.WOLF_ARMOR.byDamage(armorItem);
        if (crackiness == Level.NONE) {
            return;
        }

        Identifier damageTexture = ARMOR_CRACK_LOCATIONS.get(crackiness);
        collector.order(nextOrder).submitModel(
                model,
                state,
                poseStack,
                RenderTypes.wolfArmorCracks(damageTexture),
                lightCoords,
                OverlayTexture.NO_OVERLAY,
                state.outlineColor
        );
    }
}