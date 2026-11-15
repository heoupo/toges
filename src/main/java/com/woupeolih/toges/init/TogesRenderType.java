package com.woupeolih.toges.init;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.woupeolih.toges.Toges;
import net.minecraft.Util;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.function.BiFunction;

@OnlyIn(Dist.CLIENT)
public class TogesRenderType extends RenderType {
	public TogesRenderType(String p_173178_, VertexFormat p_173179_, VertexFormat.Mode p_173180_, int p_173181_, boolean p_173182_, boolean p_173183_, Runnable p_173184_, Runnable p_173185_) {
		super(p_173178_, p_173179_, p_173180_, p_173181_, p_173182_, p_173183_, p_173184_, p_173185_);
	}
	private static final BiFunction<ResourceLocation, TransparencyStateShard, RenderType> GLOW_DOUBLE_SIDED_LIGHTNING_OVERLAY = Util.memoize((resourceLocation, transparencyStateShard) -> {
		RenderStateShard.TextureStateShard textureStateShard = new RenderStateShard.TextureStateShard(resourceLocation, false, false);
		return RenderType.create("glow_double_sided_lightning_overlay", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, false, true, CompositeState.builder().setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER).setTextureState(textureStateShard).setTransparencyState(transparencyStateShard).setWriteMaskState(COLOR_WRITE).setCullState(NO_CULL).setDepthTestState(NO_DEPTH_TEST).setOutputState(MAIN_TARGET).createCompositeState(false));
	});
	private static final BiFunction<ResourceLocation, TransparencyStateShard, RenderType> GLOW_DOUBLE_SIDED =
			Util.memoize((resourceLocation, transparencyStateShard) -> {
				TextureStateShard textureStateShard = new TextureStateShard(resourceLocation, false, false);
				return RenderType.create(
						"glow_double_sided",
						DefaultVertexFormat.NEW_ENTITY,
						VertexFormat.Mode.QUADS,
						1536,
						false,
						true,
						CompositeState.builder()
								.setShaderState(RENDERTYPE_EYES_SHADER)
								.setTextureState(textureStateShard)
								.setTransparencyState(transparencyStateShard)
								.setWriteMaskState(COLOR_WRITE)
								.setCullState(NO_CULL)
								.setDepthTestState(LEQUAL_DEPTH_TEST)
								.setOutputState(TRANSLUCENT_TARGET)
								.createCompositeState(false)
				);
			});
	private static final BiFunction<ResourceLocation, TransparencyStateShard, RenderType> GLOW_DOUBLE_SIDED_LIGHTNING = Util.memoize((resourceLocation, transparencyStateShard) -> {
		RenderStateShard.TextureStateShard textureStateShard = new RenderStateShard.TextureStateShard(resourceLocation, false, false);
		return RenderType.create("glow_double_sided_lightning", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, false, true, CompositeState.builder().setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER).setTextureState(textureStateShard).setTransparencyState(transparencyStateShard).setWriteMaskState(COLOR_DEPTH_WRITE).setCullState(NO_CULL).setDepthTestState(LEQUAL_DEPTH_TEST).setOutputState(MAIN_TARGET).createCompositeState(false));
	});
	public static RenderType glowDoubleSidedLightningOverlay(ResourceLocation resourceLocation) {
		return (RenderType)GLOW_DOUBLE_SIDED_LIGHTNING_OVERLAY.apply(resourceLocation, LIGHTNING_TRANSPARENCY);
	}
	public static RenderType glowDoubleSided(ResourceLocation resourceLocation) {
		return GLOW_DOUBLE_SIDED.apply(resourceLocation, ADDITIVE_TRANSPARENCY);
	}
	public static RenderType glowDoubleSidedTranslucent(ResourceLocation resourceLocation) {
		return GLOW_DOUBLE_SIDED.apply(resourceLocation, TRANSLUCENT_TRANSPARENCY);
	}
	public static RenderType glowDoubleSidedNoTransparency(ResourceLocation resourceLocation) {
		return GLOW_DOUBLE_SIDED.apply(resourceLocation, NO_TRANSPARENCY);
	}
	public static RenderType glowDoubleSidedLightning(ResourceLocation resourceLocation) {
		return GLOW_DOUBLE_SIDED_LIGHTNING.apply(resourceLocation, LIGHTNING_TRANSPARENCY);
	}

	public static RenderType glowDoubleSidedLightningAdd(ResourceLocation resourceLocation) {
		return GLOW_DOUBLE_SIDED_LIGHTNING.apply(resourceLocation, LIGHTNING_TRANSPARENCY);
	}
}

