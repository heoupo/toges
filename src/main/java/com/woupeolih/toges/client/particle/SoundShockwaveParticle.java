package com.woupeolih.toges.client.particle;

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

public class SoundShockwaveParticle extends SingleQuadParticle {
	private final SpriteSet sprites;
	private float baseScale;
	private float distortionProgress;

	protected SoundShockwaveParticle(ClientLevel level, double x, double y, double z,
                                     SpriteSet sprites) {
		super(level, x, y, z, sprites.first());
		this.sprites = sprites;
		this.setSpriteFromAge(sprites);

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

		this.quadSize = (baseScale * (1 + easeOut * 1.5f));
		this.alpha = 0.9f * (1 - progress);
		this.distortionProgress = easeOut;
	}

	@Override
	public SingleQuadParticle.Layer getLayer() {
		// 旧 ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT：粒子图集 + 普通 alpha 混合。
		return SingleQuadParticle.Layer.TRANSLUCENT;
	}

	/**
	 * 26.4.1: 旧 render() 用的是 {@code new Quaternionf(camera.rotation())}，即标准朝向相机的公告板。
	 * 这正好是 SingleQuadParticle 的默认 extract（FacingCameraMode.LOOKAT_XYZ），这里只保留
	 * 旧 render() 里按 partialTick 重算 alpha 的逻辑。
	 */
	@Override
	public void extract(QuadParticleRenderState particleTypeRenderState, Camera camera, float partialTick) {
		this.alpha = 1.0f - Math.clamp(
				((float)this.age + partialTick) / (float)this.lifetime, 0.0f, 1.0f);
		super.extract(particleTypeRenderState, camera, partialTick);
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
			return new SoundShockwaveParticle(level, x, y, z, this.sprites);
		}
	}
}
