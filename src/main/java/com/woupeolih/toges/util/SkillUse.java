package com.woupeolih.toges.util;

import com.woupeolih.toges.entity.ArmoredSpiteEntity;
import com.woupeolih.toges.entity.ChuckleVanguardEntity;
import com.woupeolih.toges.entity.MuscleLightingstoneCubeWingEntity;
import com.woupeolih.toges.entity.projectile.LightingstoneElectricityRingEntity;
import com.woupeolih.toges.entity.projectile.RollingEastLightingstoneEntity;
import com.woupeolih.toges.entity.projectile.RollingEastLightingstoneMudEntity;
import com.woupeolih.toges.entity.projectile.TogeNecromancerBulletEntity;
import com.woupeolih.toges.init.TogesEntityType;
import com.woupeolih.toges.init.TogesParticleTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.scores.PlayerTeam;

import java.util.List;

public class SkillUse {
    //无敌宇宙死灵法师射弹
    public static boolean TogeNecromancerBullet(LivingEntity caster){
        double d0 = caster.getX();
        double d1 = caster.getEyeY() - 0.25f;
        double d2 = caster.getZ();
        if (caster instanceof Mob casterMob){
            if (casterMob.getTarget() != null) {
                casterMob.getLookControl().setLookAt(casterMob.getTarget(), 360.0f, 360.0f);
                casterMob.lookAt(casterMob.getTarget(), 360.0f, 360.0f);
            }
            if (caster.getRandom().nextFloat() > 0.85f) {
                for (int i = 0; i < 3; ++i) {
                    TogeNecromancerBulletEntity witherskull = new TogeNecromancerBulletEntity(TogesEntityType.TOGE_NECROMANCER_BULLET.get(), caster.level());
                    witherskull.setPosRaw(d0, d1, d2);
                    witherskull.shootFromRotation(caster, caster.getXRot(), (caster.getYRot() - 15 + i * 15f), 0f, 1f, 0);
                    witherskull.setOwner(caster);
                    if (i==1) {
                        witherskull.setTarget(casterMob.getTarget());
                    }
                    caster.level().addFreshEntity(witherskull);
                }
            }
            else {
                TogeNecromancerBulletEntity witherskull = new TogeNecromancerBulletEntity(TogesEntityType.TOGE_NECROMANCER_BULLET.get(), caster.level());
                witherskull.setPosRaw(d0, d1, d2);
                witherskull.shootFromRotation(caster, caster.getXRot(), caster.getYRot(), 0f, 1f, 0);
                witherskull.setOwner(caster);
                witherskull.setTarget(casterMob.getTarget());
                caster.level().addFreshEntity(witherskull);
            }
        }
        return true;
    }
    //无敌宇宙死灵法师召唤
    public static boolean TogeNecromancerSummon(LivingEntity caster,int n) {
        if (caster.level() instanceof ServerLevel serverLevel) {
            PlayerTeam teams = (PlayerTeam) caster.getTeam();
            int count = 4;
            for (int i = 0; i < count; ++i) {
                BlockPos summonPos = Main.findSpawnPositionNearFillOnBlock(caster, 6);
                if (n == 1) {
                    ChuckleVanguardEntity chuckleVanguard = TogesEntityType.CHUCKLE_VANGUARD.get().spawn(serverLevel, BlockPos.containing(summonPos.getX(), summonPos.getY(), summonPos.getZ()), MobSpawnType.MOB_SUMMONED);
                    if (chuckleVanguard != null) {
                        if (teams != null) {
                            serverLevel.getScoreboard().addPlayerToTeam(chuckleVanguard.getStringUUID(), teams);
                        }
                        if (caster instanceof Mob casterMob && casterMob.getTarget() != null && casterMob.getTarget() != caster) {
                            chuckleVanguard.setTarget(casterMob.getTarget());
                            serverLevel.sendParticles(TogesParticleTypes.TOGE_SUMMON.get(), chuckleVanguard.getX(), chuckleVanguard.getY(), chuckleVanguard.getZ(), 0, 0, 0, 0, 0);
                        }
                    }
                }
                if (n == 2) {
                    ArmoredSpiteEntity armoredSpiteEntity = TogesEntityType.ARMORED_SPITE.get().spawn(serverLevel, BlockPos.containing(summonPos.getX(), summonPos.getY(), summonPos.getZ()), MobSpawnType.MOB_SUMMONED);
                    if (armoredSpiteEntity != null) {
                        if (teams != null) {
                            serverLevel.getScoreboard().addPlayerToTeam(armoredSpiteEntity.getStringUUID(), teams);
                        }
                        if (caster instanceof Mob casterMob &&casterMob.getTarget() != null && casterMob.getTarget() != caster) {
                            armoredSpiteEntity.setTarget(casterMob.getTarget());
                        }
                        serverLevel.sendParticles(TogesParticleTypes.TOGE_SUMMON.get(), armoredSpiteEntity.getX(), armoredSpiteEntity.getY(), armoredSpiteEntity.getZ(), 0, 0, 0, 0, 0);
                    }
                }
            }
            List<Monster> list = serverLevel.getEntitiesOfClass(Monster.class, caster.getBoundingBox().inflate(32, 32, 32));
            for (Monster chuckleskullEntity : list) {
                if (chuckleskullEntity == null) continue;
                if (caster instanceof Mob casterMob && chuckleskullEntity == casterMob.getTarget()) continue;
                if (!caster.isAlliedTo(chuckleskullEntity)) continue;
                if ((caster.distanceTo(chuckleskullEntity)) > 64) continue;
                if ((chuckleskullEntity.getTeam() != null || caster.getTeam() != null) && !caster.isAlliedTo(chuckleskullEntity))
                    continue;
                if (caster instanceof Mob casterMob && casterMob.getTarget() != null && casterMob.getTarget() != caster) {
                    chuckleskullEntity.setTarget(casterMob.getTarget());
                }
            }
            serverLevel.gameEvent(GameEvent.ENTITY_PLACE, new BlockPos((int) caster.getX(), (int) caster.getY(), (int) caster.getZ()), GameEvent.Context.of(caster));
        }
        return true;
    }
    //雷石双电环
    public static boolean LightingstoneTwoElectricityRing(LivingEntity caster, double spellDamage,int count) {
        if (caster.level() instanceof ServerLevel serverLevel) {
            LightingstoneElectricityRingEntity spell;
            LightingstoneElectricityRingEntity exspell;
            float angleDeg = 35.0F;        // 相对水平朝向的偏转角度（正=右，左=右）
            double distance = 5.5;        // 沿偏转方向前进的格数
            double yCenterOffset = 0.5;   // 垂直中心相对脚部
            float yRotRad = (caster.getYRot() + 90.0F + angleDeg) * ((float)Math.PI / 180F);
            double cx = caster.getX() + (double) Mth.cos(yRotRad) * distance;
            double cz = caster.getZ() + (double)Mth.sin(yRotRad) * distance;
            double cy = caster.getY() + yCenterOffset;
            float ExyRotRad = (caster.getYRot() + 90.0F - angleDeg) * ((float)Math.PI / 180F);
            double Excx = caster.getX() + (double) Mth.cos(ExyRotRad) * distance;
            double Excz = caster.getZ() + (double)Mth.sin(ExyRotRad) * distance;
            for (int i = 0; i < count; ++i) {
                spell = new LightingstoneElectricityRingEntity(spellDamage, serverLevel, caster, 0, 0, 0);
                spell.setPos(cx, cy, cz);
                spell.setOwner(caster);
                serverLevel.addFreshEntity(spell);
                exspell = new LightingstoneElectricityRingEntity(spellDamage, serverLevel, caster, 0, 0, 0);
                exspell.setPos(Excx, cy, Excz);
                exspell.setOwner(caster);
                serverLevel.addFreshEntity(exspell);
            }
        }
        return true;
    }
    //滚东雷石
    public static boolean RollingEastLightingstone(LivingEntity caster, Entity target, double spellDamage, int count, float distance, boolean isPlayer) {
        if (caster.level() instanceof ServerLevel serverLevel) {
            RollingEastLightingstoneEntity rollingEastLightingstone;
            for (int i = 0; i < count; ++i) {
                if (!isPlayer && target != caster && caster instanceof Mob mob && target != null) {
                    mob.getLookControl().setLookAt(target, 360.0f, 360.0f);
                    mob.lookAt(target, 360.0f, 360.0f);
                }
                rollingEastLightingstone = new RollingEastLightingstoneEntity(spellDamage,serverLevel,caster);
                rollingEastLightingstone.shootFromRotation(caster, caster.getXRot(), (caster.getYRot() - ((count - 1) * distance) / 2 + i * distance), 0.0f, 1, 5);
                rollingEastLightingstone.setOwner(caster);
                serverLevel.addFreshEntity(rollingEastLightingstone);
            }
        }
        return true;
    }
    //滚东雷石泥
    public static boolean RollingEastLightingstoneMud(LivingEntity caster, Entity target, int spellLevelDamage, float spellLevelSpeed, float spellLevelAccuracy, boolean isPlayer) {
        if (caster.level() instanceof ServerLevel serverLevel) {
            RollingEastLightingstoneMudEntity rollingEastLightingstoneMud;
            if (!isPlayer && target != caster && caster instanceof Mob mob && target != null) {
                mob.getLookControl().setLookAt(target, 360.0f, 360.0f);
                mob.lookAt(target, 360.0f, 360.0f);
            }
            rollingEastLightingstoneMud = new RollingEastLightingstoneMudEntity(spellLevelDamage, serverLevel, caster);
            rollingEastLightingstoneMud.shootFromRotation(caster, caster.getXRot(), caster.getYRot(), 0.0f, spellLevelSpeed, spellLevelAccuracy);
            rollingEastLightingstoneMud.setOwner(caster);
            serverLevel.addFreshEntity(rollingEastLightingstoneMud);
        }
        return true;
    }
    //号令立方组装
    public static boolean OrderCubeAssembling(LivingEntity caster, int skillEffectTime, int skillEffectLevel, int skillDistance,int count) {
        if (caster.level() instanceof ServerLevel serverLevel) {
            PlayerTeam teams = (PlayerTeam) caster.getTeam();
            List<LivingEntity> list = serverLevel.getEntitiesOfClass(LivingEntity.class, caster.getBoundingBox().inflate(skillDistance, skillDistance, skillDistance));
            for (LivingEntity livingEntityControl : list) {
                if (livingEntityControl == null) continue;
                if (AttackFind.FindCanNotAttack(caster, livingEntityControl)) continue;
                for (int i = 0; i < count; ++i) {
                    BlockPos summonPos = Main.findSpawnPositionNearFillOnBlock(caster, 15);
                    MuscleLightingstoneCubeWingEntity muscleLightingstoneCubeWing = TogesEntityType.MUSCLE_LIGHTINGSTONE_CUBE_WING.get().spawn(serverLevel, BlockPos.containing(summonPos.getX(), summonPos.getY(), summonPos.getZ()), MobSpawnType.MOB_SUMMONED);
                    if (muscleLightingstoneCubeWing != null) {
                        muscleLightingstoneCubeWing.setTame(true);
                        muscleLightingstoneCubeWing.setOwnerUUID(caster.getUUID());
                        muscleLightingstoneCubeWing.setOrderedToSit(false);
                        muscleLightingstoneCubeWing.setNotPersistent(true);
                        muscleLightingstoneCubeWing.setMaxLifeTick(7200);
                        if (teams != null) {
                            serverLevel.getScoreboard().addPlayerToTeam(muscleLightingstoneCubeWing.getStringUUID(), teams);
                        }
                        if (caster instanceof Mob mob && mob.getTarget() != null) {
                            muscleLightingstoneCubeWing.setTarget(mob.getTarget());
                        }
                    }
                }
                if (!livingEntityControl.level().isClientSide) {
                    livingEntityControl.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 20 * skillEffectTime+40, skillEffectLevel - 1), caster);
                    livingEntityControl.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 20 * skillEffectTime+40, skillEffectLevel - 1), caster);
                    livingEntityControl.addEffect(new MobEffectInstance(MobEffects.HUNGER, 20 * skillEffectTime+40, skillEffectLevel - 1), caster);
                    livingEntityControl.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20 * skillEffectTime, skillEffectLevel), caster);
                }
            }
            if (!caster.isInvisible()) {
                serverLevel.sendParticles(TogesParticleTypes.LIGHTINGSTONE_EAST_BEAST_SOUND_SHOCKWAVE.get(), caster.getX(), caster.getY() + caster.getEyeHeight(), caster.getZ(), 0, 0, 0, 0, 0);
                }
        }
        return true;
    }
}
