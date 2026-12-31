package com.woupeolih.toges.entity.projectile;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.init.TogesEntityType;
import com.woupeolih.toges.util.AttackFind;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class LightningstoneElectricityRingEntity extends AbstractHurtingProjectile {
    public LightningstoneElectricityRingEntity(EntityType<? extends LightningstoneElectricityRingEntity> entityType, Level level) {
        super(entityType, level);
    }

    public double spellDamage = 1;
    public int life = 0;

    public LightningstoneElectricityRingEntity(double spellDamage, Level level, LivingEntity livingEntity, double d, double d2, double d3) {
        super(TogesEntityType.LIGHTNINGSTONE_ELECTRICITY_RING.get(), livingEntity, new Vec3(d, d2, d3), level);
        this.spellDamage = spellDamage;
    }

    public @NotNull AABB getBoundingBoxForCulling() {
        float r = Math.max(0.5F, (this.life + 1.0F) * 0.4F + 0.075F);

        return new AABB(
                this.getX() - r,
                this.getY() - r,
                this.getZ() - r,
                this.getX() + r,
                this.getY() + r,
                this.getZ() + r
        );
    }

    @Override
    public void tick() {
        this.noPhysics = true;
        super.tick();

        //环速（每刻）
        final float RADIUS_SCALE = 0.8F;
        //环外径-内径
        final float TUBE_RADIUS = 0.075F;
        if (this.life >= this.getMaxLife()) {
            this.discard();
        } else {
            ++this.life;
        }

        float R = this.life * RADIUS_SCALE;
        if (R <= 0.01F) return;
        if (!(this.level() instanceof ServerLevel serverLevel)) return;

        double ringX = this.getX();
        double ringY = this.getY();
        double ringZ = this.getZ();

        double searchRadius = R + TUBE_RADIUS + 4.0D;
        AABB searchBox = new AABB(
                ringX - searchRadius,
                ringY - TUBE_RADIUS - 4.0D,
                ringZ - searchRadius,
                ringX + searchRadius,
                ringY + TUBE_RADIUS + 4.0D,
                ringZ + searchRadius
        );

        List<LivingEntity> targets = this.level().getEntitiesOfClass(LivingEntity.class, searchBox);

        for (LivingEntity attack : targets) {
            if (attack == null) continue;
            if (attack == this.getOwner()) continue;
            if (attack.getInvulnerableTime() > 0) continue;
            if (AttackFind.FindCanNotAttack((LivingEntity) this.getOwner(), attack)) continue;
            double dx = attack.getX() - ringX;
            double dz = attack.getZ() - ringZ;
            double dist = Math.sqrt(dx * dx + dz * dz);

            double halfWidth = attack.getBbWidth() * 0.5D;
            double minDist = Math.max(0.0D, dist - halfWidth);
            double maxDist = dist + halfWidth;

            boolean horizontalHit = maxDist >= R - TUBE_RADIUS && minDist <= R + TUBE_RADIUS;
            double entityMinY = attack.getY();
            double entityMaxY = attack.getY() + attack.getBbHeight();
            double ringMinY = ringY - TUBE_RADIUS;
            double ringMaxY = ringY + TUBE_RADIUS;
            boolean verticalHit = entityMaxY >= ringMinY && entityMinY <= ringMaxY;

            if (horizontalHit && verticalHit) {
                DamageSource damageSource = AttackFind.findDamageType(
                        this,
                        DamageTypes.LIGHTNING_BOLT,
                        this,
                        this.getOwner()
                );
                DamageSource exdamageSource = AttackFind.findDamageType(this, DamageTypes.THORNS, this, this.getOwner());
                if(!attack.hurtServer(serverLevel, damageSource, (float) this.spellDamage)){
                    attack.hurtServer(serverLevel, exdamageSource, (float) this.spellDamage/2);
                };
            }
        }
    }


    public int getMaxLife() {
        return 30;
    }
    public int beamLightI() {
        return 3947455;
    }

    public int beamLightII() {
        return 13620985;
    }

    public int beamLightIII() {
        return 5657818;
    }
    public Identifier TextureLocation() {
        return Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/lightningstone_electricity_ring.png");
    }
}
