package com.woupeolih.toges.item;

import com.woupeolih.toges.config.TogesConfig;
import com.woupeolih.toges.init.TogesSoundEvents;
import com.woupeolih.toges.util.Main;
import com.woupeolih.toges.util.SkillUse;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.Level;

public class TogeStaves extends Item {
    public TogeStaves(Item.Properties properties) {
        super(properties);
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack itemStack) {
        return ItemUseAnimation.SPEAR;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand interactionHand) {
        ItemStack itemStack = player.getItemInHand(interactionHand);
        if (!level.isClientSide()) {
            if (itemStack.getDamageValue() >= itemStack.getMaxDamage() - 1) {
                return InteractionResult.FAIL;
            }

            LivingEntity target;
            Entity hitEntity = Main.getTargetedEntity(player, 30);
            if (hitEntity instanceof LivingEntity livingHit) {
                target = livingHit;
            } else {
                target = player;
            }
            if (player.isShiftKeyDown()) {
                SkillUse.TogeNecromancerSummon(player, 12);
                if (!player.getAbilities().instabuild) {
                    player.getCooldowns().addCooldown(itemStack, 240);
                    this.damageMagicItem(player, itemStack);
                }
            } else {
                SkillUse.TogeNecromancerBullet(player, TogesConfig.TOGEStavesDamage, true, target);
                if (!player.getAbilities().instabuild) {
                    player.getCooldowns().addCooldown(itemStack, 35);
                    this.damageMagicItem(player, itemStack);
                }
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(), TogesSoundEvents.TOGE_ATTACK, SoundSource.NEUTRAL, 1, 1);
            player.swing(interactionHand, SwingAnimation.DEFAULT, true);

            return InteractionResult.CONSUME;
        }

        return InteractionResult.SUCCESS;
    }

    public void damageMagicItem(LivingEntity livingEntity, ItemStack itemStack) {
        if (livingEntity instanceof Player) {
            itemStack.hurtAndBreak(1, livingEntity, livingEntity.getUsedItemHand().asEquipmentSlot());
        }
    }
}
