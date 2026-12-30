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
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Optional;

public class TogesLetter extends Item {
	public TogesLetter() {
		super(new Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
	}

	@Override
	public UseAnim getUseAnimation(ItemStack itemStack) {
		return UseAnim.TOOT_HORN;
	}

	@Override
	public int getUseDuration(ItemStack itemStack, LivingEntity livingEntity) {
		return 72000;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand interactionHand) {
		ItemStack itemStack = player.getItemInHand(interactionHand);
		player.startUsingItem(interactionHand);
		return InteractionResultHolder.consume(itemStack);
	}

	@Override
	public void releaseUsing(ItemStack itemStack, Level level, LivingEntity livingEntity, int n) {
		if (!(livingEntity instanceof Player player)) {
			return;
		}
		int n2 = this.getUseDuration(itemStack, livingEntity) - n;
		if (n2 < 5) {
			return;
		}
		if (level instanceof ServerLevel serverLevel) {
			BlockPos blockPos = findSpawnPositionNearFillOnBlock(player, 8);
			TogeEntity togeEntity;
			if (blockPos != null) {
				togeEntity = TogesEntityType.TOGE.get().spawn(serverLevel, blockPos, MobSpawnType.EVENT);
				if (togeEntity != null) {
					togeEntity.isFight = true;
					togeEntity.setDeltaMovement(0, 0, 0);
					player.getCooldowns().addCooldown(this, 120);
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
			Optional<BlockPos> optional = poiManager.find(holder -> holder.is(PoiTypes.MEETING), blockPos1 -> true, blockPos, n, PoiManager.Occupancy.ANY);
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
	public void appendHoverText(ItemStack itemStack, Item.TooltipContext tooltipContext, List<Component> list, TooltipFlag tooltipFlag) {
		super.appendHoverText(itemStack, tooltipContext, list, tooltipFlag);
		list.add(this.getDisplayName_0().withStyle(ChatFormatting.GRAY));
		list.add(this.getDisplayName_1().withStyle(ChatFormatting.GRAY));
		list.add(this.getDisplayName_2().withStyle(ChatFormatting.GRAY));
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
