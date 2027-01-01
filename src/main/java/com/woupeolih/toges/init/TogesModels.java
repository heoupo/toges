package com.woupeolih.toges.init;

import net.neoforged.fml.common.EventBusSubscriber;
import com.woupeolih.toges.client.model.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.SubscribeEvent;

@EventBusSubscriber(value = {Dist.CLIENT})
public class TogesModels {
	@SubscribeEvent
	public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
		event.registerLayerDefinition(TogeModel.LAYER_LOCATION, TogeModel::createBodyLayer);
		event.registerLayerDefinition(TogeNecromancerModel.LAYER_LOCATION, TogeNecromancerModel::createBodyLayer);
		event.registerLayerDefinition(LightningstoneEastBeastModel.LAYER_LOCATION, LightningstoneEastBeastModel::createBodyLayer);
		event.registerLayerDefinition(SigmaPigModel.LAYER_LOCATION, SigmaPigModel::createBodyLayer);
		event.registerLayerDefinition(BabySigmaPigModel.LAYER_LOCATION, BabySigmaPigModel::createBodyLayer);
		event.registerLayerDefinition(AlphaCowModel.LAYER_LOCATION, AlphaCowModel::createBodyLayer);
		event.registerLayerDefinition(BabyAlphaCowModel.LAYER_LOCATION, BabyAlphaCowModel::createBodyLayer);
		event.registerLayerDefinition(ChadWolfModel.LAYER_LOCATION, ChadWolfModel::createBodyLayer);
		event.registerLayerDefinition(BabyChadWolfModel.LAYER_LOCATION, BabyChadWolfModel::createBodyLayer);
		event.registerLayerDefinition(RotspiteModel.LAYER_LOCATION, RotspiteModel::createBodyLayer);
		event.registerLayerDefinition(BabyRotspiteModel.LAYER_LOCATION, BabyRotspiteModel::createBodyLayer);
		event.registerLayerDefinition(ChuckleskullModel.LAYER_LOCATION, ChuckleskullModel::createBodyLayer);
		event.registerLayerDefinition(ArmoredSpiteModel.LAYER_LOCATION, ArmoredSpiteModel::createBodyLayer);
		event.registerLayerDefinition(BabyArmoredSpiteModel.LAYER_LOCATION, BabyArmoredSpiteModel::createBodyLayer);
		event.registerLayerDefinition(ChuckleVanguardModel.LAYER_LOCATION, ChuckleVanguardModel::createBodyLayer);
		event.registerLayerDefinition(ChuckleVanguardShieldModel.LAYER_LOCATION, ChuckleVanguardShieldModel::createBodyLayer);
		event.registerLayerDefinition(TemperedRotspiteModel.LAYER_LOCATION, TemperedRotspiteModel::createBodyLayer);
		event.registerLayerDefinition(TemperedBabyRotspiteModel.LAYER_LOCATION, TemperedBabyRotspiteModel::createBodyLayer);
		event.registerLayerDefinition(TemperedChuckleskullModel.LAYER_LOCATION, TemperedChuckleskullModel::createBodyLayer);
		event.registerLayerDefinition(TemperedArmoredSpiteModel.LAYER_LOCATION, TemperedArmoredSpiteModel::createBodyLayer);
		event.registerLayerDefinition(TemperedBabyArmoredSpiteModel.LAYER_LOCATION, TemperedBabyArmoredSpiteModel::createBodyLayer);
		event.registerLayerDefinition(TemperedChuckleVanguardModel.LAYER_LOCATION, TemperedChuckleVanguardModel::createBodyLayer);
		event.registerLayerDefinition(TemperedChuckleVanguardShieldModel.LAYER_LOCATION, TemperedChuckleVanguardShieldModel::createBodyLayer);
		event.registerLayerDefinition(MuscleLightningstoneCubeWingModel.LAYER_LOCATION, MuscleLightningstoneCubeWingModel::createBodyLayer);
		event.registerLayerDefinition(LightningstoneEastWestSouthNorthDispenserGolemModel.LAYER_LOCATION, LightningstoneEastWestSouthNorthDispenserGolemModel::createBodyLayer);
		event.registerLayerDefinition(LightningstoneEastWestSouthNorthDispenserModel.LAYER_LOCATION, LightningstoneEastWestSouthNorthDispenserModel::createBodyLayer);

		event.registerLayerDefinition(TogeNecromancerBulletModel.LAYER_LOCATION, TogeNecromancerBulletModel::createBodyLayer);
		event.registerLayerDefinition(BlockEntityModel.LAYER_LOCATION, BlockEntityModel::createBodyLayer);
		event.registerLayerDefinition(MineModel.LAYER_LOCATION, MineModel::createBodyLayer);
	}
}
