package com.woupeolih.toges.event;

import net.neoforged.fml.common.EventBusSubscriber;
import com.woupeolih.toges.block.BaseBlock.ABaseBlock;
import com.woupeolih.toges.Toges;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.SubscribeEvent;

@EventBusSubscriber(modid = Toges.MODID, value = Dist.CLIENT)
public final class HeadModelEvent {
    @SubscribeEvent
    public static void onCreateSkullModel(EntityRenderersEvent.CreateSkullModels event) {
        event.registerSkullModel(ABaseBlock.Types.CHUCKLESKULL, ModelLayers.SKELETON_SKULL,
                Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/chuckleskull_skull.png"));
        event.registerSkullModel(ABaseBlock.Types.TOGE, ModelLayers.PLAYER_HEAD,
                Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/toge.png"));
    }
}
