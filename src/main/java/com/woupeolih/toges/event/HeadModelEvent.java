package com.woupeolih.toges.event;

import net.neoforged.fml.common.EventBusSubscriber;
import com.woupeolih.toges.block.BaseBlock.ABaseBlock;
import com.woupeolih.toges.Toges;
import net.minecraft.client.model.SkullModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.SubscribeEvent;

@EventBusSubscriber(modid = Toges.MODID, value = Dist.CLIENT)
public final class HeadModelEvent {
    @SubscribeEvent
    public static void onCreateSkullModel(EntityRenderersEvent.CreateSkullModels event) {
        event.registerSkullModel(ABaseBlock.Types.CHUCKLESKULL, new SkullModel(event.getEntityModelSet().bakeLayer(ModelLayers.SKELETON_SKULL)));
        event.registerSkullModel(ABaseBlock.Types.TOGE, new SkullModel(event.getEntityModelSet().bakeLayer(ModelLayers.PLAYER_HEAD)));
    }
}
