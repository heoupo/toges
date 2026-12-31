package com.woupeolih.toges.entity.summoned;

import com.woupeolih.toges.event.TogesBossEvent;
import com.woupeolih.toges.goal.CasterAttackGoal;
import com.woupeolih.toges.goal.OnlyMeleeAttackGoal;
import com.woupeolih.toges.init.TogesSoundEvents;
import com.woupeolih.toges.util.AttackFind;
import com.woupeolih.toges.util.SkillUse;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class LightningstoneEastWestSouthNorthDispenserGolemEntity extends MagicSummonedEntity implements RangedAttackMob {
    private static final EntityDataAccessor<Integer> ATTACK_TICK =
            SynchedEntityData.defineId(LightningstoneEastWestSouthNorthDispenserGolemEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ATTACK_USE =
            SynchedEntityData.defineId(LightningstoneEastWestSouthNorthDispenserGolemEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SKILL_COOLDOWN =
            SynchedEntityData.defineId(LightningstoneEastWestSouthNorthDispenserGolemEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BEAM_SKILL_COOLDOWN =
            SynchedEntityData.defineId(LightningstoneEastWestSouthNorthDispenserGolemEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> START_SPAWN_TICK =
            SynchedEntityData.defineId(LightningstoneEastWestSouthNorthDispenserGolemEntity.class, EntityDataSerializers.INT);
    public LightningstoneEastWestSouthNorthDispenserGolemEntity(EntityType<? extends LightningstoneEastWestSouthNorthDispenserGolemEntity> type, Level level) {
        super(type, level);
        this.getAttribute(Attributes.STEP_HEIGHT).setBaseValue(3.0f);
        this.xpReward = 80;
        // Apply the eye height from getDefaultDimensions immediately; Entity caches eyeHeight in its constructor.
        this.refreshDimensions();
    }
    private final TogesBossEvent bossEvent = new TogesBossEvent(this, this.getUUID(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10, false);
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 325.0)
                .add(Attributes.ARMOR, 12.0)
                .add(Attributes.ARMOR_TOUGHNESS, 4.0)
                .add(Attributes.ATTACK_DAMAGE, 42.5)
                .add(Attributes.MOVEMENT_SPEED, 0.42)
                .add(Attributes.FOLLOW_RANGE, 72.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState startAnimationState = new AnimationState();
    public final AnimationState combatAnimationState = new AnimationState();
    public final AnimationState minesAnimationState = new AnimationState();
    public final AnimationState rayAnimationState = new AnimationState();
    public final AnimationState dieAnimationState = new AnimationState();

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        return super.getDefaultDimensions(pose).withEyeHeight(3.875f);
    }
    //攻击触发
    @Override
    public void performRangedAttack(LivingEntity livingEntity, float f) {
        if (this.getAttackTick() > -5) {
            return;
        }
        if (this.getSkillCooldown()<=0){
            this.setSkillCooldown(400);
            if(this.getBeamSkillCooldown()<=0){
                this.setAttackTick(130);
                this.setAnimTick(130);
                this.setAttackUse(2);
                this.setAnimationState("ray");
                this.setBeamSkillCooldown(9);
                this.playSound(TogesSoundEvents.LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER_GOLEM_START_BEAM, 3.0f, 1.0f);
                LivingEntity target = this.getTarget();
                if (target!=null){
                    this.getLookControl().setLookAt(target, 360.0f, 360.0f);
                    this.lookAt(target, 360.0f, 360.0f);}
            }
            else{
                this.setAttackTick(80);
                this.setAnimTick(80);
                this.setAttackUse(1);
                this.setAnimationState("mines");
                this.setBeamSkillCooldown(Math.max(0,this.getBeamSkillCooldown()-3));
            }
        }
    }
    @Override
    public boolean doHurtTarget(ServerLevel level, Entity entity) {
        if (!this.level().isClientSide()) {
            if (this.getAttackTick() > -10||this.getStartSpawnTick()>0) {
                return true;
            }
            //近战攻击
            if (this.getAttackTick()<=-10) {
                this.setAttackTick(40);
                this.setAnimTick(40);
                this.setAttackUse(3);
                this.setAnimationState("combat");
                this.setBeamSkillCooldown(Math.max(0,this.getBeamSkillCooldown()-1));
            }
        }
        return true;
    }
    //攻击实际判定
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
    public boolean trueHurt() {
        float damageMulti = 1.0f;
        float reach = 1.5f;
        float deg = 270.0f;
        if (!this.isSilent()) {
            this.playSound(SoundEvents.PLAYER_ATTACK_CRIT, 5.0f, 1.0f);
        }
        List<LivingEntity> list = this.level().getEntitiesOfClass(LivingEntity.class, this.getAttackBoundingBox().inflate(reach));
        for (LivingEntity hurt : list) {
            if (hurt == null) continue;
            if ((this.distanceToSqr(hurt)) > Double.MAX_VALUE) continue;
            if (AttackFind.FindCanNotAttack(this, hurt)) continue;
            if (!this.isInFrontArc(hurt, deg)) continue;
            AttackFind.attackBegin(this, hurt);
            AttackFind.attackAfter(this, hurt, damageMulti, 1.0f, false, 0f);
        }
        return true;
    }
    //近战攻击触发判定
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
    public boolean isWithinMeleeAttackRange(LivingEntity livingEntity) {
        return this.getAttackBoundingBox().inflate(1).intersects(livingEntity.getBoundingBox());
    }
    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new OnlyMeleeAttackGoal(this) {
            @Override
            public boolean canUse() {
                if (LightningstoneEastWestSouthNorthDispenserGolemEntity.this.getAttackTick() > 0
                        || LightningstoneEastWestSouthNorthDispenserGolemEntity.this.getStartSpawnTick()>0) {
                    return false;
                }
                return super.canUse();
            }

            @Override
            public void tick() {
                if (LightningstoneEastWestSouthNorthDispenserGolemEntity.this.getAttackTick() > 0
                        || LightningstoneEastWestSouthNorthDispenserGolemEntity.this.getStartSpawnTick()>0) {
                    return;
                }
                super.tick();
            }
        });
        this.goalSelector.addGoal(2, new CasterAttackGoal(this, 1.2, 5, 18.0F){
            @Override
            public boolean canUse() {
                if (LightningstoneEastWestSouthNorthDispenserGolemEntity.this.getAttackTick() > 0
                        || LightningstoneEastWestSouthNorthDispenserGolemEntity.this.getStartSpawnTick()>0) {
                    return false;
                }
                return super.canUse();}
        });
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers(new Class[0]));
        this.goalSelector.addGoal(2, new RandomStrollGoal(this, 0.9){
            @Override
            public boolean canUse() {
                if (LightningstoneEastWestSouthNorthDispenserGolemEntity.this.getAttackTick() > 0
                        || LightningstoneEastWestSouthNorthDispenserGolemEntity.this.getStartSpawnTick()>0) {
                    return false;
                }
                return super.canUse();}
        });
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this){
            @Override
            public boolean canUse() {
                if (LightningstoneEastWestSouthNorthDispenserGolemEntity.this.getAttackTick() > 0
                        || LightningstoneEastWestSouthNorthDispenserGolemEntity.this.getStartSpawnTick()>0) {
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
    public void setSkillCooldown(int n) {
        this.getEntityData().set(SKILL_COOLDOWN, n);
    }
    public int getSkillCooldown() {
        return this.getEntityData().get(SKILL_COOLDOWN);
    }
    public void setBeamSkillCooldown(int n) {
        this.getEntityData().set(BEAM_SKILL_COOLDOWN, n);
    }
    public int getBeamSkillCooldown() {
        return this.getEntityData().get(BEAM_SKILL_COOLDOWN);
    }
    public void setStartSpawnTick(int n) {
        this.getEntityData().set(START_SPAWN_TICK, n);
    }
    public int getStartSpawnTick() {
        return this.getEntityData().get(START_SPAWN_TICK);
    }
    //动画
    public int getAnimationState(String animation) {
        if (Objects.equals(animation, "start")) {
            return 1;
        }
        if (Objects.equals(animation, "combat")) {
            return 2;
        }
        if (Objects.equals(animation, "mines")) {
            return 3;
        }
        if (Objects.equals(animation, "ray")) {
            return 4;
        }
        if (Objects.equals(animation, "die")) {
            return 5;
        }
        else {
            return 0;
        }
    }

    public List<AnimationState> getAllAnimations() {
        List<AnimationState> list = new ArrayList<>();
        list.add(this.startAnimationState);
        list.add(this.idleAnimationState);
        list.add(this.combatAnimationState);
        list.add(this.minesAnimationState);
        list.add(this.rayAnimationState);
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
                        this.startAnimationState.startIfStopped(this.tickCount);
                        this.stopMostAnimation(this.startAnimationState);
                        break;
                    case 2:
                        this.combatAnimationState.startIfStopped(this.tickCount);
                        this.stopMostAnimation(this.combatAnimationState);
                        break;
                    case 3:
                        this.minesAnimationState.startIfStopped(this.tickCount);
                        this.stopMostAnimation(this.minesAnimationState);
                        break;
                    case 4:
                        this.rayAnimationState.startIfStopped(this.tickCount);
                        this.stopMostAnimation(this.rayAnimationState);
                        break;
                    case 5:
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
        if (this.getAttackTick() > 0||this.getStartSpawnTick()>0) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.005d, 1d, 0.005d));
            this.getNavigation().stop();
        }
    }

    private void turnTowardsTargetForBeam() {
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            return;
        }

        Vec3 selfEye = this.getEyePosition();
        Vec3 targetEye = target.getEyePosition();
        Vec3 delta = targetEye.subtract(selfEye);

        double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        if (horizontal < 1.0E-4D && Math.abs(delta.y) < 1.0E-4D) {
            return;
        }

        float targetYaw = (float) Math.toDegrees(Math.atan2(-delta.x, delta.z));
        float targetPitch = (float) Math.toDegrees(Math.atan2(-delta.y, horizontal));

        float currentYaw = this.getYHeadRot();
        float currentPitch = this.getXRot();

        float yawDelta = Mth.wrapDegrees(targetYaw - currentYaw);
        float pitchDelta = targetPitch - currentPitch;

        float yawStep = Math.clamp(yawDelta, -1.0F, 1.0F);
        float pitchStep = Math.clamp(pitchDelta, -1.0F, 1.0F);

        float newYaw = Mth.wrapDegrees(currentYaw + yawStep);
        float newPitch = Math.clamp(currentPitch + pitchStep, -90.0F, 90.0F);

        this.setYRot(newYaw);
        this.setYHeadRot(newYaw);
        this.setYBodyRot(newYaw);
        this.setXRot(newPitch);
    }
    //ai刻
    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide()){
            if (this.isAlive()){
                this.idleAnimationState.startIfStopped(this.tickCount);
            }
        }
        if (!this.level().isClientSide()) {
            if (this.isAlive()){
                if (this.getStartSpawnTick()>0){
                    this.isNoAi();
                    this.isNoGravity();
                }
            }
            if (this.isAlive() && !this.isNoAi()){
                if (this.getAttackUse() == 2
                        && this.getAttackTick() <= 111
                        && this.getAttackTick() >= 10) {
                    this.turnTowardsTargetForBeam();
                }

                if(this.getAttackTick()==21&&this.getAttackUse()==3){
                    this.trueHurt();
                }
                if(this.getAttackTick()==15&&this.getAttackUse()==1){
                    LivingEntity target = this.getTarget();
                    if (target == null || !target.isAlive()) {
                        target=this;
                    }
                    SkillUse.LightningstoneMines(this,target,8,6,2,32.5);
                }
                if(this.getAttackTick()==111&&this.getAttackUse()==2){
                    SkillUse.LightningstoneBeam(this,3.25);
                    this.playSound(TogesSoundEvents.LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER_GOLEM_BEAM, 3.0f, 1.0f);
                }
            }
            this.setAttackTick(Math.max(-10, this.getAttackTick() - 1));
            this.setSkillCooldown(Math.max(0, this.getSkillCooldown() - 1));
            this.setStartSpawnTick(Math.max(0, this.getStartSpawnTick() - 1));
            Vec3 vec3 = this.getDeltaMovement();
            if (!this.onGround() && vec3.y < 0.0) {
                this.setDeltaMovement(vec3.multiply(1.0, 0.6, 1.0));
            }
        }
    }
    @Override
    public SoundEvent getDeathSound() {
        return TogesSoundEvents.LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER_GOLEM_DIE;
    }
    //存档nbt
    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("AttackTick", this.getAttackTick());
        output.putInt("AttackUse", this.getAttackUse());
        output.putInt("SkillCooldown", this.getSkillCooldown());
        output.putInt("BeamSkillCooldown", this.getBeamSkillCooldown());
        output.putInt("StartSpawnTick", this.getStartSpawnTick());
    }
    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setAttackTick(input.getIntOr("AttackTick", 0));
        this.setAttackUse(input.getIntOr("AttackUse", 0));
        this.setSkillCooldown(input.getIntOr("SkillCooldown", 0));
        this.setBeamSkillCooldown(input.getIntOr("BeamSkillCooldown", 0));
        this.setStartSpawnTick(input.getIntOr("StartSpawnTick", 0));
    }
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ATTACK_USE, 0);
        builder.define(ATTACK_TICK, 0);
        builder.define(SKILL_COOLDOWN, 0);
        builder.define(BEAM_SKILL_COOLDOWN, 0);
        builder.define(START_SPAWN_TICK, 0);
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
