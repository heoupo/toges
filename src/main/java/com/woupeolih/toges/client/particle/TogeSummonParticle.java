package com.woupeolih.toges.client.particle;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class TogeSummonParticle extends Particle {
	//几何参数
	private static final float INNER_HALF_WIDTH_START = 0.35F;
	private static final float INNER_HALF_WIDTH_PEAK = 0.6F;
	private static final float INNER_HALF_WIDTH_END = 0.6F;
	private static final float OUTER_BASE_RADIUS = 1.0F;
	private static final float OUTER_PEAK_RADIUS = 2F;

	//内层高度曲线
	private static final float INNER_HEIGHT_START = 0.0F;
	private static final float INNER_HEIGHT_PEAK = 3.0F;
	private static final float INNER_HEIGHT_END = 2.0F;

	//外层高度曲线（更低）
	private static final float OUTER_HEIGHT_START = 0.5F;
	private static final float OUTER_HEIGHT_PEAK = 2.5F;
	private static final float OUTER_HEIGHT_END = 0.5F;

	//颜色（深紫 -> 白，但白色完全透明）
	private static final float R_BOTTOM = 0.4F, G_BOTTOM = 0.1F, B_BOTTOM = 0.6F;
	private static final float R_TOP = 1.0F, G_TOP = 1.0F, B_TOP = 1.0F;
	private static final float ALPHA_BOTTOM = 0.9F;              //底部半透明
	private static final float ALPHA_TOP = 0.0F;                 //顶部完全透明（白色透明）

	//生命周期
	private static final int INNER_LIFESPAN = 20;                //内层20 tick
	private static final int OUTER_LIFESPAN = 12;                //外层12 tick

	private float innerHeight;
	private float innerHalfWidth;      //动态内层半宽
	private float outerHeight;
	private float outerRadius;
	private int innerAge;
	private int outerAge;

	protected TogeSummonParticle(ClientLevel level, double x, double y, double z) {
		super(level, x, y, z);
		this.lifetime = INNER_LIFESPAN;
		this.hasPhysics = false;
		this.innerAge = 0;
		this.outerAge = 0;
		this.innerHeight = INNER_HEIGHT_START;
		this.innerHalfWidth = INNER_HALF_WIDTH_START;
		this.outerHeight = OUTER_HEIGHT_START;
		this.outerRadius = OUTER_BASE_RADIUS;
	}

	@Override
	public void tick() {
		super.tick();
		if (this.age >= INNER_LIFESPAN) {
			this.remove();
			return;
		}
		innerAge = this.age;
		outerAge = Math.min(this.age, OUTER_LIFESPAN);

		//内层高度与宽度
		float innerProgress = (float) innerAge / INNER_LIFESPAN;
		if (innerProgress <= 0.5F) {
			float t = innerProgress / 0.5F;
			innerHeight = INNER_HEIGHT_START + (INNER_HEIGHT_PEAK - INNER_HEIGHT_START) * t;
			innerHalfWidth = INNER_HALF_WIDTH_START + (INNER_HALF_WIDTH_PEAK - INNER_HALF_WIDTH_START) * t;
		} else {
			float t = (innerProgress - 0.5F) / 0.5F;
			innerHeight = INNER_HEIGHT_PEAK + (INNER_HEIGHT_END - INNER_HEIGHT_PEAK) * t;
			innerHalfWidth = INNER_HALF_WIDTH_PEAK + (INNER_HALF_WIDTH_END - INNER_HALF_WIDTH_PEAK) * t;
		}

		//外层高度与半径
		if (outerAge < OUTER_LIFESPAN) {
			float outerProgress = (float) outerAge / OUTER_LIFESPAN;
			if (outerProgress <= 0.5F) {
				float t = outerProgress / 0.5F;
				outerHeight = OUTER_HEIGHT_START + (OUTER_HEIGHT_PEAK - OUTER_HEIGHT_START) * t;
			} else {
				float t = (outerProgress - 0.5F) / 0.5F;
				outerHeight = OUTER_HEIGHT_PEAK + (OUTER_HEIGHT_END - OUTER_HEIGHT_PEAK) * t;
			}
			if (outerProgress <= 0.4F) {
				float t = outerProgress / 0.4F;
				outerRadius = OUTER_BASE_RADIUS + (OUTER_PEAK_RADIUS - OUTER_BASE_RADIUS) * t;
			} else {
				float t = (outerProgress - 0.4F) / 0.6F;
				outerRadius = OUTER_PEAK_RADIUS + (OUTER_BASE_RADIUS - OUTER_PEAK_RADIUS) * t;
			}
		} else {
			outerHeight = 0;
			outerRadius = 0;
		}

		if (innerHeight <= 0.01F) {
			this.remove();
		}
	}

	@Override
	public void render(VertexConsumer consumer, Camera camera, float partialTick) {
		Vec3 camPos = camera.getPosition();
		final float px = (float) (Mth.lerp(partialTick, this.xo, this.x) - camPos.x());
		final float py = (float) (Mth.lerp(partialTick, this.yo, this.y) - camPos.y());
		final float pz = (float) (Mth.lerp(partialTick, this.zo, this.z) - camPos.z());

		//内层方块
		if (innerAge < INNER_LIFESPAN && innerHeight > 0.01f) {
			float globalAlpha = getGlobalAlpha(innerAge, INNER_LIFESPAN, partialTick);
			if (globalAlpha > 0.001f) {
				renderInnerCube(consumer, px, py, pz, innerHeight, innerHalfWidth, globalAlpha);
			}
		}

		//外层圆柱
		if (outerAge < OUTER_LIFESPAN && outerRadius > 0.05f && outerHeight > 0.01f) {
			float globalAlpha = getGlobalAlpha(outerAge, OUTER_LIFESPAN, partialTick);
			if (globalAlpha > 0.001f) {
				renderOuterCylinder(consumer, px, py, pz, outerHeight, outerRadius, globalAlpha);
			}
		}
	}

	private float getGlobalAlpha(int age, int lifespan, float partialTick) {
		float progress = (age + partialTick) / lifespan;
		float alpha = 1.0f;
		if (progress < 0.2f) alpha = progress / 0.2f;
		if (progress > 0.7f) alpha = 1.0f - (progress - 0.7f) / 0.3f;
		return Mth.clamp(alpha, 0.0f, 1.0f);
	}

	private void renderInnerCube(VertexConsumer consumer, float px, float py, float pz,
								 float height, float halfWidth, float globalAlpha) {
		float yBottom = py;
		float yTop = py + height;
		float xMin = px - halfWidth;
		float xMax = px + halfWidth;
		float zFront = pz + halfWidth;
		float zBack = pz - halfWidth;
		int light = LightTexture.pack(15, 15);

		//四边形辅助
		java.util.function.BiConsumer<Vector3f[], Float> addQuad = (verts, yBase) -> {
			for (Vector3f v : verts) {
				float t = (v.y() - yBottom) / (yTop - yBottom);
				float r = R_BOTTOM + (R_TOP - R_BOTTOM) * t;
				float g = G_BOTTOM + (G_TOP - G_BOTTOM) * t;
				float b = B_BOTTOM + (B_TOP - B_BOTTOM) * t;
				float a = (ALPHA_BOTTOM + (ALPHA_TOP - ALPHA_BOTTOM) * t) * globalAlpha;
				consumer.vertex(v.x(), v.y(), v.z()).color(r, g, b, a).uv2(light).endVertex();
			}
		};

		//四个面
		addQuad.accept(new Vector3f[]{new Vector3f(xMin, yBottom, zFront), new Vector3f(xMin, yTop, zFront), new Vector3f(xMax, yTop, zFront), new Vector3f(xMax, yBottom, zFront)}, yBottom);
		addQuad.accept(new Vector3f[]{new Vector3f(xMax, yBottom, zBack), new Vector3f(xMax, yTop, zBack), new Vector3f(xMin, yTop, zBack), new Vector3f(xMin, yBottom, zBack)}, yBottom);
		addQuad.accept(new Vector3f[]{new Vector3f(xMin, yBottom, zBack), new Vector3f(xMin, yTop, zBack), new Vector3f(xMin, yTop, zFront), new Vector3f(xMin, yBottom, zFront)}, yBottom);
		addQuad.accept(new Vector3f[]{new Vector3f(xMax, yBottom, zFront), new Vector3f(xMax, yTop, zFront), new Vector3f(xMax, yTop, zBack), new Vector3f(xMax, yBottom, zBack)}, yBottom);
	}

	private void renderOuterCylinder(VertexConsumer consumer, float px, float py, float pz,
									 float height, float radius, float globalAlpha) {
		int segments = 24;
		double angleStep = 2 * Math.PI / segments;
		float yBottom = py;
		float yTop = py + height;
		int light = LightTexture.pack(15, 15);

		for (int i = 0; i < segments; i++) {
			double angle1 = i * angleStep;
			double angle2 = (i + 1) * angleStep;
			float x1 = px + (float) (radius * Math.cos(angle1));
			float z1 = pz + (float) (radius * Math.sin(angle1));
			float x2 = px + (float) (radius * Math.cos(angle2));
			float z2 = pz + (float) (radius * Math.sin(angle2));

			Vector3f v1 = new Vector3f(x1, yBottom, z1);
			Vector3f v2 = new Vector3f(x2, yBottom, z2);
			Vector3f v3 = new Vector3f(x2, yTop, z2);
			Vector3f v4 = new Vector3f(x1, yTop, z1);

			float t1 = (v1.y() - yBottom) / (yTop - yBottom);
			float t2 = (v2.y() - yBottom) / (yTop - yBottom);
			float t3 = (v3.y() - yBottom) / (yTop - yBottom);
			float t4 = (v4.y() - yBottom) / (yTop - yBottom);

			java.util.function.Function<Float, float[]> getColor = t -> {
				float r = R_BOTTOM + (R_TOP - R_BOTTOM) * t;
				float g = G_BOTTOM + (G_TOP - G_BOTTOM) * t;
				float b = B_BOTTOM + (B_TOP - B_BOTTOM) * t;
				float a = (ALPHA_BOTTOM + (ALPHA_TOP - ALPHA_BOTTOM) * t) * globalAlpha;
				return new float[]{r, g, b, a};
			};

			float[] c1 = getColor.apply(t1);
			float[] c2 = getColor.apply(t2);
			float[] c3 = getColor.apply(t3);
			float[] c4 = getColor.apply(t4);

			consumer.vertex(v1.x(), v1.y(), v1.z()).color(c1[0], c1[1], c1[2], c1[3]).uv2(light).endVertex();
			consumer.vertex(v2.x(), v2.y(), v2.z()).color(c2[0], c2[1], c2[2], c2[3]).uv2(light).endVertex();
			consumer.vertex(v3.x(), v3.y(), v3.z()).color(c3[0], c3[1], c3[2], c3[3]).uv2(light).endVertex();
			consumer.vertex(v4.x(), v4.y(), v4.z()).color(c4[0], c4[1], c4[2], c4[3]).uv2(light).endVertex();
		}
	}

	@Override
	public ParticleRenderType getRenderType() {
		return CUSTOM_RENDER_TYPE;
	}

	private static final ParticleRenderType CUSTOM_RENDER_TYPE = new ParticleRenderType() {
		@Override
		public void begin(BufferBuilder builder, TextureManager textureManager) {
			RenderSystem.setShader(GameRenderer::getPositionColorShader);
			RenderSystem.enableBlend();
			RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
			RenderSystem.disableCull();          //双面渲染
			RenderSystem.depthMask(false);
			builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_LIGHTMAP);
		}

		@Override
		public void end(Tesselator tesselator) {
			tesselator.end();
			RenderSystem.depthMask(true);
			RenderSystem.enableCull();
			RenderSystem.disableBlend();
		}

		@Override
		public String toString() {
			return "toge:summon_particle";
		}
	};

	public static class Provider implements ParticleProvider<SimpleParticleType> {
		@Override
		public Particle createParticle(SimpleParticleType type, ClientLevel level,
									   double x, double y, double z,
									   double xSpeed, double ySpeed, double zSpeed) {
			return new TogeSummonParticle(level, x, y, z);
		}
	}
}
