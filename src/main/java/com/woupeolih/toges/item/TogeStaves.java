package com.woupeolih.toges.item;


import com.woupeolih.toges.config.TogesConfig;
import com.woupeolih.toges.init.TogesItems;
import com.woupeolih.toges.init.TogesSoundEvents;
import com.woupeolih.toges.util.Main;
import com.woupeolih.toges.util.SkillUse;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public class TogeStaves extends Item {
    public TogeStaves() {
        super(new Properties().stacksTo(1).fireResistant().durability(9178).rarity(Rarity.EPIC));
    }
    @Override
    public UseAnim getUseAnimation(ItemStack itemStack) {
        return UseAnim.SPEAR;
    }
    @Override
    public boolean isValidRepairItem(ItemStack itemStack, ItemStack itemStack2) {
        return itemStack2.is(TogesItems.TOGE_COLLOID.get()) || super.isValidRepairItem(itemStack, itemStack2);
    }
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand interactionHand) {
        ItemStack itemStack = player.getItemInHand(interactionHand);
        if (!level.isClientSide) {
            if (itemStack.getDamageValue() >= itemStack.getMaxDamage() - 1) {
                return InteractionResultHolder.fail(itemStack);
            }

            LivingEntity target;
            Entity hitEntity = Main.getTargetedEntity(player, 30);
            if (hitEntity instanceof LivingEntity livingHit) {
                target = livingHit;
            } else {
                target = player;
            }
            if(player.isShiftKeyDown()) {
                SkillUse.TogeNecromancerSummon(player, 12);
                if (!player.getAbilities().instabuild) {
                    player.getCooldowns().addCooldown(this, 240);
                    this.damageMagicItem(player, itemStack);
                }
            }
            else {
                SkillUse.TogeNecromancerBullet(player, TogesConfig.TOGEStavesDamage,true,target);
                if (!player.getAbilities().instabuild) {
                    player.getCooldowns().addCooldown(this, 35);
                    this.damageMagicItem(player, itemStack);
                }
            }
            level.playSound(null,player.getX(),player.getY(),player.getZ(), TogesSoundEvents.TOGE_ATTACK, SoundSource.NEUTRAL,1,1);
            player.swing(interactionHand);

            return InteractionResultHolder.consume(itemStack);
        }

        return InteractionResultHolder.success(itemStack);
    }


    public void damageMagicItem(LivingEntity livingEntity, ItemStack itemStack) {
        if (livingEntity instanceof Player player) {
            itemStack.hurtAndBreak(1, player, player2 -> player2.broadcastBreakEvent(livingEntity.getUsedItemHand()));
        }
    }
}
