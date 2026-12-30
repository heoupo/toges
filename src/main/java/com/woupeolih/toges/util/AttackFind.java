package com.woupeolih.toges.util;

import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.Objects;

public class AttackFind {
    //伤害类型
    public static DamageSource findDamageType(Entity entity, ResourceKey<DamageType> damageTypeResourceKey) {
        return new DamageSource(entity.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(damageTypeResourceKey));
    }
    public static DamageSource findDamageType(Entity entity, ResourceKey<DamageType> damageTypeResourceKey, Entity entity1, Entity entity2) {
        return new DamageSource(entity.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(damageTypeResourceKey), entity1, entity2);
    }
    public static DamageSource findDamageType(Entity entity, ResourceKey<DamageType> damageTypeResourceKey, Entity entity1) {
        return new DamageSource(entity.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(damageTypeResourceKey), entity1);
    }
    //非常规攻击触发效果
    public static void attackBegin(LivingEntity attacker, Entity hurt) {
        int i = getEnchantmentLevel(attacker, Enchantments.FIRE_ASPECT);
        if (i > 0) {
            hurt.igniteForSeconds(i * 4);
        }
    }
    //攻击
    public static boolean attackAfter(LivingEntity attacker, Entity hurt, float damageBase, float knockbackBase, boolean useCustomNumber, float customNumber) {
        if (!hurt.isAlive()) {
            return false;
        }
        float f = 0;
        float f1 = 0;
        if (attacker.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
            f = (float) attacker.getAttributeValue(Attributes.ATTACK_DAMAGE);
        };
        if (attacker.getAttribute(Attributes.ATTACK_KNOCKBACK) != null) {
            f1 = (float)attacker.getAttributeValue(Attributes.ATTACK_KNOCKBACK);
        }
        DamageSource damageSource = attacker instanceof Player player
                ? attacker.damageSources().playerAttack(player)
                : attacker.damageSources().mobAttack(attacker);
        if (hurt instanceof LivingEntity livingEntity) {
            if (attacker.level() instanceof ServerLevel serverLevel) {
                f = EnchantmentHelper.modifyDamage(serverLevel, attacker.getMainHandItem(), livingEntity, damageSource, f);
                f1 = EnchantmentHelper.modifyKnockback(serverLevel, attacker.getMainHandItem(), livingEntity, damageSource, f1);
            }
        }
        if (useCustomNumber) {
            f = customNumber;
        }
        if (f <= 0) {
            return false;
        }
        boolean bl;
        if (useCustomNumber) {
            bl = hurt.hurt(damageSource, f);
        } else {
            bl = hurt.hurt(damageSource, f * damageBase);
        }
        if (bl) {
            if (f1 > 0.0F && hurt instanceof LivingEntity livingEntity) {
                livingEntity.knockback((f1 * knockbackBase), Mth.sin(attacker.getYRot() * ((float)Math.PI / 180F)), (-Mth.cos(attacker.getYRot() * ((float)Math.PI / 180F))));
                attacker.setDeltaMovement(attacker.getDeltaMovement().multiply(0.6D, 1.0D, 0.6D));
            }
            if (hurt instanceof Player player) {
                maybeDisableShield(player, attacker.getMainHandItem(), player.isUsingItem() ? player.getUseItem() : ItemStack.EMPTY, attacker);
            }
            if (attacker.level() instanceof ServerLevel serverLevel) {
                EnchantmentHelper.doPostAttackEffects(serverLevel, hurt, damageSource);
            }
            attacker.setLastHurtMob(hurt);
        }
        return bl;
    }
    //破盾
    public  static void maybeDisableShield(Player player, ItemStack itemStack, ItemStack itemStack2, LivingEntity attacker) {
        if (!itemStack.isEmpty() && !itemStack2.isEmpty() && itemStack.canDisableShield(itemStack2, player, attacker) && itemStack2.getItem() instanceof ShieldItem) {
            float f = 0.25F + (float)getEnchantmentLevel(attacker, Enchantments.EFFICIENCY) * 0.05F;
            if (attacker.getRandom().nextFloat() < f) {
                player.getCooldowns().addCooldown(itemStack2.getItem(), 100);
                attacker.level().broadcastEntityEvent(player, (byte)30);
            }
        }
    }
    private static int getEnchantmentLevel(LivingEntity entity, ResourceKey<Enchantment> enchantment) {
        Holder<Enchantment> holder = entity.level().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(enchantment);
        return EnchantmentHelper.getEnchantmentLevel(holder, entity);
    }
    //判断主仆
    public static LivingEntity getOwnerTrue(Entity entity) {
        if (entity instanceof OwnableEntity ownable && ownable.getOwner() != null)
            return ownable.getOwner();
        return null;
    }
    //a的主人是不是b的仆从
    public static boolean SomeOwner(LivingEntity needOwner, LivingEntity needServant) {
        if (getOwnerTrue(needServant) != null && getOwnerTrue(needServant) == needOwner)
            return true;
        if (getOwnerTrue(needServant) != null)
            return SomeOwner(needOwner, getOwnerTrue(needServant));
        return false;
    }
    public static boolean hasMasterServantRelation(LivingEntity entityA, LivingEntity entityB) {
        return SomeOwner(entityA, entityB) || SomeOwner(entityB, entityA);
    }
    //不能攻击
    public static boolean FindCanNotAttack(LivingEntity attacker, Entity victim) {
        if (victim == null)
            return true;
        if (attacker == null)
            return true;
        if ((attacker.distanceToSqr(victim)) > Double.MAX_VALUE)
            return true;
        //对自身
        if (victim == attacker && attacker instanceof Mob mob && mob.getTarget() != attacker)
            return true;
        if (victim == attacker && !(attacker instanceof Mob))
            return true;
        if (attacker instanceof Mob mob && mob.getTarget() == victim)
            return false;
        if (victim instanceof Mob mob && mob.getTarget() == attacker)
            return false;
        {
            boolean victimHasOwner =  getOwnerTrue(victim) != null;
            boolean attackerHasOwner = getOwnerTrue(attacker) != null;
            //对主人的主人对仆从的仆从
            if (victim instanceof LivingEntity livingEntity && hasMasterServantRelation(attacker, livingEntity))
                return true;
            //对主人 对仆从
            if (attackerHasOwner && getOwnerTrue(attacker) != null && getOwnerTrue(attacker) == victim)
                return true;
            if (victimHasOwner && getOwnerTrue(victim) != null && getOwnerTrue(victim) == attacker)
                return true;
            //
            if (victimHasOwner && getOwnerTrue(victim) != null
                    && (attacker.isAlliedTo(getOwnerTrue(victim))))
                return true;
            if (attackerHasOwner && getOwnerTrue(attacker) != null && victim instanceof LivingEntity livingVictim
                    && (victim.isAlliedTo(getOwnerTrue(attacker))))
                return true;
            if (attackerHasOwner && getOwnerTrue(attacker) != null && victimHasOwner && getOwnerTrue(victim) != null
                    && (getOwnerTrue(attacker).isAlliedTo(getOwnerTrue(victim))))
                return true;
            //共同主人
            if (victimHasOwner && attackerHasOwner && getOwnerTrue(victim) != null && getOwnerTrue(attacker) != null &&
                    getOwnerTrue(victim) == getOwnerTrue(attacker))
                return true;
        }
        //玩家阵营-双方非目标
        if (attacker.isAlliedTo(victim))
            return true;
        //无法攻击-对方非目标
        if (victim instanceof LivingEntity livingEntity && !attacker.canAttack(livingEntity) || !attacker.canAttackType(victim.getType()))
            return true;
        //盔甲架
        return victim instanceof ArmorStand armorStand && armorStand.isMarker();
    }
    //不能攻击除非
    public static boolean FindCanNotAttack(LivingEntity attacker, Entity victim, Entity canNotAttack) {
        if (victim == null)
            return true;
        //并非
        if (canNotAttack == victim)
            return true;
        //对自身
        if (attacker == victim)
            return true;
        //阵营
        if (attacker.isAlliedTo(victim) && (!(victim instanceof Mob) || (victim instanceof Mob mob && mob.getTarget() != attacker)) && (!(attacker instanceof Mob) || (attacker instanceof Mob mob && mob.getTarget() != victim)))
            return true;
        //盔甲架
        if (victim instanceof ArmorStand armorStand && armorStand.isMarker())
            return true;
        return false;
    }
    //驯服生物可攻击选择
    public static boolean wantsToAttack(Mob mob, LivingEntity livingEntity, LivingEntity livingEntity2) {
        if (!(mob instanceof OwnableEntity ownable)) {
            return false;
        }
        if (ownable.getOwner() == null) {
            return false;
        }
        if (!(mob.canAttackType(livingEntity.getType()) && mob.canAttack(livingEntity))) {
            return false;
        }
        if (ownable.getOwner() == livingEntity) {
            return false;
        }
        if ((livingEntity instanceof Creeper || livingEntity instanceof Ghast)) {
            return false;
        }
        if (FindCanNotAttack(mob, livingEntity)) {
            return false;
        }
        //玩家能否互相攻击
        if (livingEntity instanceof Player player && livingEntity2 instanceof Player player2 && !(player2.canHarmPlayer(player))) {
            return false;
        }
        if (livingEntity instanceof OwnableEntity ownableTarget && ownableTarget.getOwner() != null && (ownableTarget.getOwner() == mob || ownableTarget.getOwner() == ownable.getOwner() || Objects.equals(ownableTarget.getOwnerUUID(), ownable.getOwnerUUID()) || Objects.equals(ownableTarget.getOwnerUUID(), mob.getUUID()))) {
            return false;
        }
        if (livingEntity instanceof OwnableEntity ownableTarget && ownableTarget.getOwner() != null && (ownableTarget.getOwner().isAlliedTo(livingEntity2) || ownableTarget.getOwner().isAlliedTo(mob))) {
            return false;
        }
        return !livingEntity.isAlliedTo(livingEntity2) && !livingEntity.isAlliedTo(mob);
    }

}
