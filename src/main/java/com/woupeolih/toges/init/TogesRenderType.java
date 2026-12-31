package com.woupeolih.toges.init;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import java.util.function.Function;

/**
 * 26.4.1 RenderPearl：旧的 {@code RenderType}/{@code RenderStateShard}/{@code CompositeState} 已被
 * {@code RenderPipeline} + {@code RenderSetup} 取代。本类保留原来的 6 个发光 RenderType 工厂，
 * 用自定义的 {@link EntityRenderPipelineVariant} 重建 1.21.1 下旧的混合 / 深度 / 面剔除状态：
 * <ul>
 *   <li>glowDoubleSided：原 EYES 着色器 + ADDITIVE(ONE,ONE) + NO_CULL + 不写深度</li>
 *   <li>glowDoubleSidedTranslucent：原 EYES 着色器 + TRANSLUCENT + NO_CULL + 不写深度</li>
 *   <li>glowDoubleSidedNoTransparency：原 EYES 着色器 + 无混合 + NO_CULL（当前代码未调用）</li>
 *   <li>glowDoubleSidedLightning / ...Add：原自发光实体着色器 + LIGHTNING(SRC_ALPHA,ONE) + NO_CULL + 写深度</li>
 *   <li>glowDoubleSidedLightningOverlay：同上但关闭深度测试/写入（原 NO_DEPTH_TEST + COLOR_WRITE）</li>
 * </ul>
 * 旧实现都没有 lightmap / overlay（自发光），且不做 alpha cutout，这里保持一致。
 * 自定义 pipeline 在 {@link #registerRenderPipelines(RegisterRenderPipelinesEvent)} 里通过
 * NeoForge 26.4.1 的管线注册事件预编译（由 {@code TogesClient.register} 挂到 mod bus）。
 */
public final class TogesRenderType {
	private TogesRenderType() {
	}

	private static final DepthStencilState DEPTH_TEST_NO_WRITE = new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false);
	private static final DepthStencilState DEPTH_TEST_AND_WRITE = DepthStencilState.DEFAULT;
	private static final DepthStencilState DEPTH_ALWAYS_NO_WRITE = new DepthStencilState(CompareOp.ALWAYS_PASS, false);

	/**
	 * 自定义发光 entity pipeline 变体：无 cardinal lighting、自发光、双面（NO_CULL）、无 overlay、无 alpha cutout。
	 */
	private static EntityRenderPipelineVariant glowVariant(String name, ColorTargetState colorTarget, DepthStencilState depth,
			boolean supportsOit, boolean additive) {
		return new EntityRenderPipelineVariant(
				name,
				colorTarget,
				depth,
				EntityRenderPipelineVariant.Lighting.NONE,
				supportsOit,
				false, // hasOverlay：旧自定义 RenderType 未启用 overlay
				false, // hasAlphaCutout：旧自定义 RenderType 没有 alpha test
				false, // hasBackFaceCulling：旧实现 NO_CULL
				false, // hasGlint
				true,  // isEmissive
				false, // applyTextureMatrix
				false, // dissolve
				additive
		);
	}

	private static final EntityRenderPipelineVariant GLOW_ADDITIVE = glowVariant(
			"toges_glow_double_sided",
			new ColorTargetState(BlendFunction.ADDITIVE),
			DEPTH_TEST_NO_WRITE,
			true,
			true
	);
	private static final EntityRenderPipelineVariant GLOW_TRANSLUCENT = glowVariant(
			"toges_glow_double_sided_translucent",
			new ColorTargetState(BlendFunction.TRANSLUCENT),
			DEPTH_TEST_NO_WRITE,
			true,
			false
	);
	private static final EntityRenderPipelineVariant GLOW_OPAQUE = glowVariant(
			"toges_glow_double_sided_no_transparency",
			ColorTargetState.DEFAULT,
			DEPTH_TEST_NO_WRITE,
			false,
			false
	);
	private static final EntityRenderPipelineVariant GLOW_LIGHTNING = glowVariant(
			"toges_glow_double_sided_lightning",
			new ColorTargetState(BlendFunction.LIGHTNING),
			DEPTH_TEST_AND_WRITE,
			true,
			true
	);
	private static final EntityRenderPipelineVariant GLOW_LIGHTNING_OVERLAY = glowVariant(
			"toges_glow_double_sided_lightning_overlay",
			new ColorTargetState(BlendFunction.LIGHTNING),
			DEPTH_ALWAYS_NO_WRITE,
			true,
			true
	);

	private static RenderType createGlow(String name, EntityRenderPipelineVariant variant, Identifier texture) {
		return RenderType.create(
				name,
				RenderSetup.builder(stage -> RenderPipelines.entity(new RenderPipelines.EntityParameters(variant, stage)))
						.withTexture("Sampler0", texture)
						.sortOnUpload()
						.createRenderSetup()
		);
	}

	private static final Function<Identifier, RenderType> GLOW_DOUBLE_SIDED =
			Util.memoize(texture -> createGlow("toges_glow_double_sided", GLOW_ADDITIVE, texture));
	private static final Function<Identifier, RenderType> GLOW_DOUBLE_SIDED_TRANSLUCENT =
			Util.memoize(texture -> createGlow("toges_glow_double_sided_translucent", GLOW_TRANSLUCENT, texture));
	private static final Function<Identifier, RenderType> GLOW_DOUBLE_SIDED_OPAQUE =
			Util.memoize(texture -> createGlow("toges_glow_double_sided_no_transparency", GLOW_OPAQUE, texture));
	private static final Function<Identifier, RenderType> GLOW_DOUBLE_SIDED_LIGHTNING =
			Util.memoize(texture -> createGlow("toges_glow_double_sided_lightning", GLOW_LIGHTNING, texture));
	private static final Function<Identifier, RenderType> GLOW_DOUBLE_SIDED_LIGHTNING_OVERLAY =
			Util.memoize(texture -> createGlow("toges_glow_double_sided_lightning_overlay", GLOW_LIGHTNING_OVERLAY, texture));

	public static RenderType glowDoubleSided(Identifier resourceLocation) {
		return GLOW_DOUBLE_SIDED.apply(resourceLocation);
	}

	public static RenderType glowDoubleSidedTranslucent(Identifier resourceLocation) {
		return GLOW_DOUBLE_SIDED_TRANSLUCENT.apply(resourceLocation);
	}

	public static RenderType glowDoubleSidedNoTransparency(Identifier resourceLocation) {
		return GLOW_DOUBLE_SIDED_OPAQUE.apply(resourceLocation);
	}

	public static RenderType glowDoubleSidedLightning(Identifier resourceLocation) {
		return GLOW_DOUBLE_SIDED_LIGHTNING.apply(resourceLocation);
	}

	public static RenderType glowDoubleSidedLightningAdd(Identifier resourceLocation) {
		return GLOW_DOUBLE_SIDED_LIGHTNING.apply(resourceLocation);
	}

	public static RenderType glowDoubleSidedLightningOverlay(Identifier resourceLocation) {
		return GLOW_DOUBLE_SIDED_LIGHTNING_OVERLAY.apply(resourceLocation);
	}

	/**
	 * 由 {@code TogesClient.register(IEventBus)} 挂到 mod bus；在任何 RenderType 被 prepare 之前预编译自定义管线。
	 */
	public static void registerRenderPipelines(RegisterRenderPipelinesEvent event) {
		event.registerDynamicPipelines((registrar, context) -> {
			registrar.registerVariant(GLOW_ADDITIVE, stage -> RenderPipelines.entity(new RenderPipelines.EntityParameters(GLOW_ADDITIVE, stage)));
			registrar.registerVariant(GLOW_TRANSLUCENT, stage -> RenderPipelines.entity(new RenderPipelines.EntityParameters(GLOW_TRANSLUCENT, stage)));
			registrar.registerVariant(GLOW_OPAQUE, stage -> RenderPipelines.entity(new RenderPipelines.EntityParameters(GLOW_OPAQUE, stage)));
			registrar.registerVariant(GLOW_LIGHTNING, stage -> RenderPipelines.entity(new RenderPipelines.EntityParameters(GLOW_LIGHTNING, stage)));
			registrar.registerVariant(GLOW_LIGHTNING_OVERLAY, stage -> RenderPipelines.entity(new RenderPipelines.EntityParameters(GLOW_LIGHTNING_OVERLAY, stage)));
		});
	}
}
