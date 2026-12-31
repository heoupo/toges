package com.woupeolih.toges.item;

import com.woupeolih.toges.entity.boss.toge.TogeEntity;
import com.woupeolih.toges.init.TogesEntityType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypeIds;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;
import java.util.function.Consumer;

public class TogesLetter extends Item implements TooltipItem {
	public TogesLetter(Item.Properties properties) {
		super(properties);
	}

	@Override
	public ItemUseAnimation getUseAnimation(ItemStack itemStack) {
		return ItemUseAnimation.TOOT_HORN;
	}

	@Override
	public int getUseDuration(ItemStack itemStack, LivingEntity livingEntity) {
		return 72000;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand interactionHand) {
		ItemStack itemStack = player.getItemInHand(interactionHand);
		player.startUsingItem(interactionHand);
		return InteractionResult.CONSUME;
	}

	@Override
	public boolean releaseUsing(ItemStack itemStack, Level level, LivingEntity livingEntity, int n) {
		if (!(livingEntity instanceof Player player)) {
			return false;
		}
		int n2 = this.getUseDuration(itemStack, livingEntity) - n;
		if (n2 < 5) {
			return false;
		}
		if (level instanceof ServerLevel serverLevel) {
			BlockPos blockPos = findSpawnPositionNearFillOnBlock(player, 8);
			TogeEntity togeEntity;
			if (blockPos != null) {
				togeEntity = TogesEntityType.TOGE.get().spawn(serverLevel, blockPos, EntitySpawnReason.EVENT);
				if (togeEntity != null) {
					togeEntity.isFight = true;
					togeEntity.setDeltaMovement(0, 0, 0);
					player.getCooldowns().addCooldown(itemStack, 120);
					for (int i = 0; i < 60; ++i) {
						serverLevel.sendParticles(ParticleTypes.PORTAL, togeEntity.getRandomX(1.5), togeEntity.getRandomY(), togeEntity.getRandomZ(1.5), 0, 0.0, 0.0, 0.0, 0.0);
					}
					if (!player.getAbilities().instabuild) {
						itemStack.shrink(1);
					}
				}
			}
		}
		player.awardStat(Stats.ITEM_USED.get(this));
		return true;
	}

	public static BlockPos findSpawnPositionNear(LevelReader levelReader, BlockPos blockPos, int n) {
		BlockPos blockPos2 = blockPos.above();
		for (int i = 0; i < 128; ++i) {
			int n3;
			int n4 = blockPos.getX() + RandomSource.create().nextInt(n * 2) - n;
			BlockPos blockPos3 = new BlockPos(n4, blockPos.getY() + RandomSource.create().nextInt(n), blockPos.getZ() + RandomSource.create().nextInt(n * 2) - n).above().above().above();
			BlockState blockState = levelReader.getBlockState(blockPos3);
			if (!(blockState.isAir())) continue;
			blockPos2 = blockPos3;
			break;
		}
		return blockPos2;
	}
	public static BlockPos findSpawnPositionNearFillOnBlock(LivingEntity entity, int n) {
		return findSpawnPositionNearFillOnBlock(entity.level(), entity.blockPosition(), n);
	}
	public static BlockPos findSpawnPositionNearFill(LevelReader levelReader, BlockPos blockPos, int n) {
		if (levelReader instanceof ServerLevel serverLevel) {
			PoiManager poiManager = serverLevel.getPoiManager();
			Optional<BlockPos> optional = poiManager.find(holder -> holder.is(PoiTypeIds.MEETING), blockPos1 -> true, blockPos, n, PoiManager.Occupancy.ANY);
			BlockPos blockPos3 = optional.orElse(blockPos);
			return findSpawnPositionNear(serverLevel, blockPos3, n);
		}
		else {
			return findSpawnPositionNear(levelReader, blockPos, n);
		}
	}
	public static BlockPos findSpawnPositionNearFillOnBlock(LevelReader levelReader, BlockPos blockPos, int n) {
		BlockPos blockPos2 = findSpawnPositionNearFill(levelReader, blockPos, n);
		if (levelReader.getBlockState(new BlockPos(blockPos2.getX(), blockPos2.getY() - 1, blockPos2.getZ())).isAir()) {
			for (int i = 0; i < n * 4; ++i) {
				if (!levelReader.getBlockState(new BlockPos(blockPos2.getX(), blockPos2.getY() - i, blockPos2.getZ())).isAir()) {
					return new BlockPos(blockPos2.getX(), blockPos2.getY() - i + 1, blockPos2.getZ());
				}
			}
		}
		return blockPos2;
	}
	@Override
	public void appendTooltip(ItemStack itemStack, Item.TooltipContext tooltipContext, TooltipDisplay display,
							  Consumer<Component> tooltip, TooltipFlag tooltipFlag) {
		tooltip.accept(this.getDisplayName_0().withStyle(ChatFormatting.GRAY));
		tooltip.accept(this.getDisplayName_1().withStyle(ChatFormatting.GRAY));
		tooltip.accept(this.getDisplayName_2().withStyle(ChatFormatting.GRAY));
	}
	public MutableComponent getDisplayName_0() {
		return Component.translatable(this.getDescriptionId() + ".desc_0");
	}
	public MutableComponent getDisplayName_1() {
		return Component.translatable(this.getDescriptionId() + ".desc_1");
	}
	public MutableComponent getDisplayName_2() {
		return Component.translatable(this.getDescriptionId() + ".desc_2");
	}

}
