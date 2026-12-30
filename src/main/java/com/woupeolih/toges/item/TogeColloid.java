package com.woupeolih.toges.item;

import com.woupeolih.toges.entity.boss.in.ITogeGlowEntity;
import com.woupeolih.toges.init.TogesFoods;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

import java.util.List;

public class TogeColloid extends Item {
	public TogeColloid() {
		super(new Properties().stacksTo(64).rarity(Rarity.EPIC).food(TogesFoods.TOGE_COLLOID));
	}

	@Override
	public int getUseDuration(ItemStack itemStack, LivingEntity livingEntity) {
		return 32;
	}

	@Override
	public UseAnim getUseAnimation(ItemStack itemStack) {
		return UseAnim.EAT;
	}

	@Override
	public SoundEvent getDrinkingSound() {
		return SoundEvents.GENERIC_EAT;
	}

	@Override
	public SoundEvent getEatingSound() {
		return SoundEvents.GENERIC_EAT;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand interactionHand) {
		return ItemUtils.startUsingInstantly(level, player, interactionHand);
	}

	@Override
	public ItemStack finishUsingItem(ItemStack itemStack, Level level, LivingEntity livingEntity) {
		if (livingEntity instanceof ITogeGlowEntity glowEntity) {
			glowEntity.setTogeGlow(!glowEntity.isTogeGlow());
		}
		return super.finishUsingItem(itemStack, level, livingEntity);
	}

	@Override
	public void appendHoverText(ItemStack itemStack, Item.TooltipContext tooltipContext, List<Component> list, TooltipFlag tooltipFlag) {
		list.add(this.getDisplayName().withStyle(ChatFormatting.GRAY));
		super.appendHoverText(itemStack, tooltipContext, list, tooltipFlag);
	}
	public MutableComponent getDisplayName() {
		return Component.translatable(this.getDescriptionId() + ".desc");
	}
}
