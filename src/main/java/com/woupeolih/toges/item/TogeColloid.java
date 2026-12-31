package com.woupeolih.toges.item;

import com.woupeolih.toges.util.TogeGlow;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class TogeColloid extends Item implements TooltipItem {
	public TogeColloid(Item.Properties properties) {
		super(properties);
	}

	@Override
	public int getUseDuration(ItemStack itemStack, LivingEntity livingEntity) {
		return 32;
	}

	@Override
	public ItemUseAnimation getUseAnimation(ItemStack itemStack) {
		return ItemUseAnimation.EAT;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand interactionHand) {
		return ItemUtils.startUsingInstantly(level, player, interactionHand);
	}

	@Override
	public ItemStack finishUsingItem(ItemStack itemStack, Level level, LivingEntity livingEntity) {
		// Authoritative server-side toggle; the synced data attachment / synched entity data then reaches
		// the player. Toggling on both sides races with the clientbound attachment update in 26.4.
		if (!level.isClientSide()) {
			TogeGlow.setGlowing(livingEntity, !TogeGlow.isGlowing(livingEntity));
		}
		return super.finishUsingItem(itemStack, level, livingEntity);
	}

	@Override
	public void appendTooltip(ItemStack itemStack, Item.TooltipContext tooltipContext, TooltipDisplay display,
							  Consumer<Component> tooltip, TooltipFlag tooltipFlag) {
		tooltip.accept(this.getDisplayName().withStyle(ChatFormatting.GRAY));
	}

	public MutableComponent getDisplayName() {
		return Component.translatable(this.getDescriptionId() + ".desc");
	}
}
