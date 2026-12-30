package com.woupeolih.toges.mixin;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.layer.GlowOtherBodyLayer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity, M extends EntityModel<T>> extends EntityRenderer<T> implements RenderLayerParent<T, M> {
    protected LivingEntityRendererMixin(EntityRendererProvider.Context context) {
        super(context);
    }
    private static final ResourceLocation TOGE_GLOW_LOCATION = ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/entity/toge_necromancer_glow.png");

    @Shadow
    @Final
    protected List<RenderLayer<T, M>> layers;
    @Shadow
    protected M model;
    @Inject(method = "<init>", at = @At("TAIL"))
    private void injectConstructor(EntityRendererProvider.Context context, M model, float shadowRadius, CallbackInfo ci) {
        //闪耀
        this.layers.add(new GlowOtherBodyLayer<>(this,this.model,TOGE_GLOW_LOCATION));
    }

}