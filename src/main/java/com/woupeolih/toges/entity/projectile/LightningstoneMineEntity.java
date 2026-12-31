package com.woupeolih.toges.entity.projectile;

import com.woupeolih.toges.init.TogesEntityType;
import com.woupeolih.toges.util.AttackFind;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

public class LightningstoneMineEntity extends Entity implements OwnableEntity {
    private static final EntityDataAccessor<Integer> DATA_EXPLODE_TICK =
            SynchedEntityData.defineId(LightningstoneMineEntity.class, EntityDataSerializers.INT);
    public double spellDamage = 1;
    public int life = 0;

    private boolean exploded = false;

    @Nullable
    private EntityReference<LivingEntity> ownerReference;

    public LightningstoneMineEntity(EntityType<? extends LightningstoneMineEntity> entityType, Level level) {
        super(entityType, level);
    }
    public LightningstoneMineEntity(double spellDamage, Level level) {
        super(TogesEntityType.LIGHTNINGSTONE_MINE.get(), level);
        this.spellDamage = spellDamage;
    }
    public int getExplodeTick() {
        return this.entityData.get(DATA_EXPLODE_TICK);
    }
    public void setExplodeTick(int i) {
        this.entityData.set(DATA_EXPLODE_TICK,i);
    }

    public boolean isExploding() {
        return this.getExplodeTick() >= 0;
    }
    @Override
    public @Nullable EntityReference<LivingEntity> getOwnerReference() {
        return ownerReference;
    }

    // TODO 26.4: OwnableEntity 改为 EntityReference 驱动，getOwnerUUID 已不是接口方法；保留给旧调用方。
    @Nullable
    public UUID getOwnerUUID() {
        return this.ownerReference == null ? null : this.ownerReference.getUUID();
    }

    public void setOwner(@Nullable LivingEntity livingEntity) {
        this.ownerReference = EntityReference.of(livingEntity);
    }

    @Override
    protected boolean considersEntityAsAlly(Entity entity) {
        LivingEntity livingEntity = this.getOwner();
        if (livingEntity != null) {
            if (entity == livingEntity) return true;
            if (livingEntity.isAlliedTo(entity)) return true;
        }
        return super.considersEntityAsAlly(entity);
    }

    @Override
    public PlayerTeam getTeam() {
        LivingEntity livingEntity;
        if (this.getOwner() != null && (livingEntity = this.getOwner()) != null) {
            return livingEntity.getTeam();
        }
        return super.getTeam();
    }

    @Override
    public void tick() {
        this.noPhysics = true;
        if (this.exploded) {
            if (!this.level().isClientSide()) {
                int t = this.getExplodeTick();
                if (t < 0) {
                    this.entityData.set(DATA_EXPLODE_TICK, 0);
                } else if (t >= 9) {
                    this.discard();
                } else {
                    this.entityData.set(DATA_EXPLODE_TICK, t + 1);
                }
            }
            return;
        }
        else {
            ++this.life;
        }
        if (this.life >= this.getMaxLife()) {
            this.discard();
            return;
        }

        if (!this.level().isClientSide()) {
            this.checkAndExplode();
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        // 1.21.1 中地雷未覆写 hurt（默认不可被伤害），这里保持不可被伤害。
        return false;
    }

    private void checkAndExplode() {
        if (this.level().isClientSide() || this.exploded) return;

        LivingEntity owner = this.getOwner();

        final double radius = 2.0D;
        final double radiusSqr = radius * radius;

        AABB ownBox = this.getBoundingBox();
        Vec3 center = ownBox.getCenter();

        // Trigger only inside the mine's own vertical band: either a same-plane horizontal
        // circle trigger, or direct collision with the mine's bounding box.
        AABB searchBox = new AABB(
                center.x - radius,
                ownBox.minY,
                center.z - radius,
                center.x + radius,
                ownBox.maxY,
                center.z + radius
        );

        List<LivingEntity> targets = this.level().getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                e -> e.isAlive() && e != owner && !this.isAlliedTo(e)
        );

        for (LivingEntity target : targets) {

            boolean collides = ownBox.intersects(target.getBoundingBox());

            Vec3 targetCenter = target.getBoundingBox().getCenter();
            double dx = targetCenter.x - center.x;
            double dz = targetCenter.z - center.z;
            boolean samePlane = target.getBoundingBox().maxY > ownBox.minY
                    && target.getBoundingBox().minY < ownBox.maxY;
            boolean inHorizontalCircle = samePlane && dx * dx + dz * dz <= radiusSqr;

            if (collides || inHorizontalCircle) {
                this.explodeLikeHeadball();
                return;
            }
        }
    }

    private void explodeLikeHeadball() {
        if (this.level().isClientSide() || this.exploded) return;
        if (!(this.level() instanceof ServerLevel serverLevel)) return;
        this.exploded = true;

        float radius = 6.0F;
        DamageSource damageSource = AttackFind.findDamageType(this, DamageTypes.LIGHTNING_BOLT, this, this.getOwner());
        DamageSource exdamageSource = AttackFind.findDamageType(this, DamageTypes.MAGIC, this, this.getOwner());

        this.level().playSound(
                null,
                this.getX(), this.getY(), this.getZ(),
                SoundEvents.GENERIC_EXPLODE,
                SoundSource.NEUTRAL,
                15.0F,
                1.2F
        );

        LivingEntity owner = this.getOwner();

        for (LivingEntity target : this.level().getEntitiesOfClass(
                LivingEntity.class,
                this.getBoundingBox().inflate(radius + 2.0D),
                e -> e.isAlive() && e != owner && !this.isAlliedTo(e)
        )) {
            if (target.distanceTo(this) > radius) continue;
            if(!target.hurtServer(serverLevel, damageSource, (float) this.spellDamage)){
                target.hurtServer(serverLevel, exdamageSource, (float) this.spellDamage/2);
            };

            double knockRes = target.getAttribute(Attributes.KNOCKBACK_RESISTANCE) != null
                    ? target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)
                    : 0.0D;

            double knock = Math.max(0.2D, 1.2D - knockRes);
            target.setDeltaMovement(target.getDeltaMovement().add(
                    -(this.getX() - target.getX()) * knock / 3.0D,
                    -(this.getY() - target.getY()) * knock / 4.0D,
                    -(this.getZ() - target.getZ()) * knock / 3.0D
            ));

            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 120, 0, false, false), this);
        }

        this.setExplodeTick(0);
    }

    private float getSeenPercent(Entity target, Entity source) {
        Vec3 start = target.getEyePosition(1.0F);
        Vec3 end = source.position();
        int hits = 0;
        int samples = 5;

        for (int i = 0; i < samples; ++i) {
            Vec3 randomEnd = end.add(
                    (this.random.nextDouble() - 0.5D) * 0.5D,
                    (this.random.nextDouble() - 0.5D) * 0.5D,
                    (this.random.nextDouble() - 0.5D) * 0.5D
            );

            BlockHitResult result = source.level().clip(
                    new ClipContext(start, randomEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, target)
            );

            if (result.getType() == HitResult.Type.MISS) {
                ++hits;
            }
        }

        return (float) hits / (float) samples;
    }

    public int getMaxLife() {
        return 750;
    }

    // TODO 26.4: Entity#getBoundingBoxForCulling 已移除（改由 EntityRenderer 负责）；保留兼容方法给地雷渲染器扩大剔除范围。
    public AABB getBoundingBoxForCulling() {
        return this.getBoundingBox();
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        EntityReference.store(this.ownerReference, output, "Owner");
        output.putInt("Life", life);
        output.putDouble("SpellDamage", spellDamage);
        output.putBoolean("Exploded", this.exploded);
        output.putInt("ExplodeTick", this.getExplodeTick());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.ownerReference = EntityReference.read(input, "Owner");
        this.life = input.getIntOr("Life", 0);
        this.spellDamage = input.getDoubleOr("SpellDamage", 0.0D);
        this.setExplodeTick(input.getIntOr("ExplodeTick", 0));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_EXPLODE_TICK, -1);
    }
}
