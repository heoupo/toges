package com.woupeolih.toges.item;

import com.woupeolih.toges.init.TogesSoundEvents;
import com.woupeolih.toges.util.SkillUse;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.Level;

public class LightningstoneEastBeastModifiedHead extends Item {
    public LightningstoneEastBeastModifiedHead(Item.Properties properties) {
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
            SkillUse.OrderCubeAssembling(player, 5, 3, 48, 4);
            if (!player.getAbilities().instabuild) {
                player.getCooldowns().addCooldown(itemStack, 750);
                this.damageMagicItem(player, itemStack);
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(), TogesSoundEvents.LIGHTNINGSTONE_EAST_BEAST_ROAR, SoundSource.NEUTRAL, 1, 1);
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
