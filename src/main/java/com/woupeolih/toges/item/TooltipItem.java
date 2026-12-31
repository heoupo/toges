package com.woupeolih.toges.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public interface TooltipItem {
	void appendTooltip(ItemStack itemStack, Item.TooltipContext tooltipContext, TooltipDisplay display,
					   Consumer<Component> tooltip, TooltipFlag tooltipFlag);
}
