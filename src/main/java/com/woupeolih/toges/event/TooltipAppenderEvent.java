package com.woupeolih.toges.event;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.item.TooltipItem;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.tooltip.TooltipAppender;
import net.neoforged.neoforge.common.tooltip.TooltipLocation;
import net.neoforged.neoforge.event.RegisterTooltipAppendersEvent;

/**
 * 26.4: registers a single tooltip appender that delegates to {@link TooltipItem} implementations.
 * {@link TooltipLocation#POST_CUSTOM} runs after the legacy per-item tooltip hook and before the
 * data-component tooltips, which is the same position the old {@code appendHoverText} overrides
 * occupied relative to those component tooltips.
 */
@EventBusSubscriber(modid = Toges.MODID)
public class TooltipAppenderEvent {
	private static final TooltipAppender TOOLTIP_ITEM_APPENDER = (itemStack, tooltipContext, display, player, tooltipFlag, tooltip) -> {
		if (itemStack.getItem() instanceof TooltipItem tooltipItem) {
			tooltipItem.appendTooltip(itemStack, tooltipContext, display, tooltip, tooltipFlag);
		}
	};

	@SubscribeEvent
	public static void registerTooltipAppenders(RegisterTooltipAppendersEvent event) {
		event.registerAppender(TooltipLocation.POST_CUSTOM, TOOLTIP_ITEM_APPENDER);
	}
}
