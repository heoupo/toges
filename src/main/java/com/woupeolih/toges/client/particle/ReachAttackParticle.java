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
import org.joml.Quaternionf;

public class ReachAttackParticle extends SingleQuadParticle {
	public static DisplayParticleProvider provider(SpriteSet spriteSet) {
		return new DisplayParticleProvider(spriteSet);
	}

	public static class DisplayParticleProvider implements ParticleProvider<SimpleParticleType> {
			private final SpriteSet spriteSet;

		public DisplayParticleProvider(SpriteSet spriteSet) {
			this.spriteSet = spriteSet;
		}

		public Particle createParticle(SimpleParticleType typeIn, ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
			return new ReachAttackParticle(worldIn, x, y, z, xSpeed, ySpeed, zSpeed, this.spriteSet);
		}
	}

	private final SpriteSet spriteSet;

	protected ReachAttackParticle(ClientLevel world, double x, double y, double z, double vx, double vy, double vz, SpriteSet spriteSet) {
		super(world, x, y, z, spriteSet.first());
		this.spriteSet = spriteSet;
		this.setSize(2f, 2f);
		this.quadSize = 6f;
		this.lifetime = 10;
		this.gravity = 0f;
		this.hasPhysics = false;
		this.xd = vx * 1;
		this.yd = vy * 1;
		this.zd = vz * 1;
		this.setSpriteFromAge(spriteSet);
		// 1.21.1 旧代码的 UV 映射与 26.4.1 QuadParticleRenderState 的默认映射在 U 方向相反。
		this.uvFlip = UvFlip.HORIZONTAL;
	}

	@Override
	public float getQuadSize(float f) {
		return this.quadSize * Math.clamp(((float)this.age + f) / (float)this.lifetime * 1.5f, 0.0f, 1.0f);
	}

	@Override
	public SingleQuadParticle.Layer getLayer() {
		// 旧 ParticleRenderType.PARTICLE_SHEET_OPAQUE：粒子图集、不混合、写深度。
		return SingleQuadParticle.Layer.OPAQUE;
	}

	/**
	 * 26.4.1: 旧 render() 把面片绕 Y 轴转 +90° 并手动写顶点；现在交给 extractRotatedQuad。
	 * 旧实例只提交一张面片（另一张是 InShockwaveParticle 的），旧粒子渲染管线不剔除，
	 * 这里补一张 -90° 的反向面片，保持两面都可见。
	 */
	@Override
	public void extract(QuadParticleRenderState particleTypeRenderState, Camera camera, float partialTick) {
		this.alpha = 1.0f - Math.clamp(((float)this.age + partialTick) / (float)this.lifetime, 0.0f, 1.0f);
		this.extractRotatedQuad(particleTypeRenderState, camera,
				new Quaternionf().rotationYXZ(0.0f, Mth.HALF_PI, 0.0f), partialTick);
		this.extractRotatedQuad(particleTypeRenderState, camera,
				new Quaternionf().rotationYXZ(0.0f, -Mth.HALF_PI, 0.0f), partialTick);
	}

	@Override
	public void tick() {
		super.tick();
		this.setSpriteFromAge(this.spriteSet);
	}

}
