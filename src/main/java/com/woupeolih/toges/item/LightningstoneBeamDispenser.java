package com.woupeolih.toges.item;

import com.woupeolih.toges.config.TogesConfig;
import com.woupeolih.toges.init.TogesSoundEvents;
import com.woupeolih.toges.util.SkillUse;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public class LightningstoneBeamDispenser extends Item {
    public LightningstoneBeamDispenser(Item.Properties properties) {
        super(properties);
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack itemStack) {
        return ItemUseAnimation.BOW;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand interactionHand) {
        ItemStack itemStack = player.getItemInHand(interactionHand);
        if (!level.isClientSide()) {
            if (itemStack.getDamageValue() >= itemStack.getMaxDamage() - 1) {
                return InteractionResult.FAIL;
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(), TogesSoundEvents.LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER_GOLEM_START_BEAM, SoundSource.NEUTRAL, 1, 1);
        }
        player.startUsingItem(interactionHand);
        return InteractionResult.CONSUME;
    }

    @Override
    public int getUseDuration(ItemStack itemStack, LivingEntity livingEntity) {
        return 72000;
    }

    @Override
    public void onUseTick(Level level, LivingEntity livingEntity, ItemStack itemStack, int count) {
        if (livingEntity.getTicksUsingItem() == 20) {
            SkillUse.LightningstoneBeam(livingEntity, TogesConfig.LightningstoneBeamDispenserDamagePerTick);
            if (livingEntity instanceof ServerPlayer player && !player.getAbilities().instabuild) {
                player.getCooldowns().addCooldown(itemStack, 110);
            }
            itemStack.hurtAndBreak(1, livingEntity, EquipmentSlot.MAINHAND);
            level.playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), TogesSoundEvents.LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER_GOLEM_BEAM, SoundSource.NEUTRAL, 1, 1);
            livingEntity.stopUsingItem();
            this.releaseUsing(itemStack, level, livingEntity, count);
        }
        super.onUseTick(level, livingEntity, itemStack, count);
    }
}
