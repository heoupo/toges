package com.woupeolih.toges.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class SoundShockwaveParticle extends TextureSheetParticle {
	private final SpriteSet sprites;
	private float baseScale;
	private float distortionProgress;

	protected SoundShockwaveParticle(ClientLevel level, double x, double y, double z,
                                     SpriteSet sprites) {
		super(level, x, y, z);
		this.sprites = sprites;
		this.setSpriteFromAge(sprites);

		this.rCol = 1.0f;
		this.gCol = 1.0f;
		this.bCol = 1.0f;
		this.alpha = 0.9f;
		this.baseScale = 2.5f;
		this.lifetime = 25;
		this.hasPhysics = false;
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
	public ParticleRenderType getRenderType() {
		return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
	}

	@Override
	public void render(VertexConsumer vertexConsumer, Camera camera, float partialTicks) {
		this.alpha = 1.0f - Mth.clamp(
				((float)this.age + partialTicks) / (float)this.lifetime, 0.0f, 1.0f);

		// 粒子相对相机的世界坐标
		Vec3 camPos = camera.getPosition();
		float px = (float)(Mth.lerp(partialTicks, this.xo, this.x) - camPos.x());
		float py = (float)(Mth.lerp(partialTicks, this.yo, this.y) - camPos.y());
		float pz = (float)(Mth.lerp(partialTicks, this.zo, this.z) - camPos.z());

		Quaternionf quaternion = new Quaternionf(camera.rotation());

		Vector3f[] corners = new Vector3f[]{
				new Vector3f(-1.0f, -1.0f, 0.0f),
				new Vector3f(-1.0f,  1.0f, 0.0f),
				new Vector3f( 1.0f,  1.0f, 0.0f),
				new Vector3f( 1.0f, -1.0f, 0.0f)
		};
		float size = this.getQuadSize(partialTicks);
		for (int i = 0; i < 4; i++) {
			corners[i].rotate(quaternion);
			corners[i].mul(size);
			corners[i].add(px, py, pz);
		}

		int light = this.getLightColor(partialTicks);
		this.makeCornerVertex(vertexConsumer, corners[0], this.getU1(), this.getV1(), light);
		this.makeCornerVertex(vertexConsumer, corners[1], this.getU1(), this.getV0(), light);
		this.makeCornerVertex(vertexConsumer, corners[2], this.getU0(), this.getV0(), light);
		this.makeCornerVertex(vertexConsumer, corners[3], this.getU0(), this.getV1(), light);
	}

	private void makeCornerVertex(VertexConsumer vertexConsumer, Vector3f vector3f,
								  float u, float v, int light) {
		vertexConsumer.vertex(vector3f.x(), vector3f.y(), vector3f.z())
				.uv(u, v)
				.color(this.rCol, this.gCol, this.bCol, this.alpha)
				.uv2(light)
				.endVertex();
	}

	public static class Provider implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet sprites;

		public Provider(SpriteSet sprites) {
			this.sprites = sprites;
		}

		@Override
		public Particle createParticle(SimpleParticleType type, ClientLevel level,
									   double x, double y, double z,
									   double xd, double yd, double zd) {
			return new SoundShockwaveParticle(level, x, y, z, this.sprites);
		}
	}
}