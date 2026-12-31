package com.woupeolih.toges.item;

import com.woupeolih.toges.util.Main;
import com.woupeolih.toges.util.TogeGlow;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class TogeBrush extends BrushItem implements TooltipItem {
	public TogeBrush(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand interactionHand) {
		ItemStack itemStack = player.getItemInHand(interactionHand);
		player.swing(interactionHand, SwingAnimation.DEFAULT, true);
		if (Main.getTargetedEntity(player, (double) 3.0F) != null) {
			Entity var6 = Main.getTargetedEntity(player, (double) 3.0F);
			// Server-authoritative glow toggle, so the 26.4 attachment / synched-data update is not
			// overwritten by a simultaneous client-side toggle.
			if (!level.isClientSide() && var6 instanceof LivingEntity livingEntity) {
				TogeGlow.setGlowing(livingEntity, !TogeGlow.isGlowing(livingEntity));
			}
		}
		return InteractionResult.CONSUME;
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
