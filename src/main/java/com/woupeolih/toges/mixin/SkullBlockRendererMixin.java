package com.woupeolih.toges.mixin;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.block.BaseBlock.ABaseBlock;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkullBlockRenderer.class)
public abstract class SkullBlockRendererMixin {
    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void injectNewSkullType(CallbackInfo ci) {
        SkullBlockRenderer.SKIN_BY_TYPE.put(ABaseBlock.Types.CHUCKLESKULL, ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/entity/chuckleskull_skull.png"));
        SkullBlockRenderer.SKIN_BY_TYPE.put(ABaseBlock.Types.TOGE, ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/entity/toge.png"));
    }
}