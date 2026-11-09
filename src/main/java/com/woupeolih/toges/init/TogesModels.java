package com.woupeolih.toges.init;

import com.woupeolih.toges.client.model.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = {Dist.CLIENT})
public class TogesModels {
	@SubscribeEvent
	public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
		event.registerLayerDefinition(TogeModel.LAYER_LOCATION, TogeModel::createBodyLayer);
		event.registerLayerDefinition(TogeNecromancerModel.LAYER_LOCATION, TogeNecromancerModel::createBodyLayer);
		event.registerLayerDefinition(LightingstoneEastBeastModel.LAYER_LOCATION, LightingstoneEastBeastModel::createBodyLayer);
		event.registerLayerDefinition(TogeNecromancerBulletModel.LAYER_LOCATION, TogeNecromancerBulletModel::createBodyLayer);
		event.registerLayerDefinition(BlockEntityModel.LAYER_LOCATION, BlockEntityModel::createBodyLayer);
		event.registerLayerDefinition(SigmaPigModel.LAYER_LOCATION, SigmaPigModel::createBodyLayer);
		event.registerLayerDefinition(AlphaCowModel.LAYER_LOCATION, AlphaCowModel::createBodyLayer);
		event.registerLayerDefinition(ChadWolfModel.LAYER_LOCATION, ChadWolfModel::createBodyLayer);
		event.registerLayerDefinition(RotspiteModel.LAYER_LOCATION, RotspiteModel::createBodyLayer);
		event.registerLayerDefinition(BabyRotspiteModel.LAYER_LOCATION, BabyRotspiteModel::createBodyLayer);
		event.registerLayerDefinition(ChuckleskullModel.LAYER_LOCATION, ChuckleskullModel::createBodyLayer);
		event.registerLayerDefinition(ArmoredSpiteModel.LAYER_LOCATION, ArmoredSpiteModel::createBodyLayer);
		event.registerLayerDefinition(ChuckleVanguardModel.LAYER_LOCATION, ChuckleVanguardModel::createBodyLayer);
		event.registerLayerDefinition(MuscleLightingstoneCubeWingModel.LAYER_LOCATION, MuscleLightingstoneCubeWingModel::createBodyLayer);
	}
}
