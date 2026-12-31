package com.woupeolih.toges.entity.summoned;

import com.woupeolih.toges.control.NoRotationControl;
import com.woupeolih.toges.init.TogesEntityType;
import com.woupeolih.toges.init.TogesSoundEvents;
import com.woupeolih.toges.util.SkillUse;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class LightningstoneEastWestSouthNorthDispenserEntity extends MagicSummonedEntity{
    private static final EntityDataAccessor<Integer> ATTACK_TICK =
            SynchedEntityData.defineId(LightningstoneEastWestSouthNorthDispenserEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CONVERT_TICK =
            SynchedEntityData.defineId(LightningstoneEastWestSouthNorthDispenserEntity.class, EntityDataSerializers.INT);
    public LightningstoneEastWestSouthNorthDispenserEntity(EntityType<? extends LightningstoneEastWestSouthNorthDispenserEntity> type, Level level) {
        super(type, level);
        this.getAttribute(Attributes.STEP_HEIGHT).setBaseValue(2.0f);
        this.xpReward = 15;
        // Apply the eye height from getDefaultDimensions immediately; Entity caches eyeHeight in its constructor.
        this.refreshDimensions();
    }
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.ARMOR, 2.0)
                .add(Attributes.ARMOR_TOUGHNESS, 1.0)
                .add(Attributes.ATTACK_DAMAGE, 2.0)
                .add(Attributes.MOVEMENT_SPEED, 0.0)
                .add(Attributes.FOLLOW_RANGE, 72.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }
    public final AnimationState startAnimationState = new AnimationState();
    //转变标签
    public void setConvertTick(int n) {
        this.getEntityData().set(CONVERT_TICK, n);
    }
    public int getConvertTick() {
        return this.getEntityData().get(CONVERT_TICK);
    }
    //攻击标签
    public void setAttackTick(int n) {
        this.getEntityData().set(ATTACK_TICK, n);
    }
    public int getAttackTick() {
        return this.getEntityData().get(ATTACK_TICK);
    }
    //动画
    public int getAnimationState(String animation) {
        if (Objects.equals(animation, "start")) {
            return 1;
        }
        else {
            return 0;
        }
    }

    public List<AnimationState> getAllAnimations() {
        List<AnimationState> list = new ArrayList<>();
        list.add(this.startAnimationState);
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
                }
            }
        }
        super.onSyncedDataUpdated(entityDataAccessor);
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        return super.getDefaultDimensions(pose).withEyeHeight(0.75f);
    }
    //固定朝向
    @Override
    public boolean isPushedByFluid(Fluid fluid) {
        return false;
    }
    @Override
    public boolean isPushable() {
        return false;
    }
    @Override
    public void setDeltaMovement(Vec3 vec3) {
        super.setDeltaMovement(new Vec3(0, vec3.y, 0));
    }
    @Override
    protected @NotNull BodyRotationControl createBodyControl() {
        return new NoRotationControl(this);
    }
    public float faces;
    @Override
    public void stopRiding() {
        super.stopRiding();
        float facing = 0f;
        if (faces > 0.75f) {
            facing = 90f;
        }
        else if (faces > 0.5f) {
            facing = 180f;
        }
        else if (faces > 0.25f) {
            facing = 270f;
        }
        this.setYRot(facing);
        this.setYHeadRot(facing);
        this.setYBodyRot(facing);
        this.yBodyRotO = facing;
        this.yBodyRot = facing;
    }
    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor serverLevelAccessor, DifficultyInstance difficultyInstance, EntitySpawnReason mobSpawnType, @Nullable SpawnGroupData spawnGroupData) {
        float faces = serverLevelAccessor.getRandom().nextFloat();
        this.faces = faces;
        float facing = 0f;
        if (faces > 0.75f) {
            facing = 90f;
        }
        else if (faces > 0.5f) {
            facing = 180f;
        }
        else if (faces > 0.25f) {
            facing = 270f;
        }
        this.setYRot(facing);
        this.setYHeadRot(facing);
        this.setYBodyRot(facing);
        this.yBodyRotO = facing;
        this.yBodyRot = facing;
        return super.finalizeSpawn(serverLevelAccessor, difficultyInstance, mobSpawnType, spawnGroupData);
    }
    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            this.goalSelector.setControlFlag(Goal.Flag.JUMP, false);
            this.goalSelector.setControlFlag(Goal.Flag.LOOK, false);
            this.goalSelector.setControlFlag(Goal.Flag.MOVE, false);
        }
    }
    //ai刻
    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide()) {
            if (this.isAlive() && !this.isNoAi()){
                if (this.getConvertTick()<=-1800){
                    PlayerTeam teams = (PlayerTeam) this.getTeam();
                    LightningstoneEastWestSouthNorthDispenserGolemEntity golemEntity = this.convertTo(
                            TogesEntityType.LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER_GOLEM.get(),
                            ConversionParams.single(this, true, true), converted -> EventHooks.onLivingConvert(this, converted));
                    if (this.level() instanceof ServerLevel serverLevel) {
                    if (golemEntity != null) {
                        golemEntity.setStartSpawnTick(60);
                        golemEntity.setAnimTick(60);
                        golemEntity.setAnimationState("start");
                        golemEntity.setHealth(golemEntity.getMaxHealth()*(this.getHealth()/this.getMaxHealth()));
                        golemEntity.setNotPersistent(true);
                        golemEntity.setMaxLifeTick(9000);
                        if (this.getOwner()!=null){
                        golemEntity.setOwnerUUID(this.getOwner().getUUID());
                        }
                        if (teams != null) {
                            serverLevel.getScoreboard().addPlayerToTeam(golemEntity.getStringUUID(), teams);
                        }
                    }}
                }
                else if(this.getAttackTick()<=-80){
                    this.setAttackTick(0);
                    SkillUse.FourWayLightningstoneThunderBall(this,12,1.5f);
                    this.playSound(TogesSoundEvents.LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER_SHOOT, 1.0f, 1.0f);
                }
            }
            this.setAttackTick(Math.max(-80, this.getAttackTick() - 1));
            this.setConvertTick(Math.max(-1800, this.getConvertTick() - 1));
        }
    }
    //存档nbt
    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("AttackTick", this.getAttackTick());
        output.putInt("ConvertTick", this.getConvertTick());
        output.putDouble("Faces", this.faces);
    }
    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setAttackTick(input.getIntOr("AttackTick", 0));
        this.setConvertTick(input.getIntOr("ConvertTick", 0));
    }
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CONVERT_TICK, 0);
        builder.define(ATTACK_TICK, 0);
    }
    //可以站上去
    @Override
    public boolean canBeCollidedWith(@Nullable Entity other) {
        return this.isAlive();
    }
}
