package com.woupeolih.toges.entity.boss;

import com.woupeolih.toges.client.sound.BossMusicPlayer;
import com.woupeolih.toges.config.TogesConfig;
import com.woupeolih.toges.entity.summoned.MagicSummonedEntity;
import com.woupeolih.toges.entity.boss.in.IBossEntity;
import com.woupeolih.toges.entity.boss.in.IScreenShakeEntity;
import com.woupeolih.toges.event.BossBarEvent;
import com.woupeolih.toges.event.TogesBossEvent;
import com.woupeolih.toges.goal.GiantBeastMeleeAttackGoal;
import com.woupeolih.toges.goal.LightningstoneEastSleepLockGoal;
import com.woupeolih.toges.init.TogesParticleTypes;
import com.woupeolih.toges.init.TogesSoundEvents;
import com.woupeolih.toges.util.AttackFind;
import com.woupeolih.toges.util.SkillUse;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.event.EventHooks;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class LightningstoneEastBeastEntity extends MagicSummonedEntity implements IScreenShakeEntity , IBossEntity {
    private static final EntityDataAccessor<Integer> DATA_SHAKE_TRIGGER =
            SynchedEntityData.defineId(LightningstoneEastBeastEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ATTACK_TICK =
            SynchedEntityData.defineId(LightningstoneEastBeastEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ATTACK_USE =
            SynchedEntityData.defineId(LightningstoneEastBeastEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TO_SLEEP_COOLDOWN = SynchedEntityData.defineId(LightningstoneEastBeastEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Boolean> IS_SLEEPING = SynchedEntityData.defineId(LightningstoneEastBeastEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Integer> WAKE_TICK = SynchedEntityData.defineId(LightningstoneEastBeastEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SKILL_COOLDOWN = SynchedEntityData.defineId(LightningstoneEastBeastEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> RUSH_SKILL_COOLDOWN = SynchedEntityData.defineId(LightningstoneEastBeastEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ROAR_SKILL_COOLDOWN = SynchedEntityData.defineId(LightningstoneEastBeastEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SUMMON_SKILL_COOLDOWN = SynchedEntityData.defineId(LightningstoneEastBeastEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MOVE_ABOUT = SynchedEntityData.defineId(LightningstoneEastBeastEntity.class, EntityDataSerializers.INT);
    private final TogesBossEvent bossEvent = new TogesBossEvent(this, this.getUUID(), BossEvent.BossBarColor.BLUE, false);
    public LightningstoneEastBeastEntity(EntityType<? extends LightningstoneEastBeastEntity> entityType, Level level) {
        super(entityType, level);
        this.getAttribute(Attributes.STEP_HEIGHT).setBaseValue(2.61);
        xpReward = 300;
        this.setDropChance(EquipmentSlot.HEAD, 0.25f);
        this.setCanPickUpLoot(true);
        if (TogesConfig.BossBaseAttributeCanUseConfig) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(TogesConfig.LightningstoneEastBeastMaxHealth);
            this.setHealth(this.getMaxHealth());
            this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(TogesConfig.LightningstoneEastBeastMeleeDamage);
            this.getAttribute(Attributes.ARMOR).setBaseValue(TogesConfig.LightningstoneEastBeastArmor);
            this.getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(TogesConfig.LightningstoneEastBeastArmorToughness);
            this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(TogesConfig.LightningstoneEastBeastMovementSpeed);
            this.getAttribute(Attributes.ATTACK_KNOCKBACK).setBaseValue(TogesConfig.LightningstoneEastBeastAttackKnockback);
            this.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(TogesConfig.LightningstoneEastBeastKnockbackResistance);
        }
        if (level.isClientSide()) {
            BossBarEvent.BOSSES.add(this);
        }
    }
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState asleepAnimationState = new AnimationState();
    public AnimationState wakeUpAnimationState = new AnimationState();
    public final AnimationState combatAnimationState = new AnimationState();
    public AnimationState speedCombatAnimationState = new AnimationState();
    public AnimationState summonAnimationState = new AnimationState();
    public AnimationState roarStartAnimationState = new AnimationState();
    public AnimationState shootAnimationState = new AnimationState();
    public AnimationState rushAnimationState = new AnimationState();
    public AnimationState dieAnimationState = new AnimationState();

    public static AttributeSupplier.Builder createAttributes() {
        AttributeSupplier.Builder builder = Mob.createMobAttributes();
        builder = builder.add(Attributes.MAX_HEALTH, 799.0);
        builder = builder.add(Attributes.ATTACK_DAMAGE, 32.5);
        builder = builder.add(Attributes.ARMOR, 15.6);
        builder = builder.add(Attributes.ARMOR_TOUGHNESS, 4.3);
        builder = builder.add(Attributes.MOVEMENT_SPEED, 0.26);
        builder = builder.add(Attributes.ATTACK_KNOCKBACK, 2.0);
        builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 1f);
        builder = builder.add(Attributes.FOLLOW_RANGE, 64);
        return builder;
    }
    //百分比
    public boolean ThasPercentageDamage() {
        return TogesConfig.BossHasPercentageDamage.contains(this.getEncodeId());
    }
    public float TPercentageDamage(DamageSource damageSource) {
        return (float) TogesConfig.LightningstoneEastBeastAttackPercentage;
    }
    //限伤
    public boolean ThasDamageCap() {
        return TogesConfig.BossHasDamageCap.contains(this.getEncodeId());
    }
    public float TDamageCap(DamageSource damageSource, Entity entity) {
        return (float) TogesConfig.LightningstoneEastBeastDamageCap;
    }
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource damagesource, float amount) {
        if (this.isInvulnerableTo(level, damagesource)) {
            return super.hurtServer(level, damagesource, amount);
        }
        //叫醒
        if (this.IsSleeping()){
            this.setSleeping(false);
            this.setWakeTick(20);
            this.setAnimTick(20);
            this.setToSleepCooldown(3000);
            this.setAnimationState("wake_up");
            amount *= 2;
        }
        return super.hurtServer(level, damagesource, amount);
    }
    //造成伤害效果
    @Override
    public boolean doHurtTarget(ServerLevel level, Entity entity) {
        int attackRandom = this.getRandom().nextInt(100);
        if (!this.level().isClientSide()) {
            if (this.getAttackTick()>-10||this.getWakeTick()>0){
                return false;
            }
            if (attackRandom<=71) {
            this.setAttackUse(1);
            this.setAttackTick(30);
            this.setAnimTick(30);
            this.setAnimationState("combat");}
            else {
                this.setAttackUse(2);
                this.setAttackTick(20);
                this.setAnimTick(20);
                this.setAnimationState("speed_combat");}
        }
        return true;
    }
    @Override
    public SoundEvent getHurtSound(DamageSource damageSource) {
        return TogesSoundEvents.LIGHTNINGSTONE_EAST_BEAST_HURT;
    }
    @Override
    public SoundEvent getDeathSound() {
        return TogesSoundEvents.LIGHTNINGSTONE_EAST_BEAST_DIE;
    }
    @Override
    protected float getSoundVolume() {
        return 5.0f;
    }
    public SoundEvent getTBossMusic() {
        return TogesSoundEvents.LIGHTNINGSTONE_EAST_BEAST_MUSIC;
    }
    public AABB getAttackBoundingBox() {
        Entity entity = this.getVehicle();
        AABB aabb;
        if (entity != null) {
            AABB aabb1 = entity.getBoundingBox();
            AABB aabb2 = this.getBoundingBox();
            aabb = new AABB(Math.min(aabb2.minX, aabb1.minX), aabb2.minY, Math.min(aabb2.minZ, aabb1.minZ), Math.max(aabb2.maxX, aabb1.maxX), aabb2.maxY, Math.max(aabb2.maxZ, aabb1.maxZ));
        } else {
            aabb = this.getBoundingBox();
        }
        AABB aabb1 = aabb.inflate(Math.sqrt((double)2.04F) - (double)0.6F, (double)0.0F, Math.sqrt((double)2.04F) - (double)0.6F);
        return aabb1.inflate((double)0.0F, (double)0.0F, (double)0.0F);
    }
    @Override
    public void handleEntityEvent(byte by) {
        if (by == 67) {
            BossMusicPlayer.playBossMusic(this);
        }
        else if (by == 68) {
            BossMusicPlayer.stopBossMusic(this);
        }
        else {
            super.handleEntityEvent(by);
        }
    }
    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && getTBossMusic() != null) {
            if (!isSilent() && this.isAlive() && this.TIsInCombat()) {
                this.level().broadcastEntityEvent(this, (byte)67);
            }
            else {
                this.level().broadcastEntityEvent(this, (byte)68);
            }
        }
    }
    //震地波判定
    private boolean isInHorizontalCircle(Entity target, double cx, double cz, double radius) {
        double dx = target.getX() - cx;
        double dz = target.getZ() - cz;
        return dx * dx + dz * dz <= radius * radius;
    }
    public boolean exHurt(){
        float damageMulti = 1.0f;
        float Knockback = 2.0f;;
        double radius = 6.0;          // 半径
        float angleDeg = 0.0F;        // 相对水平朝向的偏转角度（正=右，左=右）
        double distance = 4.5;        // 沿偏转方向前进的格数
        double yCenterOffset = 0.0;   // 垂直中心相对脚部
        double halfHeight = 2.5;      // 垂直半高

        if (!this.isSilent()) {
            this.playSound(TogesSoundEvents.LIGHTNINGSTONE_EAST_BEAST_DANG, 5.0f, 1.0f);
            this.requestShake();
        }
        float yRotRad = (this.getYRot() + 90.0F + angleDeg) * ((float)Math.PI / 180F);

        double cx = this.getX() + (double) Mth.cos(yRotRad) * distance;
        double cz = this.getZ() + (double)Mth.sin(yRotRad) * distance;
        double cy = this.getY() + yCenterOffset;
        if (this.level() instanceof ServerLevel serverLevel){
            serverLevel.sendParticles(TogesParticleTypes.LIGHTNINGSTONE_EAST_BEAST_SHOCKWAVE.get(), cx, cy + 0.1f, cz, 0, 0, 0, 0, 0);
            serverLevel.sendParticles(TogesParticleTypes.LIGHTNINGSTONE_EAST_BEAST_SHOCKWAVE_OUT.get(), cx, cy + 0.1f, cz, 0, 0, 0, 0, 0);
        }
        AABB area = new AABB(
                cx - radius, cy - halfHeight, cz - radius,
                cx + radius, cy + halfHeight, cz + radius
        );

        List<LivingEntity> list = level().getEntitiesOfClass(
                LivingEntity.class,
                area,
                e -> e != this && e.isAlive()
        );

        for (LivingEntity e : list) {
            if (!isInHorizontalCircle(e, cx, cz, radius)) continue;
            if (AttackFind.FindCanNotAttack(this, e)) continue;
            AttackFind.attackBegin(this, e);
            AttackFind.attackAfter(this, e, damageMulti, 1.0f, false, 0f);
            //击飞
            double dx = e.getX() - this.getX();
            double dz = e.getZ() - this.getZ();
            double dy = e.getY() - this.getY();
            e.setDeltaMovement(e.getDeltaMovement().add(
                    dx * Knockback,
                    dy * Knockback,
                    dz * Knockback
            ));
        }
        return true;
    }
    public boolean RushAttack() {
        if (!this.level().isClientSide()) {
            this.setXRot(this.rushFindXRot);
            this.setYRot(this.rushFindYRot);
            this.setYBodyRot(this.rushFindYRot);
            this.setYHeadRot(this.rushFindYRot);
        }
        float f = this.getYRot();
        float f2 = this.getXRot();
        float f3 = -Mth.sin(f * 0.017453292f) * Mth.cos(f2 * 0.017453292f);
        float f4 = -Mth.sin(f2 * 0.017453292f);
        float f5 = Mth.cos(f * 0.017453292f) * Mth.cos(f2 * 0.017453292f);
        float f6 = Mth.sqrt(f3 * f3 + f4 * f4 + f5 * f5);
        float f7 = 0.3f;
        float f8 = f4 *= f7 / f6 * 2;
        if (!this.onGround()) {
            f8 = 0;
        }
        this.push(f3 *= f7 / f6 * 2, f8, f5 *= f7 / f6 * 2);
        if (this.level() instanceof ServerLevel serverLevel) {
            for (int i = 0; i < 6; ++i) {
                if (!(this.getBlockStateOn().getBlock() instanceof AirBlock)) {
                    serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, this.getBlockStateOn()), this.getRandomX(1f), this.getY(0.1f), this.getRandomZ(1f), 0, 0, 0.0, 0, 0.0);
                }
            }
        }
        //攻击
        if (this.getAttackTick() % 5 == 0) {
            List<LivingEntity> list = this.level().getEntitiesOfClass(LivingEntity.class, this.getAttackBoundingBox().inflate(0.5));
            for (LivingEntity attack : list) {
                if (AttackFind.FindCanNotAttack(this, attack)) continue;
                if (!this.hasLineOfSight(attack)) continue;
                AttackFind.attackBegin(this, attack);
                AttackFind.attackAfter(this, attack, 0.5f, 2.0f, false, 0f);
            }
            this.requestShake();
        }
        return true;
    }
    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0,new LightningstoneEastSleepLockGoal(this));
        this.goalSelector.addGoal(1, new GiantBeastMeleeAttackGoal(this, 1.0, true, 3, 10) {
            @Override
            public boolean canUse() {
                if (LightningstoneEastBeastEntity.this.getAttackTick() > 0) {
                    return false;
                }
                return super.canUse();
            }

            @Override
            public void tick() {
                if (LightningstoneEastBeastEntity.this.getAttackTick() > 0) {
                    return;
                }
                super.tick();
            }
        });
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers(new Class[0]));
        this.goalSelector.addGoal(2, new RandomStrollGoal(this, 0.9){
            @Override
            public boolean canUse() {
                if (LightningstoneEastBeastEntity.this.getAttackTick() > 0){
                    return false;
                }
                return super.canUse();}
        });
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Enderman.class, false));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this){
            @Override
            public boolean canUse() {
                if (LightningstoneEastBeastEntity.this.getAttackTick() > 0){
                    return false;
                }
                return super.canUse();}
        });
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
    //睡觉标签
    public void setWakeTick(int n) {
        this.getEntityData().set(WAKE_TICK, n);
    }
    public int getWakeTick() {
        return this.getEntityData().get(WAKE_TICK);
    }
    public void setToSleepCooldown(int n) {
        this.getEntityData().set(TO_SLEEP_COOLDOWN, n);
    }
    public int getToSleepCooldown() {
        return this.getEntityData().get(TO_SLEEP_COOLDOWN);
    }
    public void setSleeping(boolean n) {
        this.getEntityData().set(IS_SLEEPING, n);
    }
    public boolean IsSleeping() {
        return this.getEntityData().get(IS_SLEEPING);
    }
    //技能标签
    public void setSkillCooldown(int n) {
        this.getEntityData().set(SKILL_COOLDOWN, n);
    }
    public int getSkillCooldown() {
        return this.getEntityData().get(SKILL_COOLDOWN);
    }
    public void setRoarSkillCooldown(int n) {
        this.getEntityData().set(ROAR_SKILL_COOLDOWN, n);
    }
    public int getRoarSkillCooldown() {
        return this.getEntityData().get(ROAR_SKILL_COOLDOWN);
    }
    public void setRushSkillCooldown(int n) {
        this.getEntityData().set(RUSH_SKILL_COOLDOWN, n);
    }
    public int getRushSkillCooldown() {
        return this.getEntityData().get(RUSH_SKILL_COOLDOWN);
    }
    public void setSummonSkillCooldown(int n) {
        this.getEntityData().set(SUMMON_SKILL_COOLDOWN, n);
    }
    public int getSummonSkillCooldown() {
        return this.getEntityData().get(SUMMON_SKILL_COOLDOWN);
    }
    //冲刺
    public void setMoveAbout(int n){
        this.getEntityData().set(MOVE_ABOUT, n);
    }
    public int getMoveAbout(){
        return this.getEntityData().get(MOVE_ABOUT);
    }
    public float rushFindXRot;
    public float rushFindYRot;
    //破坏方块
    private double blockDestroyTick;
    //动画
    public int getAnimationState(String animation) {
        if (Objects.equals(animation, "wake_up")) {
            return 1;
        }
        if (Objects.equals(animation, "combat")) {
            return 2;
        }
        if (Objects.equals(animation, "speed_combat")) {
            return 3;
        }
        if (Objects.equals(animation, "summon")) {
            return 4;
        }
        if (Objects.equals(animation, "roar")) {
            return 5;
        }
        if (Objects.equals(animation, "shoot")) {
            return 6;
        }
        if (Objects.equals(animation, "rush")) {
            return 7;
        }
        if (Objects.equals(animation, "die")) {
            return 8;
        }else {
            return 0;
        }
    }

    public List<AnimationState> getAllAnimations() {
        List<AnimationState> list = new ArrayList<>();
        list.add(this.idleAnimationState);
        list.add(this.asleepAnimationState);
        list.add(this.wakeUpAnimationState);
        list.add(this.combatAnimationState);
        list.add(this.speedCombatAnimationState);
        list.add(this.summonAnimationState);
        list.add(this.roarStartAnimationState);
        list.add(this.shootAnimationState);
        list.add(this.rushAnimationState);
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
                        this.wakeUpAnimationState.startIfStopped(this.tickCount);
                        this.stopMostAnimation(this.wakeUpAnimationState);
                        break;
                    case 2:
                        this.combatAnimationState.startIfStopped(this.tickCount);
                        this.stopMostAnimation(this.combatAnimationState);
                        break;
                    case 3:
                        this.speedCombatAnimationState.startIfStopped(this.tickCount);
                        this.stopMostAnimation(this.speedCombatAnimationState);
                        break;
                    case 4:
                        this.summonAnimationState.startIfStopped(this.tickCount);
                        this.stopMostAnimation(this.summonAnimationState);
                        break;
                    case 5:
                        this.roarStartAnimationState.startIfStopped(this.tickCount);
                        this.stopMostAnimation(this.roarStartAnimationState);
                        break;
                    case 6:
                        this.shootAnimationState.startIfStopped(this.tickCount);
                        this.stopMostAnimation(this.shootAnimationState);
                        break;
                    case 7:
                        this.rushAnimationState.startIfStopped(this.tickCount);
                        this.stopMostAnimation(this.rushAnimationState);
                        break;
                    case 8:
                        this.dieAnimationState.startIfStopped(this.tickCount);
                        this.stopMostAnimation(this.dieAnimationState);
                        break;
                }
            }
        }
        super.onSyncedDataUpdated(entityDataAccessor);
    }

    //攻击降速
    @Override
    public void travel(Vec3 dir) {
        super.travel(dir);
        if (this.getAttackTick() > 0&&this.getAttackUse()!=5) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.005d, 1d, 0.005d));
            this.getNavigation().stop();
        }
    }
    //ai刻
    @Override
    public void aiStep() {
        super.aiStep();
        this.bossEvent.update();
        if (!this.level().isClientSide()) {
            boolean shouldShow = !this.IsSleeping();
            if (this.bossEvent.isVisible() != shouldShow) {
                this.bossEvent.setVisible(shouldShow);
            }
        }
        LivingEntity target=this.getTarget();
        if(target!=null&&this.IsSleeping()){
            this.setSleeping(false);
            this.setWakeTick(20);
            this.setAnimTick(20);
            this.setToSleepCooldown(3000);
            this.setAnimationState("wake_up");
        }
        // Melee windups must keep getYRot() on the target too. The look/body controls can
        // visually rotate while stationary without updating getYRot(), but exHurt() and the
        // electricity rings place their hit areas from getYRot(); otherwise the slam lands
        // in front of the old facing instead of where the model is looking.
        if (!this.level().isClientSide() && target != null && this.isAlive()
                && this.getAttackTick() > 0
                && (this.getAttackUse() == 1 || this.getAttackUse() == 2)) {
            this.getLookControl().setLookAt(target, 360.0f, 360.0f);
            this.lookAt(target, 360.0f, 360.0f);
        }
        //技能触发
        if (!this.isSleeping()&&this.getWakeTick()<=0&&this.isAlive()&&target != null && !this.isNoAi() && this.getSkillCooldown() <= 0 && this.getAttackTick() <= 0&& !this.getAttackBoundingBox().intersects(target.getBoundingBox())) {
            if (!this.level().isClientSide()) {
                if(this.getSummonSkillCooldown()<=0&&this.distanceTo(target)<=32){
                    this.getLookControl().setLookAt(target, 360.0f, 360.0f);
                    this.lookAt(target, 360.0f, 360.0f);
                    this.setAttackTick(70);
                    this.setAnimTick(70);
                    this.setAttackUse(3);
                    this.setSummonSkillCooldown(2470);
                    this.setSkillCooldown(240);
                    this.setAnimationState("summon");
                }
                else if (this.getRoarSkillCooldown()<=0&&this.distanceTo(target)<=72){
                    this.setAttackTick(30);
                    this.setAnimTick(30);
                    this.setRoarSkillCooldown(1200);
                    this.setSkillCooldown(240);
                    this.setAttackUse(6);
                    this.setAnimationState("roar");
                }
                else if (this.getRushSkillCooldown()<=0&&this.distanceTo(target)>=15){
                    this.getLookControl().setLookAt(target, 360.0f, 360.0f);
                    this.lookAt(target, 360.0f, 360.0f);
                    this.setAttackTick(85);
                    this.setAnimTick(85);
                    this.setAttackUse(5);
                    this.setRushSkillCooldown(420);
                    this.setSkillCooldown(240);
                    this.setAnimationState("rush");
                    this.rushFindXRot = this.getXRot();
                    this.rushFindYRot = this.getYHeadRot();
                }
                else if(this.distanceTo(target)>=8){
                    this.getLookControl().setLookAt(target, 360.0f, 360.0f);
                    this.lookAt(target, 360.0f, 360.0f);
                    this.setAttackTick(60);
                    this.setAnimTick(60);
                    this.setAttackUse(4);
                    this.setSkillCooldown(240);
                    this.setAnimationState("shoot");
                    this.getLookControl().setLookAt(target, 360.0f, 360.0f);
                    this.lookAt(target, 360.0f, 360.0f);
                }
            }
        }
        if (this.isAlive()) {
            if (this.getToSleepCooldown()<=0&&!this.isSleeping()){
                this.setSleeping(true);
            }
            if (this.getAttackUse()==1&&this.getAttackTick()==15||this.getAttackUse()==2&&this.getAttackTick()==10){
                this.exHurt();
                SkillUse.LightningstoneTwoElectricityRing(this,TogesConfig.LightningstoneEastBeastElectricityRingDamage,1);
            }
            if (this.getAttackUse()==4&&(this.getAttackTick()==30||this.getAttackTick()==23||this.getAttackTick()==15)){
                SkillUse.RollingEastLightningstone(this, Objects.requireNonNullElse(target, this), TogesConfig.LightningstoneEastBeastRollingEastLightningstoneDamage, 6, 4, false);
                this.playSound(TogesSoundEvents.LIGHTNINGSTONE_EAST_BEAST_SHOOT, 5.0f, 1.0f);
            }
            if (this.getAttackUse()==3){
                if (this.getAttackTick()==50){
                    this.playSound(TogesSoundEvents.LIGHTNINGSTONE_EAST_BEAST_SUMMON, 5.0f, 1.0f);}
                if (this.getAttackTick()==17){
                    SkillUse.ProduceFourWayDispenser(this,8,32);}

            }
            if (this.getAttackUse()==6&&this.getAttackTick()==18){
                this.playSound(TogesSoundEvents.LIGHTNINGSTONE_EAST_BEAST_ROAR, 5.0f, 1.0f);
                //地鸣
                SkillUse.OrderCubeAssembling(this,5,3,48,4);
            }
            if (this.IsSleeping()) {
                this.asleepAnimationState.startIfStopped(this.tickCount);
                this.heal(this.getMaxHealth()*0.005f);
            }
            else {this.idleAnimationState.startIfStopped(this.tickCount);}
        }
        //冲锋
        if (this.getAttackTick() > 0&& this.getAttackUse()==5 && this.isAlive()) {
            if (this.getAttackTick() > 0) {
                if (this.getAttackTick() >(65)) {
                    if (target != null) {
                        this.getLookControl().setLookAt(target, 360.0f, 360.0f);
                        this.lookAt(target, 360.0f, 360.0f);
                    }
                }
                else if (this.getAttackTick() ==(65)) {
                    if (target != null) {
                        this.getLookControl().setLookAt(target, 360.0f, 360.0f);
                        this.lookAt(target, 360.0f, 360.0f);
                    }
                    this.rushFindXRot = this.getXRot();
                    this.rushFindYRot = this.getYHeadRot();
                }
                else {
                    if (this.getAttackTick() > (60)) {
                        if (target != null) {
                            this.getLookControl().setLookAt(target, 360.0f, 360.0f);
                            this.lookAt(target, 360.0f, 360.0f);
                        }
                        this.rushFindXRot = this.getXRot();
                        this.rushFindYRot = this.getYHeadRot();
                    }
                    if (this.getAttackTick() % 5 == 0) {
                        if (this.level() instanceof ServerLevel serverLevel) {
                            if (serverLevel.getGameRules().get(GameRules.MOB_GRIEFING) && EventHooks.canEntityGrief(serverLevel, this)) {
                                boolean bl = serverLevel.getGameRules().get(GameRules.MOB_GRIEFING);
                                AABB aABB = this.getBoundingBox().inflate(1).move(0, 1, 0);
                                for (BlockPos blockPos : BlockPos.betweenClosed(Mth.floor(aABB.minX), Mth.floor(aABB.minY), Mth.floor(aABB.minZ), Mth.floor(aABB.maxX), Mth.floor(aABB.maxY), Mth.floor(aABB.maxZ))) {
                                    BlockState blockState = serverLevel.getBlockState(blockPos);
                                    float block = blockState.getDestroySpeed(serverLevel, blockPos);
                                    if (block >= 20f || block < 0f) continue;
                                    if (!EventHooks.onEntityDestroyBlock(this, blockPos, blockState)) continue;
                                    if (!CommonHooks.canEntityDestroy(serverLevel, blockPos, this)) continue;
                                    if ((blockState.is(BlockTags.REPLACEABLE_BY_TREES) || blockState.is(BlockTags.DIRT) || blockState.is(BlockTags.SCULK_REPLACEABLE) || blockState.is(BlockTags.STONE_ORE_REPLACEABLES)) && this.getRandom().nextFloat() > 0.05) {
                                        bl = serverLevel.destroyBlock(blockPos, false, this) || bl;
                                    } else {
                                        bl = serverLevel.destroyBlock(blockPos, true, this) || bl;
                                    }
                                }
                            }
                        }
                    }
                    this.RushAttack();
                }
            }
        }
        if (!this.level().isClientSide()) {
            this.setAttackTick(Math.max(-10, this.getAttackTick() - 1));
            this.setWakeTick(Math.max(0, this.getWakeTick() - 1));
            this.setSkillCooldown(Math.max(0, this.getSkillCooldown() - 1));
            this.setSummonSkillCooldown(Math.max(0, this.getSummonSkillCooldown() - 1));
            this.setRoarSkillCooldown(Math.max(0, this.getRoarSkillCooldown() - 1));
            this.setRushSkillCooldown(Math.max(0, this.getRushSkillCooldown() - 1));
            if (target == null) {
                this.setToSleepCooldown(Math.max(0, this.getToSleepCooldown() - 1));
            }
            else {
                this.setToSleepCooldown(3000);
            }
        }
    }
    //boss条设置
    @Override
    public void startSeenByPlayer(ServerPlayer serverPlayer) {
        super.startSeenByPlayer(serverPlayer);
        this.bossEvent.addPlayer(serverPlayer);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer serverPlayer) {
        super.stopSeenByPlayer(serverPlayer);
        this.bossEvent.removePlayer(serverPlayer);
    }

    @Override
    public void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
    }

    @Override
    public void die(DamageSource damageSource) {
        //死亡一击时清空血条（死亡动画期间血条还会显示一会儿）
        this.bossEvent.setProgress(0.0F);
        super.die(damageSource);
    }
    @Override
    public void setCustomName(@Nullable Component component) {
        super.setCustomName(component);
        this.bossEvent.setName(this.getDisplayName());
    }
    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("AttackTick", this.getAttackTick());
        output.putInt("AttackUse", this.getAttackUse());
        output.putInt("ToSleepCooldown", this.getToSleepCooldown());
        output.putBoolean("IsSleeping", this.IsSleeping());
        output.putInt("WakeTick", this.getWakeTick());
        output.putInt("SkillCooldown", this.getSkillCooldown());
        output.putInt("RoarSkillCooldown", this.getRoarSkillCooldown());
        output.putInt("RushSkillCooldown", this.getRushSkillCooldown());
        output.putInt("SummonSkillCooldown", this.getSummonSkillCooldown());
        output.putInt("MoveAbout", this.getMoveAbout());
        output.putDouble("RushFindXRot", this.rushFindXRot);
        output.putDouble("RushFindYRot", this.rushFindYRot);
        output.putDouble("BlockDestroyTick", this.blockDestroyTick);
    }
    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        if (this.hasCustomName()) {
            this.bossEvent.setName(this.getDisplayName());
        }
        this.setAttackTick(input.getIntOr("AttackTick", 0));
        this.setAttackUse(input.getIntOr("AttackUse", 0));
        this.setToSleepCooldown(input.getIntOr("ToSleepCooldown", 0));
        this.setSleeping(input.getBooleanOr("IsSleeping", false));
        this.setWakeTick(input.getIntOr("WakeTick", 0));
        this.setSkillCooldown(input.getIntOr("SkillCooldown", 0));
        this.setRoarSkillCooldown(input.getIntOr("RoarSkillCooldown", 0));
        this.setRushSkillCooldown(input.getIntOr("RushSkillCooldown", 0));
        this.setSummonSkillCooldown(input.getIntOr("RushTick", 0));
        this.setMoveAbout(input.getIntOr("MoveAbout", 0));
        this.rushFindXRot = input.getFloatOr("RushFindXRot", 0.0F);
        this.rushFindYRot = input.getFloatOr("RushFindYRot", 0.0F);
        this.blockDestroyTick = input.getDoubleOr("BlockDestroyTick", 0.0D);
        this.bossEvent.setId(this.getUUID());
    }
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ATTACK_TICK, 0);
        builder.define(ATTACK_USE, 0);
        builder.define(TO_SLEEP_COOLDOWN, 3000);
        builder.define(IS_SLEEPING, false);
        builder.define(SKILL_COOLDOWN, 0);
        builder.define(ROAR_SKILL_COOLDOWN, 0);
        builder.define(RUSH_SKILL_COOLDOWN, 0);
        builder.define(SUMMON_SKILL_COOLDOWN, 0);
        builder.define(WAKE_TICK, 0);
        builder.define(MOVE_ABOUT, 0);
        builder.define(DATA_SHAKE_TRIGGER, 0);
    }
    //可以站上去
    @Override
    public boolean canBeCollidedWith(@Nullable Entity other) {
        return this.isAlive();
    }
    //推不动
    @Override
    public boolean isPushable() {
        return false;
    }
    //震屏接口需求
    @Override public EntityDataAccessor<Integer> getShakeTriggerData() { return DATA_SHAKE_TRIGGER; }
    //死了
    @Override
    public void tickDeath() {
        if(deathTime <= 0){
            if (!this.level().isClientSide()) {
                this.setAnimTick(40);
                this.setAnimationState("die");
            }
        }
        ++this.deathTime;
        if (this.deathTime >= 40 && !this.level().isClientSide() && !this.isRemoved()) {
            this.level().broadcastEntityEvent(this, (byte) 60);
            this.remove(RemovalReason.KILLED);
        }
    }
    //防距离移除
    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }
}
