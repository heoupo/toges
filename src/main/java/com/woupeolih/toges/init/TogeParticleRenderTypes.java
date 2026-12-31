package com.woupeolih.toges.init;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import java.util.Arrays;
import net.minecraft.client.Camera;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.ParticleRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;

/**
 * 26.4.1 particle render plumbing (RenderPearl).
 *
 * <p>26.4.1 deleted the old {@code ParticleRenderType#begin/end} callbacks: {@link ParticleRenderType}
 * is now only a group key ({@code record ParticleRenderType(String name, String shorthand)}).
 * Quad particles (shockwave / reach attack) submit rotated quads through
 * {@link SingleQuadParticle#extract}; custom geometry particles (summon cubes/cylinders) submit
 * their own vertices through a {@link ParticleGroup} registered in {@code TogesParticles}.</p>
 */
public final class TogeParticleRenderTypes {
	private TogeParticleRenderTypes() {
	}

	/**
	 * Group key for the custom-geometry summon particles ({@code TogeSummonParticle},
	 * {@code LightningstoneSummonParticle}). The actual group is {@link GeometryGroup}.
	 */
	public static final ParticleRenderType CUSTOM_GEOMETRY = new ParticleRenderType("TOGES_CUSTOM_GEOMETRY", "TCG");

	/**
	 * Replaces the old additive {@code CUSTOM_TRANSLUCENT_SHOCKWAVE} render type used by
	 * {@code InShockwaveParticle}.
	 *
	 * <p>Old state: particle atlas + {@code POSITION_TEX_COLOR}, {@code SRC_ALPHA / ONE} additive blend,
	 * depth writes off, no culling. RenderPearl's vanilla particle variants only expose
	 * OPAQUE / TRANSLUCENT / WEATHER, so we build a dynamic particle pipeline with the original blend
	 * function and expose it as a {@link SingleQuadParticle.Layer}.</p>
	 */
	public static SingleQuadParticle.Layer additiveShockwaveLayer() {
		return AdditiveShockwaveLayer.INSTANCE;
	}

	/** Lazy holder so no RenderPearl pipeline is touched during mod-loading registration. */
	private static final class AdditiveShockwaveLayer {
		private static final ParticleRenderPipelineVariant VARIANT = new ParticleRenderPipelineVariant(
				"toges_shockwave_additive",
				new ColorTargetState(new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE)),
				new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false),
				false,
				false
		);
		private static final RenderPipeline PIPELINE = RenderPipelines.particle(
				new RenderPipelines.ParticleParameters(VARIANT, null)
		);
		private static final SingleQuadParticle.Layer INSTANCE = new SingleQuadParticle.Layer(
				true,
				// TextureAtlas.LOCATION_PARTICLES is deprecated in 26.4.1; reuse the vanilla layer's atlas id.
				SingleQuadParticle.Layer.TRANSLUCENT.textureAtlasLocation(),
				stage -> stage == null ? PIPELINE : null
		);
	}

	/** Implemented by particles that submit raw camera-relative quads (cube / cylinder geometry). */
	public interface GeometryParticle {
		void extractGeometry(VertexSink sink, Camera camera, float partialTick);
	}

	/** Receives already camera-relative vertices with 0..1 float RGBA, in QUADS order. */
	@FunctionalInterface
	public interface VertexSink {
		void vertex(float x, float y, float z, float r, float g, float b, float a);
	}

	/**
	 * Particle group for the custom-geometry summon effects. Follows the 26.3 JerotesWarehouse
	 * pattern: extract vertex data in {@link #extractRenderState}, then submit it with
	 * {@code SubmitNodeCollector#submitCustomGeometry}.
	 *
	 * <p>Old render state: {@code POSITION_COLOR_LIGHTMAP} with full-bright lightmap,
	 * {@code SRC_ALPHA / ONE_MINUS_SRC_ALPHA} alpha blend, depth writes off, culling off.
	 * 26.4.1 has no vanilla particle pipeline with per-vertex colors, so we reuse
	 * {@link RenderTypes#debugQuads()} ({@code core/position_color}, translucent blend, depth test
	 * without depth writes, no cull). Without the lightmap the colors are effectively full-bright,
	 * matching the old {@code LightTexture.pack(15, 15)}.</p>
	 */
	public static final class GeometryGroup extends ParticleGroup<Particle> {
		/** x, y, z, r, g, b, a. */
		private static final int STRIDE = 7;
		private static RenderType renderType;

		public GeometryGroup(ParticleEngine engine) {
			super(engine);
		}

		@Override
		public ParticleGroupRenderState extractRenderState(Frustum frustum, Camera camera, float partialTickTime) {
			GeometryBuffer buffer = new GeometryBuffer();
			for (Particle particle : this.particles) {
				if (!(particle instanceof GeometryParticle geometry)) {
					continue;
				}
				Vec3 pos = particle.getPos();
				if (!frustum.pointInFrustum(pos.x(), pos.y(), pos.z())) {
					continue;
				}
				geometry.extractGeometry(buffer, camera, partialTickTime);
			}
			return new GeometryState(buffer.toArray(), buffer.vertexCount);
		}

		private static RenderType renderType() {
			if (renderType == null) {
				// TODO 26.4: old geometry used POSITION_COLOR_LIGHTMAP (full-bright); debugQuads uses
				// core/position_color (no lightmap) which reproduces the full-bright vertex-colored look.
				renderType = RenderTypes.debugQuads();
			}
			return renderType;
		}

		private static final class GeometryBuffer implements VertexSink {
			private float[] data = new float[STRIDE * 512];
			private int vertexCount;

			@Override
			public void vertex(float x, float y, float z, float r, float g, float b, float a) {
				int needed = (this.vertexCount + 1) * STRIDE;
				if (needed > this.data.length) {
					this.data = Arrays.copyOf(this.data, Math.max(needed, this.data.length * 2));
				}
				int offset = this.vertexCount * STRIDE;
				this.data[offset] = x;
				this.data[offset + 1] = y;
				this.data[offset + 2] = z;
				this.data[offset + 3] = r;
				this.data[offset + 4] = g;
				this.data[offset + 5] = b;
				this.data[offset + 6] = a;
				this.vertexCount++;
			}

			float[] toArray() {
				return Arrays.copyOf(this.data, this.vertexCount * STRIDE);
			}
		}

		private record GeometryState(float[] vertices, int vertexCount) implements ParticleGroupRenderState {
			@Override
			public void submit(SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
				if (this.vertexCount == 0) {
					return;
				}
				// Vertices are already camera-relative, so write them through an identity PoseStack.
				PoseStack poseStack = new PoseStack();
				submitNodeCollector.submitCustomGeometry(poseStack, renderType(), (pose, buffer) -> {
					for (int i = 0; i < this.vertexCount; i++) {
						int offset = i * STRIDE;
						buffer.addVertex(
										pose,
										this.vertices[offset],
										this.vertices[offset + 1],
										this.vertices[offset + 2]
								)
								.setColor(
										this.vertices[offset + 3],
										this.vertices[offset + 4],
										this.vertices[offset + 5],
										this.vertices[offset + 6]
								);
					}
				});
			}
		}
	}
}
