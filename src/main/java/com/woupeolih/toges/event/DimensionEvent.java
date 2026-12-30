package com.woupeolih.toges.event;

import net.neoforged.fml.common.EventBusSubscriber;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.SkyRenderer;
import com.woupeolih.toges.client.TogesDimensionSpecialEffects;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.bus.api.SubscribeEvent;

@EventBusSubscriber(modid = Toges.MODID, value = Dist.CLIENT)
public class DimensionEvent {

	@SubscribeEvent
	@OnlyIn(Dist.CLIENT)
	public static void registerDimensionSpecialEffects(RegisterDimensionSpecialEffectsEvent event) {
		new SkyRenderer();
		event.register(ResourceLocation.parse("toges:toges"), new TogesDimensionSpecialEffects());
	}
}
