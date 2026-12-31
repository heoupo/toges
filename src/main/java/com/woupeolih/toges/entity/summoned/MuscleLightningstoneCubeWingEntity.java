package com.woupeolih.toges.entity.summoned;

import com.woupeolih.toges.config.TogesConfig;
import com.woupeolih.toges.event.TogesBossEvent;
import com.woupeolih.toges.goal.OnlyRangedAttackGoal;
import com.woupeolih.toges.goal.TMeleeAttackGoal;
import com.woupeolih.toges.init.TogesSoundEvents;
import com.woupeolih.toges.util.AttackFind;
import com.woupeolih.toges.util.SkillUse;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MuscleLightningstoneCubeWingEntity extends MagicSummonedEntity implements RangedAttackMob {
    private static final EntityDataAccessor<Integer> SEE_TICK =
            SynchedEntityData.defineId(MuscleLightningstoneCubeWingEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ATTACK_TICK =
            SynchedEntityData.defineId(MuscleLightningstoneCubeWingEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ATTACK_USE = SynchedEntityData.defineId(MuscleLightningstoneCubeWingEntity.class, EntityDataSerializers.INT);
    public AnimationState idleAnimationState = new AnimationState();
    public AnimationState danceAnimationState = new AnimationState();
    public AnimationState dieAnimationState = new AnimationState();
    public AnimationState combatAnimationState = new AnimationState();
    public AnimationState attackAnimationState = new AnimationState();

    private final TogesBossEvent bossEvent = new TogesBossEvent(this, this.getUUID(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_6, false);

    public MuscleLightningstoneCubeWingEntity(EntityType<? extends MuscleLightningstoneCubeWingEntity> type, Level level) {
        super(type, level);
        this.getAttribute(Attributes.STEP_HEIGHT).setBaseValue(2.0f);
        this.xpReward = 50;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 180.0)
                .add(Attributes.ARMOR, 18.0)
                .add(Attributes.ARMOR_TOUGHNESS, 9.0)
                .add(Attributes.ATTACK_DAMAGE, 36.0)
                .add(Attributes.MOVEMENT_SPEED, 0.20)
                .add(Attributes.FOLLOW_RANGE, 35.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8);
    }
    @Override
    public SoundEvent getAmbientSound() {
        return TogesSoundEvents.MUSCLE_LIGHTNINGSTONE_CUBE_WING_AMBIENT;
    }
    @Override
    public SoundEvent getHurtSound(DamageSource damageSource) {
        return TogesSoundEvents.MUSCLE_LIGHTNINGSTONE_CUBE_WING_HURT;
    }
    @Override
    public SoundEvent getDeathSound() {
        return TogesSoundEvents.MUSCLE_LIGHTNINGSTONE_CUBE_WING_DIE;
    }
    @Override
    protected float getSoundVolume() {
        return 3.0f;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer serverPlayer) {
        super.startSeenByPlayer(serverPlayer);
        if (TogesConfig.EliteCanHasBossBar.contains(this.getEncodeId()))
            this.bossEvent.addPlayer(serverPlayer);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer serverPlayer) {
        super.stopSeenByPlayer(serverPlayer);
        if (TogesConfig.EliteCanHasBossBar.contains(this.getEncodeId()))
            this.bossEvent.removePlayer(serverPlayer);
    }

    @Override
    public void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (TogesConfig.EliteCanHasBossBar.contains(this.getEncodeId()))
            this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
    }
    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new OnlyRangedAttackGoal(this, 10, 24F, 8F){
            @Override
            public boolean canUse() {
                if (MuscleLightningstoneCubeWingEntity.this.getAttackTick() > 0){
                    return false;
                }
                return super.canUse();}
        });
        this.goalSelector.addGoal(2, new TMeleeAttackGoal(this, 1.2D, false,2,10){
            @Override
            public boolean canUse() {
                if (MuscleLightningstoneCubeWingEntity.this.getAttackTick() > 0){
                    return false;
                }
                return super.canUse();}
        });
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }
    //近战攻击判定
    @Override
    public boolean doHurtTarget(ServerLevel level, Entity entity) {
        if (!this.level().isClientSide()) {
            if (this.getAttackTick() > -5) {
                return false;
            }
            this.setAttackTick(50);
            this.setAnimTick(50);
            this.setAttackUse(1);
            this.setAnimationState("combat");

            LivingEntity target = this.getTarget();
            if (target!=null){
            this.getLookControl().setLookAt(target, 360.0f, 360.0f);
            this.lookAt(target, 360.0f, 360.0f);}
        }
        return true;
    }
    //远程攻击
    @Override
    public void performRangedAttack(LivingEntity livingEntity, float f) {
        if (this.getAttackTick() > -60) {
            return;
        }
        this.setAttackTick(23);
        this.setAnimTick(23);
        this.setAttackUse(2);
        this.setAnimationState("attack");
    }
    //实际造成的伤害类
    public boolean trueHurt(){
        float attackR=4f;
        float attackRS=attackR*attackR;
        float attackH=3f;
        double angleDeg=45f;
        List<LivingEntity> list = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(attackR, attackH, attackR));
        for (LivingEntity hurt : list) {
            double dx = hurt.getX() - this.getX();
            double dz = hurt.getZ() - this.getZ();
            double dy = hurt.getY() - this.getY();
            if (dx * dx + dz * dz > attackRS) continue;
            if (Math.abs(dy) > 1.0) continue;
            if (!isInFrontArc(hurt,angleDeg)) continue;
            if ((this.distanceToSqr(hurt)) > Double.MAX_VALUE) continue;
            if (AttackFind.FindCanNotAttack(this, hurt)) continue;
            AttackFind.attackBegin(this, hurt);
            AttackFind.attackAfter(this, hurt, 1f, 1.0f, false, 0f);
        }
        return true;
    }
    private boolean isInFrontArc(LivingEntity target, double totalAngleDeg) {
        if (this.getBoundingBox().inflate(0.8D).intersects(target.getBoundingBox())) {
            return true;
        }

        Vec3 look = this.calculateViewVector(0.0F, this.getYHeadRot());
        Vec3 lookFlat = new Vec3(look.x, 0.0D, look.z);

        Vec3 toTarget = target.getBoundingBox().getCenter().subtract(this.getBoundingBox().getCenter());
        Vec3 toTargetFlat = new Vec3(toTarget.x, 0.0D, toTarget.z);

        if (toTargetFlat.lengthSqr() < 1.0E-4D) {
            return true;
        }

        if (lookFlat.lengthSqr() < 1.0E-7D) {
            float yawRad = (float) Math.toRadians(this.getYHeadRot());
            lookFlat = new Vec3(-Math.sin(yawRad), 0.0D, Math.cos(yawRad));
        }

        double dot = lookFlat.normalize().dot(toTargetFlat.normalize());
        double halfAngleCos = Math.cos(Math.toRadians(totalAngleDeg * 0.5D));

        return dot >= halfAngleCos;
    }
    //攻击标签
    public void setAttackTick(int n) {
        this.getEntityData().set(ATTACK_TICK, n);
    }
    public int getAttackTick() {
        return this.getEntityData().get(ATTACK_TICK);
    }
    public void setAttackUse(int n) {
        this.getEntityData().set(ATTACK_USE, n);
    }
    public int getAttackUse() {
        return this.getEntityData().get(ATTACK_USE);
    }
    //闲置的看
    public void setSeeTick(int n) {
        this.getEntityData().set(SEE_TICK, n);
    }
    public int getSeeTick() {
        return this.getEntityData().get(SEE_TICK);
    }
    //动画
    public int getAnimationState(String animation) {
        if (Objects.equals(animation, "combat")) {
            return 1;
        }
        if (Objects.equals(animation, "attack")) {
            return 2;
        }
        if (Objects.equals(animation, "dance")) {
            return 3;
        }
        if (Objects.equals(animation, "die")) {
            return 4;
        }else {
            return 0;
        }
    }
    public List<AnimationState> getAllAnimations() {
        List<AnimationState> list = new ArrayList<>();
        list.add(this.idleAnimationState);
        list.add(this.danceAnimationState);
        list.add(this.combatAnimationState);
        list.add(this.attackAnimationState);
        list.add(this.dieAnimationState);
        return list;
    }
    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> entityDataAccessor) {
        if (ANIM_STATE.equals(entityDataAccessor)) {
            if (this.level().isClientSide()) {
                switch (this.entityData.get(ANIM_STATE)) {
                    case 0:
                        this.stopAllAnimation();
                        break;
                    case 1:
                        this.combatAnimationState.startIfStopped(this.tickCount);
                        this.stopMostAnimation(this.combatAnimationState);
                        break;
                    case 2:
                        this.attackAnimationState.startIfStopped(this.tickCount);
                        this.stopMostAnimation(this.attackAnimationState);
                        break;
                    case 3:
                        this.danceAnimationState.startIfStopped(this.tickCount);
                        this.stopMostAnimation(this.danceAnimationState);
                        break;
                    case 4:
                        this.dieAnimationState.startIfStopped(this.tickCount);
                        this.stopMostAnimation(this.dieAnimationState);
                        break;
                }
            }
        }
        super.onSyncedDataUpdated(entityDataAccessor);
    }

    public void aiStep() {
        super.aiStep();
        LivingEntity target=this.getTarget();
        if (this.isAlive()) {
            this.idleAnimationState.startIfStopped(this.tickCount);
            if (this.getAttackUse()==1&&this.getAttackTick()==19){
                this.trueHurt();
                this.playSound(TogesSoundEvents.MUSCLE_LIGHTNINGSTONE_CUBE_WING_SMASH, 3.0f, 1.0f);
            }
            if (this.getAttackUse()==2&&this.getAttackTick()==8){
                this.trueHurt();
                SkillUse.RollingEastLightningstoneMud(this, Objects.requireNonNullElse(target, this), 18, 3, 4, false);
            }
        }
        if (TogesConfig.EliteCanHasBossBar.contains(this.getEncodeId())) {
            this.bossEvent.update();
            if (TogesConfig.EliteBossBarOnlyCombat) {
                this.bossEvent.setVisible(this.getTarget() != null);
            }
        }
        if (this.onGround() && !this.isAggressive() && this.getRandom().nextInt(200) == 1 && this.getSeeTick() <= 0&&this.isAlive()&&this.getAttackTick()<0) {
            this.setSeeTick(50);
            this.setAnimTick(50);
            this.setAnimationState("dance");
        }
        if (!this.level().isClientSide()) {
            this.setSeeTick(Math.max(-1, this.getSeeTick() - 1));
            this.setAttackTick(Math.max(-60, this.getAttackTick() - 1));
        }
    }

    @Override
    public boolean isPushable() {
        return this.getAttackTick()<=0;
    }
    @Override
    public void setCustomName(@Nullable Component component) {
        super.setCustomName(component);
        this.bossEvent.setName(this.getDisplayName());
    }
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SEE_TICK, 0);
        builder.define(ATTACK_TICK, 0);
        builder.define(ATTACK_USE, 0);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("SeeTick", this.getSeeTick());
        output.putInt("AttackTick", this.getAttackTick());
        output.putInt("AttackUse", this.getAttackUse());
        if (this.hasCustomName()) {
            this.bossEvent.setName(this.getDisplayName());
        }
        this.bossEvent.setId(this.getUUID());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setSeeTick(input.getIntOr("SeeTick", 0));
        this.setAttackTick(input.getIntOr("AttackTick", 0));
        this.setAttackUse(input.getIntOr("AttackUse", 0));
    }
    @Override
    public void tickDeath() {
        if(deathTime <= 0){
            if (!this.level().isClientSide()) {
                this.setAnimTick(20);
                this.setAnimationState("die");
            }
        }
        ++this.deathTime;
        if (this.deathTime >= 20 && !this.level().isClientSide() && !this.isRemoved()) {
            this.level().broadcastEntityEvent(this, (byte)60);
            this.remove(RemovalReason.KILLED);
        }
    }

}
