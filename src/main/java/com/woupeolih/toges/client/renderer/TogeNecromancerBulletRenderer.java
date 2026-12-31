package com.woupeolih.toges.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.model.TogeNecromancerBulletModel;
import com.woupeolih.toges.client.model.TogesRenderState;
import com.woupeolih.toges.entity.projectile.TogeNecromancerBulletEntity;
import com.woupeolih.toges.init.TogesRenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.List;

/**
 * 26.4.1 RenderPearl：
 * <ul>
 *   <li>{@code TogeNecromancerBulletModel} 现在读 {@link TogesRenderState#yRot}/{@link TogesRenderState#xRot}
 *       （度），因此本渲染器用 {@link BulletRenderState}（extends TogesRenderState）承载朝向与拖尾快照。</li>
 *   <li>本体两遍绘制（entityTranslucent + alpha 0.3 的半透明本体，以及用
 *       {@code TogesRenderType.glowDoubleSidedTranslucent} 叠加的半透明发光外壳）改用 {@code submitModel}；
 *       拖尾用 {@code submitCustomGeometry} + {@code TogesRenderType.glowDoubleSided}（additive）。</li>
 * </ul>
 */
public class TogeNecromancerBulletRenderer extends EntityRenderer<TogeNecromancerBulletEntity, TogeNecromancerBulletRenderer.BulletRenderState> {
	private static final Identifier LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/projectiles/toge_necromancer_bullet.png");
	private static final Identifier OUT_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/projectiles/toge_necromancer_bullet_out.png");
	private static final Identifier GLOW_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/projectiles/toge_necromancer_bullet_glow.png");
	/**
	 * 外层发光壳的顶点 tint alpha。OUT 贴图自身 alpha 约 0.69，再乘本值得到约 0.31 的覆盖率，
	 * 叠在 0.15 覆盖率（贴图 0.5 × tint 0.3）的本体上总遮蔽约 0.41：仍是明显能透视背景的幽灵弹体。
	 * 不改 1.21.1 的 base 0.3 alpha 与拖尾透明度/宽度公式，仅把旧版几乎不可见的 cutout 壳换成
	 * 可见但不实心的半透明发光层。
	 */
	private static final int GLOW_TINT = ARGB.colorFromFloat(0.45F, 1.0F, 1.0F, 1.0F);
	private final TogeNecromancerBulletModel model;

	public TogeNecromancerBulletRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.model = new TogeNecromancerBulletModel(context.bakeLayer(TogeNecromancerBulletModel.LAYER_LOCATION));
	}

	@Override
	public BulletRenderState createRenderState() {
		return new BulletRenderState();
	}

	@Override
	public boolean shouldRender(TogeNecromancerBulletEntity entity, Frustum frustum, double camX, double camY, double camZ, float partialTicks) {
		return true;
	}

	@Override
	protected int getBlockLightLevel(TogeNecromancerBulletEntity entity, BlockPos pos) {
		return 15;
	}

	@Override
	public void extractRenderState(TogeNecromancerBulletEntity entity, BulletRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		float yaw = Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot());
		float pitch = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
		state.yRot = yaw;
		state.xRot = pitch;
		state.life = entity.life;
		state.trailPoints = List.copyOf(entity.getTrailPoints());
		state.position = entity.getPosition(partialTicks);
	}

	@Override
	public void submit(BulletRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
		// 渲染本体：entityTranslucent + alpha 0.3，与 1.21.1 的
		// FastColor.ARGB32.colorFromFloat(0.3F, 1, 1, 1) 一致。
		// 26.4 中 submitModel 的 tintedColor 会经 Model.renderToBuffer -> ModelPart.compile ->
		// VertexConsumer.setColor(int) 原样写入顶点色，alpha 不会被丢弃；entityTranslucent 带混合，
		// 因而被 SubmitNodeCollection 排进 translucentModels 阶段（不再是 solid）。
		poseStack.pushPose();
		poseStack.scale(-1.0F, -1.0F, 1.0F);
		submitNodeCollector.submitModel(this.model, state, poseStack, this.model.renderType(LOCATION), state.lightCoords,
				OverlayTexture.NO_OVERLAY, ARGB.colorFromFloat(0.3F, 1.0F, 1.0F, 1.0F), null, state.outlineColor);
		poseStack.popPose();

		// 外层发光壳（模型里 CubeDeformation(-6.5F) 的反向 7³ 壳，UV 采样 OUT 贴图）。
		// 不能再用 RenderTypes.entityCutout：
		//   1) 1.21.1 的 entityCutout 是 CULL 的，反向壳朝向相机的面被剔除，且 base 先写深度把壳的背面
		//      挡掉，所以旧版这一遍基本不可见（旧观感 = 半透明本体 + additive 拖尾）；
		//   2) 26.4 的 entityCutout 走 CUTOUT 变体，是 NO_CULL + 无混合，并且非混合模型被分到 solid 阶段
		//      先于半透明 base 绘制：反向壳的正面现在会朝外画出来，写深度后把 base 整个挡在后面，
		//      最终看到的是不透明亮紫方块——这就是“太实了”的主因。
		// 改用共享的 glowDoubleSidedTranslucent（自发光、NO_CULL、深度只测不写、TRANSLUCENT 混合）：
		// 它与 base 同在 translucentModels 阶段，同距排序对相同 pose 按提交顺序稳定（base 先、glow 后），
		// 于是外层以“半透明发光”叠加在本体上，既保留半透明紫色能量体的透视感，又不会变得不可见。
		// 只复用现有方法，不改动 TogesRenderType 中任何共享语义。
		poseStack.pushPose();
		poseStack.scale(-1.0F, -1.0F, 1.0F);
		submitNodeCollector.submitModel(this.model, state, poseStack, TogesRenderType.glowDoubleSidedTranslucent(OUT_LOCATION), state.lightCoords,
				OverlayTexture.NO_OVERLAY, GLOW_TINT, null, state.outlineColor);
		poseStack.popPose();

		// 渲染拖尾（使用传入的 poseStack，此时已处于实体局部坐标系）
		poseStack.pushPose();
		renderTrail(state, poseStack, submitNodeCollector);
		poseStack.popPose();

		super.submit(state, poseStack, submitNodeCollector, camera);
	}

	private void renderTrail(BulletRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
		List<TogeNecromancerBulletEntity.TrailPoint> points = state.trailPoints;
		if (points.size() < 2) return;

		submitNodeCollector.submitCustomGeometry(poseStack, TogesRenderType.glowDoubleSided(GLOW_LOCATION), (pose, consumer) -> {
			Matrix4f matrix = pose.pose();
			Matrix3f normal = pose.normal();

			int currentLife = state.life;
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

			Vec3 currentPos = state.position;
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
		});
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

	public Identifier getTextureLocation(BulletRenderState state) {
		return LOCATION;
	}

	public static class BulletRenderState extends TogesRenderState {
		public List<TogeNecromancerBulletEntity.TrailPoint> trailPoints = List.of();
		public int life;
		public Vec3 position = Vec3.ZERO;
	}
}
