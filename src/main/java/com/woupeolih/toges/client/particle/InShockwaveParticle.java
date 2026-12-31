package com.woupeolih.toges.client.particle;

import com.woupeolih.toges.init.TogeParticleRenderTypes;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import org.joml.Quaternionf;

public class InShockwaveParticle extends SingleQuadParticle {
	//从J村借的
	private final SpriteSet sprites;
	private float baseScale;
	private float distortionProgress;

	protected InShockwaveParticle(ClientLevel level, double x, double y, double z,
                                                  SpriteSet sprites) {
		super(level, x, y, z, sprites.first());
		this.sprites = sprites;
		this.setSpriteFromAge(sprites);

		// 基础参数
		this.rCol = 1.0f;
		this.gCol = 1.0f;
		this.bCol = 1.0f;
		this.alpha = 0.9f;
		this.baseScale = 2.5f;
		this.lifetime = 25;
		this.hasPhysics = false;
		// 1.21.1 旧代码的 UV 映射与 26.4.1 QuadParticleRenderState 的默认映射在 U 方向相反。
		this.uvFlip = UvFlip.HORIZONTAL;
	}

	@Override
	public void tick() {
		super.tick();
		this.setSpriteFromAge(this.sprites);

		float progress = (float)this.age / this.lifetime;
		float easeOut = 1 - (float)Math.pow(1 - progress, 4);

		// 平滑放大
		this.quadSize = (baseScale * (1 + easeOut * 1.5f));

		// 透明度衰减
		this.alpha = 0.9f * (1 - progress);

		// 扭曲进度
		this.distortionProgress = easeOut;
	}

	@Override
	public SingleQuadParticle.Layer getLayer() {
		// 26.4.1: 复用旧 CUSTOM_TRANSLUCENT_SHOCKWAVE 的加法混合（SRC_ALPHA/ONE、关深度写入、关剔除）。
		return TogeParticleRenderTypes.additiveShockwaveLayer();
	}

	@Override
	public int getLightCoords(float partialTick) {
		// 旧 CUSTOM_TRANSLUCENT_SHOCKWAVE 用 POSITION_TEX_COLOR（无光照贴图），始终全亮；
		// 26.4.1 的 core/particle 顶点着色器会乘 lightmap，这里保持旧的全亮效果。
		return 15728880;
	}

	/**
	 * 26.4.1: {@code Particle#render(VertexConsumer, Camera, float)} 已被 extract/submit 两段式取代。
	 * 旧代码自己拼两张互相成 ±90° 的竖直面片；这里照旧提交两次（正反各一次），
	 * 并用相机相对坐标 + 原 UV/大小/透明度。
	 */
	@Override
	public void extract(QuadParticleRenderState particleTypeRenderState, Camera camera, float partialTick) {
		this.alpha = 1.0f - Math.clamp(((float)this.age + partialTick) / (float)this.lifetime, 0.0f, 1.0f);
		this.extractRotatedQuad(particleTypeRenderState, camera,
				new Quaternionf().rotationYXZ(0.0f, Mth.HALF_PI, 0.0f), partialTick);
		this.extractRotatedQuad(particleTypeRenderState, camera,
				new Quaternionf().rotationYXZ(0.0f, -Mth.HALF_PI, 0.0f), partialTick);
	}

	public static class Provider implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet sprites;

		public Provider(SpriteSet sprites) {
			this.sprites = sprites;
		}

		@Override
		public Particle createParticle(SimpleParticleType type, ClientLevel level,
									   double x, double y, double z,
									   double xd, double yd, double zd,
									   RandomSource random) {
			return new InShockwaveParticle(level, x, y, z, this.sprites);
		}
	}
}
