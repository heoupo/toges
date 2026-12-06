package com.woupeolih.toges.item;

import com.woupeolih.toges.config.TogesConfig;
import com.woupeolih.toges.init.TogesItems;
import com.woupeolih.toges.init.TogesSoundEvents;
import com.woupeolih.toges.util.SkillUse;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import org.apache.logging.log4j.core.jmx.Server;

public class LightningstoneBeamDispenser extends Item implements Equipable {
    public LightningstoneBeamDispenser() {
        super(new Properties().stacksTo(1).fireResistant().durability(325).rarity(Rarity.RARE));
    }
    @Override
    public UseAnim getUseAnimation(ItemStack itemStack) {
        return UseAnim.BOW;
    }
    @Override
    public boolean isValidRepairItem(ItemStack itemStack, ItemStack itemStack2) {
        return itemStack2.is(TogesItems.LIGHTNINGSTONE.get()) || super.isValidRepairItem(itemStack, itemStack2);
    }
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand interactionHand) {
        ItemStack itemStack = player.getItemInHand(interactionHand);
        if (!level.isClientSide) {
            if (itemStack.getDamageValue() >= itemStack.getMaxDamage() - 1) {
                return InteractionResultHolder.fail(itemStack);
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(), TogesSoundEvents.LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER_GOLEM_START_BEAM, SoundSource.NEUTRAL, 1, 1);
        }
        //使用
        player.startUsingItem(interactionHand);
        return InteractionResultHolder.consume(itemStack);
    }
    @Override
    public int getUseDuration(ItemStack itemStack) {
        return 72000;
    }
    @Override
    public void onUseTick(Level level, LivingEntity livingEntity, ItemStack itemStack, int count) {
        if (livingEntity.getTicksUsingItem() == 20) {
            SkillUse.LightningstoneBeam(livingEntity, TogesConfig.LightningstoneBeamDispenserDamagePerTick);
            if (livingEntity instanceof ServerPlayer player && !player.getAbilities().instabuild) {
                player.getCooldowns().addCooldown(this, 110);
            }
            itemStack.hurtAndBreak(1, livingEntity, livingEntitys -> livingEntitys.broadcastBreakEvent(EquipmentSlot.MAINHAND));
            level.playSound(null,livingEntity.getX(),livingEntity.getY(),livingEntity.getZ(), TogesSoundEvents.LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER_GOLEM_BEAM, SoundSource.NEUTRAL,1,1);
            livingEntity.stopUsingItem();
            this.releaseUsing(itemStack, level, livingEntity, count);
        }
        super.onUseTick(level, livingEntity, itemStack, count);
    }
    @Override
    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.HEAD;
    }
}
