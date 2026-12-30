package com.woupeolih.toges.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.model.TogeNecromancerBulletModel;
import com.woupeolih.toges.entity.projectile.TogeNecromancerBulletEntity;
import com.woupeolih.toges.init.TogesRenderType;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.GuardianRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.List;

public class TogeNecromancerBulletRenderer extends EntityRenderer<TogeNecromancerBulletEntity> {
	private static final ResourceLocation LOCATION = ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/entity/projectiles/toge_necromancer_bullet.png");
	private static final ResourceLocation OUT_LOCATION = ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/entity/projectiles/toge_necromancer_bullet_out.png");
	private static final ResourceLocation GLOW_LOCATION = ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/entity/projectiles/toge_necromancer_bullet_glow.png");
	private final TogeNecromancerBulletModel model;


	public boolean shouldRender(TogeNecromancerBulletEntity p_114836_, Frustum p_114837_, double p_114838_, double p_114839_, double p_114840_) {
		return true;
	}

	public TogeNecromancerBulletRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.model = new TogeNecromancerBulletModel(context.bakeLayer(TogeNecromancerBulletModel.LAYER_LOCATION));
	}

	@Override
	protected int getBlockLightLevel(TogeNecromancerBulletEntity entity, BlockPos pos) {
		return 15;
	}

	@Override
	public void render(TogeNecromancerBulletEntity entity, float entityYaw, float partialTick,
					   PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
		// 渲染本体（保持不变）
		poseStack.pushPose();
		poseStack.scale(-1.0F, -1.0F, 1.0F);
		float yaw = Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot());
		float pitch = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
		this.model.setupAnim(0.0F, yaw, pitch);
		VertexConsumer consumer = buffer.getBuffer(this.model.renderType(this.getTextureLocation(entity)));
		this.model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, FastColor.ARGB32.colorFromFloat(0.3F, 1.0F, 1.0F, 1.0F));
		poseStack.popPose();

		poseStack.pushPose();
		poseStack.scale(-1.0F, -1.0F, 1.0F);
		consumer = buffer.getBuffer(RenderType.entityCutout(this.getGlowTextureLocation(entity)));
		this.model.setupAnim(0.0F, yaw, pitch);
		this.model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, -1);
		poseStack.popPose();

		// 渲染拖尾（使用传入的 poseStack，此时已处于实体局部坐标系）
		poseStack.pushPose();
		renderTrail(entity, partialTick, poseStack, buffer);
		poseStack.popPose();

		super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
	}

	private void renderTrail(TogeNecromancerBulletEntity entity, float partialTick, PoseStack poseStack, MultiBufferSource buffer) {
		List<TogeNecromancerBulletEntity.TrailPoint> points = entity.getTrailPoints();
		if (points.size() < 2) return;

		poseStack.pushPose();
		VertexConsumer consumer = buffer.getBuffer(TogesRenderType.glowDoubleSided(GLOW_LOCATION));
		Matrix4f matrix = poseStack.last().pose();
		Matrix3f normal = poseStack.last().normal();

		int currentLife = entity.life;
		int maxLife = 120;

		// 预计算宽度和透明度（保持您原来的逻辑不变）
		int n = points.size();
		float[] widths = new float[n];
		float[] alphas = new float[n];
		for (int i = 0; i < n; i++) {
			TogeNecromancerBulletEntity.TrailPoint tp = points.get(i);
			int age = currentLife - tp.createdAt;
			float ageFade = 1.0f - Math.min(1.0f, age / 20.0f);
			float overallFade = 1.0f - (float) currentLife / maxLife;
			float alpha = Math.min(0.6f, 0.8f * ageFade * (1 - overallFade * 0.7f));
			alphas[i] = Math.max(0, alpha);
			widths[i] = 0.12f * ageFade;
		}

		Vec3 currentPos = entity.getPosition(partialTick);
		Vec3 cameraRight = new Vec3(1, 0, 0);
		Vec3 cameraUp = new Vec3(0, 1, 0);

		for (int i = 0; i < n - 1; i++) {
			TogeNecromancerBulletEntity.TrailPoint tp0 = points.get(i);
			TogeNecromancerBulletEntity.TrailPoint tp1 = points.get(i+1);
			Vec3 local0 = tp0.position.subtract(currentPos);
			Vec3 local1 = tp1.position.subtract(currentPos);
			Vec3 dir = local1.subtract(local0).normalize();

			Vec3 right = cameraUp.cross(dir);
			if (right.lengthSqr() < 1e-4) right = cameraRight.cross(dir);
			right = right.normalize();

			float w0 = widths[i];
			float w1 = widths[i+1];
			float a0 = alphas[i];
			float a1 = alphas[i+1];
			int r = 180, g = 80, b = 230;

			Vec3 p0l = local0.add(right.scale(-w0));
			Vec3 p0r = local0.add(right.scale(w0));
			Vec3 p1l = local1.add(right.scale(-w1));
			Vec3 p1r = local1.add(right.scale(w1));

			// 直接提交四个顶点（逆时针顺序），形成一个四边形，没有内部对角线
			// 顺序：左下 -> 右下 -> 右上 -> 左上
			addVertex(consumer, matrix, normal, p0l, r, g, b, (int)(a0 * 255), 0, 0);
			addVertex(consumer, matrix, normal, p0r, r, g, b, (int)(a0 * 255), 1, 0);
			addVertex(consumer, matrix, normal, p1r, r, g, b, (int)(a1 * 255), 1, 1);
			addVertex(consumer, matrix, normal, p1l, r, g, b, (int)(a1 * 255), 0, 1);
		}
		poseStack.popPose();
	}
	private void addVertex(VertexConsumer consumer, Matrix4f matrix, Matrix3f normal, Vec3 pos,
						   int r, int g, int b, int a, float u, float v) {
		Vector3f transformedNormal = normal.transform(new Vector3f(0.0F, 1.0F, 0.0F));
		consumer.addVertex(matrix, (float) pos.x, (float) pos.y, (float) pos.z)
				.setColor(r, g, b, a)
				.setUv(u, v)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(15728880)  // 最大亮度
				.setNormal(transformedNormal.x, transformedNormal.y, transformedNormal.z);
	}

	@Override
	public ResourceLocation getTextureLocation(TogeNecromancerBulletEntity entity) {
		return LOCATION;
	}

	public ResourceLocation getGlowTextureLocation(TogeNecromancerBulletEntity entity) {
		return OUT_LOCATION;
	}
}
