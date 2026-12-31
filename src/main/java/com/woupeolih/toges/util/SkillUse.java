package com.woupeolih.toges.util;

import com.woupeolih.toges.entity.ArmoredSpiteEntity;
import com.woupeolih.toges.entity.ChuckleVanguardEntity;
import com.woupeolih.toges.entity.summoned.*;
import com.woupeolih.toges.entity.projectile.*;
import com.woupeolih.toges.init.TogesEntityType;
import com.woupeolih.toges.init.TogesMobEffects;
import com.woupeolih.toges.init.TogesParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;

import java.util.List;

public class SkillUse {
    //无敌宇宙死灵法师射弹
    public static boolean TogeNecromancerBullet(LivingEntity caster,double spellDamage,boolean isPlayer,LivingEntity target){
        if (caster.level() instanceof ServerLevel serverLevel) {
        double d0 = caster.getX();
        double d1 = caster.getEyeY() - 0.25f;
        double d2 = caster.getZ();
            if (caster instanceof Mob casterMob &&!isPlayer && target != null) {
                casterMob.getLookControl().setLookAt(target, 360.0f, 360.0f);
                casterMob.lookAt(target, 360.0f, 360.0f);
            }
            if (caster.getRandom().nextFloat() > 0.85f) {
                for (int i = 0; i < 3; ++i) {
                    TogeNecromancerBulletEntity witherskull = new TogeNecromancerBulletEntity(spellDamage, serverLevel, caster, caster.getLookAngle().x, caster.getLookAngle().y, caster.getLookAngle().z);
                    witherskull.setPosRaw(d0, d1, d2);
                    witherskull.shootFromRotation(caster, caster.getXRot(), (caster.getYRot() - 15 + i * 15f), 0f, 1f, 0);
                    witherskull.setOwner(caster);
                    if (i==1&&target != null && target != caster) {
                        witherskull.setTarget(target);
                    }
                    caster.level().addFreshEntity(witherskull);
                }
            }
            else {
                TogeNecromancerBulletEntity witherskull = new TogeNecromancerBulletEntity(spellDamage, serverLevel, caster, caster.getLookAngle().x, caster.getLookAngle().y, caster.getLookAngle().z);
                witherskull.setPosRaw(d0, d1, d2);
                witherskull.shootFromRotation(caster, caster.getXRot(), caster.getYRot(), 0f, 1f, 0);
                witherskull.setOwner(caster);
                if (target != null && target != caster) {
                    witherskull.setTarget(target);
                }
                caster.level().addFreshEntity(witherskull);
            }
        }
        return true;
    }
    //无敌宇宙死灵法师召唤
    public static boolean TogeNecromancerSummon(LivingEntity caster,int count) {
        if (caster.level() instanceof ServerLevel serverLevel) {
            PlayerTeam teams = (PlayerTeam) caster.getTeam();
            for (int i = 0; i < count; ++i) {
                BlockPos summonPos = Main.findSpawnPositionNearFillOnBlock(caster, 6);
                switch (i % 4) {
                    case 0: {
                        TemperedChuckleVanguardEntity entity =
                                TogesEntityType.TEMPERED_CHUCKLE_VANGUARD.get()
                                        .spawn(serverLevel, summonPos, EntitySpawnReason.MOB_SUMMONED);
                        if (entity != null) {
                            entity.setTame(true);
                            entity.setOwnerUUID(caster.getUUID());
                            entity.setOrderedToSit(false);
                            entity.setNotPersistent(true);
                            entity.setMaxLifeTick(18000);

                            serverLevel.sendParticles(
                                    TogesParticleTypes.TOGE_SUMMON.get(),
                                    entity.getX(), entity.getY(), entity.getZ(),
                                    0, 0, 0, 0, 0
                            );

                            if (teams != null) {
                                serverLevel.getScoreboard().addPlayerToTeam(entity.getStringUUID(), teams);
                            }

                            if (caster instanceof Mob mob && mob.getTarget() != null) {
                                entity.setTarget(mob.getTarget());
                            }
                        }
                        break;
                    }
                    case 1: {
                        TemperedArmoredSpiteEntity entity =
                                TogesEntityType.TEMPERED_ARMORED_SPITE.get()
                                        .spawn(serverLevel, summonPos, EntitySpawnReason.MOB_SUMMONED);
                        if (entity != null) {
                            entity.setTame(true);
                            entity.setOwnerUUID(caster.getUUID());
                            entity.setOrderedToSit(false);
                            entity.setNotPersistent(true);
                            entity.setMaxLifeTick(18000);
                            serverLevel.sendParticles(
                                    TogesParticleTypes.TOGE_SUMMON.get(),
                                    entity.getX(), entity.getY(), entity.getZ(),
                                    0, 0, 0, 0, 0
                            );
                            if (teams != null) {
                                serverLevel.getScoreboard().addPlayerToTeam(entity.getStringUUID(), teams);
                            }
                            if (caster instanceof Mob mob && mob.getTarget() != null) {
                                entity.setTarget(mob.getTarget());
                            }
                        }
                        break;
                    }
                    case 2: {
                        TemperedChuckleskullEntity entity =
                                TogesEntityType.TEMPERED_CHUCKLESKULL.get()
                                        .spawn(serverLevel, summonPos, EntitySpawnReason.MOB_SUMMONED);
                        if (entity != null) {
                            entity.setTame(true);
                            entity.setOwnerUUID(caster.getUUID());
                            entity.setOrderedToSit(false);
                            entity.setNotPersistent(true);
                            entity.setMaxLifeTick(18000);
                            serverLevel.sendParticles(
                                    TogesParticleTypes.TOGE_SUMMON.get(),
                                    entity.getX(), entity.getY(), entity.getZ(),
                                    0, 0, 0, 0, 0
                            );
                            if (teams != null) {
                                serverLevel.getScoreboard().addPlayerToTeam(entity.getStringUUID(), teams);
                            }
                            if (caster instanceof Mob mob && mob.getTarget() != null) {
                                entity.setTarget(mob.getTarget());
                            }
                        }
                        break;
                    }
                    case 3: {
                        TemperedRotspiteEntity entity =
                                TogesEntityType.TEMPERED_ROTSPITE.get()
                                        .spawn(serverLevel, summonPos, EntitySpawnReason.MOB_SUMMONED);
                        if (entity != null) {
                            entity.setTame(true);
                            entity.setOwnerUUID(caster.getUUID());
                            entity.setOrderedToSit(false);
                            entity.setNotPersistent(true);
                            entity.setMaxLifeTick(18000);

                            serverLevel.sendParticles(
                                    TogesParticleTypes.TOGE_SUMMON.get(),
                                    entity.getX(), entity.getY(), entity.getZ(),
                                    0, 0, 0, 0, 0
                            );

                            if (teams != null) {
                                serverLevel.getScoreboard().addPlayerToTeam(entity.getStringUUID(), teams);
                            }

                            if (caster instanceof Mob mob && mob.getTarget() != null) {
                                entity.setTarget(mob.getTarget());
                            }
                        }
                        break;
                    }
                }
            }
            serverLevel.gameEvent(GameEvent.ENTITY_PLACE, new BlockPos((int) caster.getX(), (int) caster.getY(), (int) caster.getZ()), GameEvent.Context.of(caster));
        }
        return true;
    }
    //雷石双电环
    public static boolean LightningstoneTwoElectricityRing(LivingEntity caster, double spellDamage, int count) {
        if (caster.level() instanceof ServerLevel serverLevel) {
            LightningstoneElectricityRingEntity spell;
            LightningstoneElectricityRingEntity exspell;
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
                spell = new LightningstoneElectricityRingEntity(spellDamage, serverLevel, caster, 0, 0, 0);
                spell.setPos(cx, cy, cz);
                spell.setOwner(caster);
                serverLevel.addFreshEntity(spell);
                exspell = new LightningstoneElectricityRingEntity(spellDamage, serverLevel, caster, 0, 0, 0);
                exspell.setPos(Excx, cy, Excz);
                exspell.setOwner(caster);
                serverLevel.addFreshEntity(exspell);
            }
        }
        return true;
    }
    //滚东雷石
    public static boolean RollingEastLightningstone(LivingEntity caster, Entity target, double spellDamage, int count, float distance, boolean isPlayer) {
        if (caster.level() instanceof ServerLevel serverLevel) {
            RollingEastLightningstoneEntity rollingEastLightningstone;
            for (int i = 0; i < count; ++i) {
                if (!isPlayer && target != caster && caster instanceof Mob mob && target != null) {
                    mob.getLookControl().setLookAt(target, 360.0f, 360.0f);
                    mob.lookAt(target, 360.0f, 360.0f);
                }
                rollingEastLightningstone = new RollingEastLightningstoneEntity(spellDamage,serverLevel,caster);
                rollingEastLightningstone.shootFromRotation(caster, caster.getXRot(), (caster.getYRot() - ((count - 1) * distance) / 2 + i * distance), 0.0f, 1, 5);
                rollingEastLightningstone.setOwner(caster);
                serverLevel.addFreshEntity(rollingEastLightningstone);
            }
        }
        return true;
    }
    //滚东雷石泥
    public static boolean RollingEastLightningstoneMud(LivingEntity caster, Entity target, int spellLevelDamage, float spellLevelSpeed, float spellLevelAccuracy, boolean isPlayer) {
        if (caster.level() instanceof ServerLevel serverLevel) {
            RollingEastLightningstoneMudEntity rollingEastLightningstoneMud;
            if (!isPlayer && target != caster && caster instanceof Mob mob && target != null) {
                mob.getLookControl().setLookAt(target, 360.0f, 360.0f);
                mob.lookAt(target, 360.0f, 360.0f);
            }
            rollingEastLightningstoneMud = new RollingEastLightningstoneMudEntity(spellLevelDamage, serverLevel, caster);
            rollingEastLightningstoneMud.shootFromRotation(caster, caster.getXRot(), caster.getYRot(), 0.0f, spellLevelSpeed, spellLevelAccuracy);
            rollingEastLightningstoneMud.setOwner(caster);
            serverLevel.addFreshEntity(rollingEastLightningstoneMud);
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
                    MuscleLightningstoneCubeWingEntity muscleLightningstoneCubeWing = TogesEntityType.MUSCLE_LIGHTNINGSTONE_CUBE_WING.get().spawn(serverLevel, BlockPos.containing(summonPos.getX(), summonPos.getY(), summonPos.getZ()), EntitySpawnReason.MOB_SUMMONED);
                    if (muscleLightningstoneCubeWing != null) {
                        muscleLightningstoneCubeWing.setTame(true);
                        muscleLightningstoneCubeWing.setOwnerUUID(caster.getUUID());
                        muscleLightningstoneCubeWing.setOrderedToSit(false);
                        muscleLightningstoneCubeWing.setNotPersistent(true);
                        muscleLightningstoneCubeWing.setMaxLifeTick(7200);
                        serverLevel.sendParticles(TogesParticleTypes.LIGHTNINGSTONE_SUMMON.get(), muscleLightningstoneCubeWing.getX(), muscleLightningstoneCubeWing.getY(), muscleLightningstoneCubeWing.getZ(), 0, 0, 0, 0, 0);
                        if (teams != null) {
                            serverLevel.getScoreboard().addPlayerToTeam(muscleLightningstoneCubeWing.getStringUUID(), teams);
                        }
                        if (caster instanceof Mob mob && mob.getTarget() != null) {
                            muscleLightningstoneCubeWing.setTarget(mob.getTarget());
                        }
                    }
                }
                if (!livingEntityControl.level().isClientSide()) {
                    livingEntityControl.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 20 * skillEffectTime+40, skillEffectLevel - 1), caster);
                    livingEntityControl.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 20 * skillEffectTime+40, skillEffectLevel - 1), caster);
                    livingEntityControl.addEffect(new MobEffectInstance(MobEffects.HUNGER, 20 * skillEffectTime+40, skillEffectLevel - 1), caster);
                    livingEntityControl.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 20 * skillEffectTime, skillEffectLevel), caster);
                }
            }
            if (!caster.level().isClientSide()) {
                caster.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 12, 3), caster);
                caster.addEffect(new MobEffectInstance(TogesMobEffects.LIGHTNINGSTONE_BEAST_CHARGE, 180 * skillEffectTime, skillEffectLevel - 1), caster);
            }
            if (!caster.isInvisible()) {
                serverLevel.sendParticles(TogesParticleTypes.LIGHTNINGSTONE_EAST_BEAST_SOUND_SHOCKWAVE.get(), caster.getX(), caster.getY() + caster.getEyeHeight(), caster.getZ(), 0, 0, 0, 0, 0);
                }
        }
        return true;
    }
    //四向发射器生产
    public static boolean ProduceFourWayDispenser(LivingEntity caster, int count, int summonDistance) {
        if (caster.level() instanceof ServerLevel serverLevel) {
            PlayerTeam teams = (PlayerTeam) caster.getTeam();
            for (int i = 0; i < count; ++i) {
                BlockPos summonPos = Main.findSpawnPositionNearFillOnBlock(caster, summonDistance);
                LightningstoneEastWestSouthNorthDispenserEntity dis = TogesEntityType.LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER.get().spawn(serverLevel, BlockPos.containing(summonPos.getX(), summonPos.getY(), summonPos.getZ()), EntitySpawnReason.MOB_SUMMONED);

                if (dis != null) {
                    dis.setTame(true);
                    dis.setOwnerUUID(caster.getUUID());
                    dis.setOwnerId(caster.getId());
                    dis.setAnimTick(25);
                    dis.setAnimationState("start");
                    dis.setOrderedToSit(false);
                    serverLevel.sendParticles(TogesParticleTypes.LIGHTNINGSTONE_SUMMON.get(), dis.getX(), dis.getY(), dis.getZ(), 0, 0, 0, 0, 0);
                    if (teams != null) {
                        serverLevel.getScoreboard().addPlayerToTeam(dis.getStringUUID(), teams);
                    }
                    if (caster instanceof Mob mob && mob.getTarget() != null) {
                        dis.setTarget(mob.getTarget());
                    }
                }
            }
        }
        return true;
    }
    //雷石地雷
    public static boolean LightningstoneMines(LivingEntity caster, LivingEntity target, int count, int summonDistance, int summonDistanceTarget, double spellDamage) {
        if (caster.level() instanceof ServerLevel serverLevel) {
            if (target == null) {
                return false;
            }
            for (int i = 0; i < count / 2; ++i) {
                //自身位置
                BlockPos summonPos = Main.findSpawnPositionNearFillOnBlock(caster, summonDistance);
                LightningstoneMineEntity trap = TogesEntityType.LIGHTNINGSTONE_MINE.get()
                        .spawn(serverLevel, summonPos, EntitySpawnReason.MOB_SUMMONED);
                if (trap != null) {
                    trap.setPos(summonPos.getX() + 0.5D, summonPos.getY() - 0.49D, summonPos.getZ() + 0.5D);
                    trap.spellDamage = spellDamage;
                    trap.setOwner(caster);
                    trap.setNoGravity(true);
                }

                //目标位置
                BlockPos summonPosTarget = Main.findSpawnPositionNearFillOnBlock(target, summonDistanceTarget);
                LightningstoneMineEntity trapTarget = TogesEntityType.LIGHTNINGSTONE_MINE.get()
                        .spawn(serverLevel, summonPosTarget, EntitySpawnReason.MOB_SUMMONED);
                if (trapTarget != null) {
                    trapTarget.setPos(summonPosTarget.getX() + 0.5D, summonPosTarget.getY() - 0.49D, summonPosTarget.getZ() + 0.5D);
                    trapTarget.spellDamage = spellDamage;
                    trapTarget.setOwner(caster);
                    trapTarget.setNoGravity(true);
                }
            }
        }
        return true;
    }
    //雷石光束
    public static boolean LightningstoneBeam(LivingEntity caster, double spellDamage) {
        if (caster.level() instanceof ServerLevel serverLevel) {
            LightningstoneBeamEntity baseBeamEntity = new LightningstoneBeamEntity(spellDamage, serverLevel);

            Vec3 eye = caster.getEyePosition();
            baseBeamEntity.setPos(eye.x, eye.y - baseBeamEntity.getBbHeight() / 2.0, eye.z);
            baseBeamEntity.setLightLockX((float) eye.x);
            baseBeamEntity.setLightLockY((float) eye.y);
            baseBeamEntity.setLightLockZ((float) eye.z);
            baseBeamEntity.setOwner(caster);
            serverLevel.addFreshEntity(baseBeamEntity);
        }
        return true;
    }
    //四向雷石暴球
    public static boolean FourWayLightningstoneThunderBall(LivingEntity caster, double spellDamage, float spellLevelSpeed) {
        if (caster.level() instanceof ServerLevel serverLevel) {
            float[] yaws = {270F, 0F, 90F, 180F};
            for (int i = 0; i < 4; ++i) {
                float yaw = yaws[i];
                double yawRad = Math.toRadians(yaw);
                double dx = -Math.sin(yawRad);
                double dy = 0.0D;
                double dz = Math.cos(yawRad);
                LightningstoneThunderBallEntity bullet = new LightningstoneThunderBallEntity(spellDamage, serverLevel, caster, dx, dy, dz);
                bullet.setOwner(caster);
                bullet.shootFromRotation(caster, 0.0F, yaw, 0.0F, spellLevelSpeed, 0.0F);
                serverLevel.addFreshEntity(bullet);
            }
        }
        return true;
    }
}
