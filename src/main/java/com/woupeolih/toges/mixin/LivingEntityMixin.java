package com.woupeolih.toges.mixin;

import com.woupeolih.toges.entity.ITogeGlowEntity;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity implements ITogeGlowEntity {
    public LivingEntityMixin(EntityType<?> p_19870_, Level p_19871_) {
        super(p_19870_, p_19871_);
    }

    private static final EntityDataAccessor<Boolean> IS_TOGE_GLOW = SynchedEntityData.defineId(LivingEntityMixin.class, EntityDataSerializers.BOOLEAN);

    public boolean isTogeGlow() {
        return this.getEntityData().get(IS_TOGE_GLOW);
    }
    public void setTogeGlow(boolean bl) {
        this.getEntityData().set(IS_TOGE_GLOW, bl);
    }

    protected Component getTypeName() {
        if (this.isTogeGlow())
            return Component.translatable("nameex.toges.tog").append(Component.translatable(this.getType().getDescriptionId()));
        return Component.translatable(this.getType().getDescriptionId());
    }
    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void defineSynchedData(CallbackInfo ci) {
        ((LivingEntity) (Object) this).getEntityData().define(IS_TOGE_GLOW, false);
    }
    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void addAdditionalSaveData(CompoundTag compoundTag, CallbackInfo ci) {
        compoundTag.putBoolean("IsTogeGlow", this.isTogeGlow());
    }
    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void readAdditionalSaveData(CompoundTag compoundTag, CallbackInfo ci) {
        this.setTogeGlow(compoundTag.getBoolean("IsTogeGlow"));
    }
}
