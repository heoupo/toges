package com.woupeolih.toges.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.model.MineModel;
import com.woupeolih.toges.entity.projectile.LightningstoneMineEntity;
import com.woupeolih.toges.init.TogesRenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * 26.4.1 RenderPearl：模型提交改用 {@code SubmitNodeCollector#submitModel}，爆炸光球的
 * 立即模式顶点改为 {@code submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(WHITE), (pose, buffer) -> ...)}；
 * 爆炸 tick 与部分 tick 通过渲染状态传入。
 */
public class LightningstoneMineEntityRenderer extends EntityRenderer<LightningstoneMineEntity, LightningstoneMineEntityRenderer.MineRenderState> {
	private final MineModel model;
	private static final Identifier LOCATION =
			Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/projectiles/lightningstone_mine.png");

	private static final Identifier WHITE =
			Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/projectiles/ray.png");

	private static final int SPHERE_R = 0xB3;
	private static final int SPHERE_G = 0xB3;
	private static final int SPHERE_B = 0xFF;

	private static final int EXPLODE_DURATION = 10;

	public LightningstoneMineEntityRenderer(EntityRendererProvider.Context context) {
		super(context);
		model = new MineModel(context.bakeLayer(MineModel.LAYER_LOCATION));
	}

	@Override
	public MineRenderState createRenderState() {
		return new MineRenderState();
	}

	@Override
	public void extractRenderState(LightningstoneMineEntity entity, MineRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.explodeTick = entity.getExplodeTick();
	}

	@Override
	public void submit(MineRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
		poseStack.pushPose();
		if (state.explodeTick >= 0) {
			poseStack.scale(0.0F, 0.0F, 0.0F);
		} else {
			poseStack.scale(1.0F, 1.2F, 1.0F);
		}
		submitNodeCollector.submitModel(this.model, state, poseStack, TogesRenderType.glowDoubleSidedTranslucent(LOCATION),
				state.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, state.outlineColor);
		poseStack.popPose();

		// 爆炸动画：绘制与头球爆炸相近的光球，但颜色为 #B3B3FF
		if (state.explodeTick >= 0) {
			poseStack.pushPose();
			this.renderExplosionSphere(state, poseStack, submitNodeCollector);
			poseStack.popPose();
		}

		super.submit(state, poseStack, submitNodeCollector, camera);
	}

	private void renderExplosionSphere(MineRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
		int tick = state.explodeTick;
		if (tick < 0) {
			return;
		}

		float partialTick = state.partialTick;
		// 对应头球的 lifeBomb 1~10
		float lifeBomb = Math.clamp(tick + partialTick + 1.0F, 1.0F, 10.0F);

		float growProgress;
		float fadeAlpha;

		if (lifeBomb <= 5.0F) {
			// 前 5 tick：膨胀到最大
			growProgress = (lifeBomb - 1.0F) / 4.0F;
			fadeAlpha = 1.0F;
		} else {
			// 后 5 tick：略微收缩并淡出
			float fade = (lifeBomb - 5.0F) / 5.0F;
			growProgress = 1.0F - fade * 0.5F;
			fadeAlpha = 1.0F - fade;
		}

		if (fadeAlpha <= 0.01F) {
			return;
		}

		float radius = 6.0F * growProgress;
		int alpha = (int) (255.0F * fadeAlpha);

		submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(WHITE), (pose, consumer) -> {
			Matrix4f matrix = pose.pose();
			Matrix3f normalMat = pose.normal();

			int segments = 24;
			int stacks = 16;

			for (int i = 0; i < stacks; ++i) {
				float phi1 = (float) i / (float) stacks * (float) Math.PI;
				float phi2 = (float) (i + 1) / (float) stacks * (float) Math.PI;

				for (int j = 0; j < segments; ++j) {
					float theta1 = (float) j / (float) segments * 2.0F * (float) Math.PI;
					float theta2 = (float) (j + 1) / (float) segments * 2.0F * (float) Math.PI;

					float x1 = radius * Mth.sin(phi1) * Mth.cos(theta1);
					float y1 = radius * Mth.cos(phi1);
					float z1 = radius * Mth.sin(phi1) * Mth.sin(theta1);

					float x2 = radius * Mth.sin(phi1) * Mth.cos(theta2);
					float y2 = radius * Mth.cos(phi1);
					float z2 = radius * Mth.sin(phi1) * Mth.sin(theta2);

					float x3 = radius * Mth.sin(phi2) * Mth.cos(theta2);
					float y3 = radius * Mth.cos(phi2);
					float z3 = radius * Mth.sin(phi2) * Mth.sin(theta2);

					float x4 = radius * Mth.sin(phi2) * Mth.cos(theta1);
					float y4 = radius * Mth.cos(phi2);
					float z4 = radius * Mth.sin(phi2) * Mth.sin(theta1);

					Vec3 n1 = new Vec3(x1, y1, z1).normalize();
					Vec3 n2 = new Vec3(x2, y2, z2).normalize();
					Vec3 n3 = new Vec3(x3, y3, z3).normalize();
					Vec3 n4 = new Vec3(x4, y4, z4).normalize();

					addVertex(consumer, matrix, normalMat,
							x1, y1, z1, SPHERE_R, SPHERE_G, SPHERE_B, alpha, 0.0F, 0.0F, n1);
					addVertex(consumer, matrix, normalMat,
							x2, y2, z2, SPHERE_R, SPHERE_G, SPHERE_B, alpha, 1.0F, 0.0F, n2);
					addVertex(consumer, matrix, normalMat,
							x3, y3, z3, SPHERE_R, SPHERE_G, SPHERE_B, alpha, 1.0F, 1.0F, n3);
					addVertex(consumer, matrix, normalMat,
							x4, y4, z4, SPHERE_R, SPHERE_G, SPHERE_B, alpha, 0.0F, 1.0F, n4);
				}
			}
		});
	}

	private void addVertex(VertexConsumer consumer, Matrix4f matrix, Matrix3f normalMat,
						   float x, float y, float z, int r, int g, int b, int a,
						   float u, float v, Vec3 normal) {
		Vector3f transformedNormal = normalMat.transform(new Vector3f((float) normal.x, (float) normal.y, (float) normal.z));
		consumer.addVertex(matrix, x, y, z)
				.setColor(r, g, b, a)
				.setUv(u, v)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(0xF000F0) // 全亮
				.setNormal(transformedNormal.x, transformedNormal.y, transformedNormal.z);
	}

	@Override
	public boolean shouldRender(LightningstoneMineEntity entity, Frustum frustum, double camX, double camY, double camZ, float partialTicks) {
		// 爆炸光球半径 6，比地雷本体大很多，需要扩大剔除范围
		if (entity.getExplodeTick() >= 0) {
			AABB aabb = entity.getBoundingBoxForCulling().inflate(16.0D);
			return frustum.isVisible(aabb);
		}
		return super.shouldRender(entity, frustum, camX, camY, camZ, partialTicks);
	}

	public Identifier getTextureLocation(MineRenderState state) {
		return LOCATION;
	}

	public static class MineRenderState extends EntityRenderState {
		public int explodeTick;
	}
}
