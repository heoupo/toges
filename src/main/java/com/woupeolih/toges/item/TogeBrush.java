package com.woupeolih.toges.item;

import com.woupeolih.toges.entity.ITogeGlowEntity;
import com.woupeolih.toges.init.TogesItems;
import com.woupeolih.toges.util.Main;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class TogeBrush extends BrushItem{
	public TogeBrush() {
		super(new Properties().stacksTo(1).durability(800).rarity(Rarity.EPIC));
	}

	@Override
	public boolean isValidRepairItem(ItemStack itemStack, ItemStack itemStack2) {
		return itemStack2.is(TogesItems.TOGES_LETTER.get()) || super.isValidRepairItem(itemStack, itemStack2);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand interactionHand) {
		ItemStack itemStack = player.getItemInHand(interactionHand);
		player.swing(interactionHand);
		if (Main.getTargetedEntity(player, (double)3.0F) != null) {
			Entity var6 = Main.getTargetedEntity(player, (double)3.0F);
			if (var6 instanceof ITogeGlowEntity livingEntity) {
                livingEntity.setTogeGlow(!livingEntity.isTogeGlow());
			}
		}
			return InteractionResultHolder.consume(itemStack);
	}


	@Override
	public int getEnchantmentValue() {
		return 15;
	}
	@Override
	public void appendHoverText(ItemStack itemStack, @Nullable Level level, List<Component> list, TooltipFlag tooltipFlag) {
		list.add(this.getDisplayName().withStyle(ChatFormatting.GRAY));
		super.appendHoverText(itemStack, level, list, tooltipFlag);
	}
	public MutableComponent getDisplayName() {
		return Component.translatable(this.getDescriptionId() + ".desc");
	}
}


