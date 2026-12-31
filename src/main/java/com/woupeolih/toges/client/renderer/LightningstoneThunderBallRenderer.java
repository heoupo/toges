package com.woupeolih.toges.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.model.BlockEntityModel;
import com.woupeolih.toges.entity.projectile.LightningstoneThunderBallEntity;
import com.woupeolih.toges.init.TogesRenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.List;

/**
 * 26.4.1 RenderPearl：模型用 {@code submitModel}，电弧拖尾用 {@code submitCustomGeometry} +
 * {@code TogesRenderType.glowDoubleSided}。旧 {@code render()} 内直接读实体的拖尾点/颜色/坐标，
 * 现在在 {@code extractRenderState} 快照进 {@link ThunderBallRenderState}。
 */
public class LightningstoneThunderBallRenderer<T extends LightningstoneThunderBallEntity> extends EntityRenderer<T, LightningstoneThunderBallRenderer.ThunderBallRenderState> {
    private static final Identifier GLOW_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/projectiles/ray.png");
    private final BlockEntityModel model;

    public LightningstoneThunderBallRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new BlockEntityModel(context.bakeLayer(BlockEntityModel.LAYER_LOCATION));
    }

    @Override
    public ThunderBallRenderState createRenderState() {
        return new ThunderBallRenderState();
    }

    @Override
    public void extractRenderState(T entity, ThunderBallRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.trailPoints = List.copyOf(entity.getTrailPoints());
        state.life = entity.life;
        state.tickCount = entity.tickCount;
        state.colorI = entity.beamLightI();
        state.colorII = entity.beamLightII();
        state.colorIII = entity.beamLightIII();
        state.xOld = entity.xOld;
        state.yOld = entity.yOld;
        state.zOld = entity.zOld;
        state.x = entity.getX();
        state.y = entity.getY();
        state.z = entity.getZ();
        state.bbHeight = entity.getBbHeight();
        state.textureLocation = entity.TextureLocation();
    }

    @Override
    protected int getBlockLightLevel(T entity, BlockPos blockPos) {
        return 15;
    }

    @Override
    public void submit(ThunderBallRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        poseStack.pushPose();
        submitNodeCollector.submitModel(this.model, state, poseStack, TogesRenderType.glowDoubleSidedTranslucent(state.textureLocation),
                state.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, state.outlineColor);
        poseStack.popPose();
        poseStack.pushPose();
        this.renderTrail(state, poseStack, submitNodeCollector);
        poseStack.popPose();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }

    // 电弧参数
    private static final int ARC_COUNT      = 3;   // 电弧条数
    private static final int ARC_SUBDIVS    = 8;   // 每段直线细分
    private static final double ARC_FREQ_A  = 1.1; // 抖动空间频率基准
    private static final double ARC_TIME_HZ = 0.18; // 抖动随时间演化的速率
    private static final float ARC_JITTER   = 4.0F; // 抖动幅度相对宽度倍数

    private void renderTrail(ThunderBallRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
        List<LightningstoneThunderBallEntity.TrailPoint> points = state.trailPoints;
        if (points.size() < 2) return;

        float partialTick = state.partialTick;
        submitNodeCollector.submitCustomGeometry(poseStack, TogesRenderType.glowDoubleSided(GLOW_LOCATION), (pose, consumer) -> {
            Matrix4f matrix = pose.pose();
            Matrix3f normal = pose.normal();

            int currentLife = state.life;
            int maxLife = 120;
            int n = points.size();

            float[] widths = new float[n];
            float[] alphas = new float[n];
            for (int i = 0; i < n; i++) {
                LightningstoneThunderBallEntity.TrailPoint tp = points.get(i);
                int age = currentLife - tp.createdAt;
                float ageFade = 1.0F - Math.min(1.0F, (float) age / 20.0F);
                float overallFade = 1.0F - (float) currentLife / (float) maxLife;
                float alpha = Math.min(0.6F, 0.8F * ageFade * (1.0F - overallFade * 0.7F));
                alphas[i] = Math.max(0.0F, alpha);
                float positionFade = (float) i / (float) (n - 1);
                widths[i] = 0.12F * ageFade * (0.3F + 0.7F * positionFade);
            }

            Vec3 currentPos = new Vec3(
                    Mth.lerp(partialTick, state.xOld, state.x),
                    Mth.lerp(partialTick, state.yOld, state.y),
                    Mth.lerp(partialTick, state.zOld, state.z));
            Vec3 centerOffset = new Vec3(0.0, state.bbHeight * 0.5, 0.0);

            int colorI   = state.colorI;
            int colorII  = state.colorII;
            int colorIII = state.colorIII;
            int ri = (colorI   >> 16) & 255, gi = (colorI   >> 8) & 255, bi = colorI   & 255;
            int rii= (colorII  >> 16) & 255, gii= (colorII  >> 8) & 255, bii= colorII  & 255;
            int riii=(colorIII>> 16) & 255, giii=(colorIII>> 8) & 255, biii=colorIII & 255;

            // 时间种子：让抖动随时间"跳动"（每帧平滑演化）
            double timeSeed = (state.tickCount + partialTick) * ARC_TIME_HZ;

            // ---- 逐条电弧渲染 ----
            for (int arc = 0; arc < ARC_COUNT; arc++) {
                double phase       = arc * 2.399963;              // 黄金角错开相位
                float  arcWidthMul = 1.0F - arc * 0.25F;          // 各条粗细略有差别
                float  arcAlphaMul = 0.35F + 0.25F * (ARC_COUNT - arc) / (float) ARC_COUNT;

                for (int i = 0; i < n - 1; i++) {
                    LightningstoneThunderBallEntity.TrailPoint tp0 = points.get(i);
                    LightningstoneThunderBallEntity.TrailPoint tp1 = points.get(i + 1);

                    Vec3 local0 = tp0.getPosition(partialTick).add(centerOffset).subtract(currentPos);
                    Vec3 local1 = tp1.getPosition(partialTick).add(centerOffset).subtract(currentPos);
                    Vec3 dirVec = local1.subtract(local0);
                    if (dirVec.lengthSqr() < 1.0E-8) continue;

                    Vec3 dir = dirVec.normalize();
                    Vec3 refUp = Math.abs(dir.y) < 0.9 ? new Vec3(0, 1, 0) : new Vec3(1, 0, 0);
                    Vec3 right = dir.cross(refUp).normalize();
                    Vec3 up    = right.cross(dir).normalize();

                    float t0 = (float) i / (n - 1);
                    float t1 = (float) (i + 1) / (n - 1);

                    int r0 = getInterpolatedColor(ri,  rii,  riii,  t0);
                    int g0 = getInterpolatedColor(gi,  gii,  giii,  t0);
                    int b0 = getInterpolatedColor(bi,  bii,  biii,  t0);
                    int r1 = getInterpolatedColor(ri,  rii,  riii,  t1);
                    int g1 = getInterpolatedColor(gi,  gii,  giii,  t1);
                    int b1 = getInterpolatedColor(bi,  bii,  biii,  t1);

                    // 1) 先构造本段的"抖动中心线"（在局部坐标下）
                    Vec3[] centers = new Vec3[ARC_SUBDIVS + 1];
                    for (int s = 0; s <= ARC_SUBDIVS; s++) {
                        float f = (float) s / ARC_SUBDIVS;
                        Vec3 base = local0.lerp(local1, f);

                        // 端点抖动为 0，中段最大，避免相邻段断裂
                        float envelope = (float) Math.sin(Math.PI * f);

                        // 位置 + 时间驱动的 3D 噪声：空间连续、时间演化
                        double nx = waveNoise(base.x, base.y, base.z, phase,        timeSeed);
                        double ny = waveNoise(base.x, base.y, base.z, phase + 1.7,  timeSeed + 2.3);

                        double amp = widths[i] * ARC_JITTER * envelope * arcWidthMul;
                        Vec3 offset = right.scale(nx * amp).add(up.scale(ny * amp));
                        centers[s] = base.add(offset);
                    }

                    // 2) 逐子段画十字交叉的发光条带
                    for (int s = 0; s < ARC_SUBDIVS; s++) {
                        Vec3 pa = centers[s];
                        Vec3 pb = centers[s + 1];
                        Vec3 segDir = pb.subtract(pa);
                        if (segDir.lengthSqr() < 1.0E-8) continue;

                        Vec3 segN = segDir.normalize();
                        Vec3 segRef = Math.abs(segN.y) < 0.9 ? new Vec3(0, 1, 0) : new Vec3(1, 0, 0);
                        Vec3 segRight = segN.cross(segRef).normalize();
                        Vec3 segUp    = segRight.cross(segN).normalize();

                        float fa = (float) s / ARC_SUBDIVS;
                        float fb = (float) (s + 1) / ARC_SUBDIVS;

                        float wa = Mth.lerp(widths[i], widths[i + 1], fa) * arcWidthMul;
                        float wb = Mth.lerp(widths[i], widths[i + 1], fb) * arcWidthMul;
                        float aa = Mth.lerp(alphas[i], alphas[i + 1], fa) * arcAlphaMul;
                        float ab = Mth.lerp(alphas[i], alphas[i + 1], fb) * arcAlphaMul;

                        int cr = (int) Mth.lerp(fa, r0, r1);
                        int cg = (int) Mth.lerp(fa, g0, g1);
                        int cb = (int) Mth.lerp(fa, b0, b1);
                        int dr = (int) Mth.lerp(fb, r0, r1);
                        int dg = (int) Mth.lerp(fb, g0, g1);
                        int db = (int) Mth.lerp(fb, b0, b1);

                        // 十字 quad 1（沿 right 方向展开）
                        Vec3 aL = pa.add(segRight.scale(-wa));
                        Vec3 aR = pa.add(segRight.scale( wa));
                        Vec3 bL = pb.add(segRight.scale(-wb));
                        Vec3 bR = pb.add(segRight.scale( wb));
                        addVertex(consumer, matrix, normal, aL, cr, cg, cb, (int)(aa * 200F), 0f, 0f);
                        addVertex(consumer, matrix, normal, aR, cr, cg, cb, (int)(aa * 200F), 1f, 0f);
                        addVertex(consumer, matrix, normal, bR, dr, dg, db, (int)(ab * 200F), 1f, 1f);
                        addVertex(consumer, matrix, normal, bL, dr, dg, db, (int)(ab * 200F), 0f, 1f);

                        // 十字 quad 2（沿 up 方向展开）
                        Vec3 aU = pa.add(segUp.scale(-wa));
                        Vec3 aD = pa.add(segUp.scale( wa));
                        Vec3 bU = pb.add(segUp.scale(-wb));
                        Vec3 bD = pb.add(segUp.scale( wb));
                        addVertex(consumer, matrix, normal, aU, cr, cg, cb, (int)(aa * 200F), 0f, 0f);
                        addVertex(consumer, matrix, normal, aD, cr, cg, cb, (int)(aa * 200F), 1f, 0f);
                        addVertex(consumer, matrix, normal, bD, dr, dg, db, (int)(ab * 200F), 1f, 1f);
                        addVertex(consumer, matrix, normal, bU, dr, dg, db, (int)(ab * 200F), 0f, 1f);
                    }
                }
            }
        });
    }

    private static double waveNoise(double px, double py, double pz, double phase, double time) {
        return Math.sin(px * ARC_FREQ_A       + py * (ARC_FREQ_A * 1.4) + pz * (ARC_FREQ_A * 0.8) + phase       + time)       * 0.60
                + Math.sin(px * (ARC_FREQ_A*2.3) - py * (ARC_FREQ_A*1.7) + pz * (ARC_FREQ_A*2.1) + phase * 1.7 + time * 1.3) * 0.30
                + Math.sin(px * (ARC_FREQ_A*4.1) + py * (ARC_FREQ_A*3.2) - pz * (ARC_FREQ_A*2.7) + phase * 2.9 + time * 1.9) * 0.15;
    }

    private int getInterpolatedColor(int c1, int c2, int c3, float t) {
        if (t < 0.5F) {
            float u = t / 0.5F;
            return (int)((float)c1 + (float)(c2 - c1) * u);
        } else {
            float u = (t - 0.5F) / 0.5F;
            return (int)((float)c2 + (float)(c3 - c2) * u);
        }
    }

    private void addVertex(VertexConsumer consumer, Matrix4f matrix, Matrix3f normal, Vec3 pos, int r, int g, int b, int a, float u, float v) {
        Vector3f transformedNormal = normal.transform(new Vector3f(0.0F, 1.0F, 0.0F));
        consumer.addVertex(matrix, (float)pos.x, (float)pos.y, (float)pos.z).setColor(r, g, b, a).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(transformedNormal.x, transformedNormal.y, transformedNormal.z);
    }

    public Identifier getTextureLocation(ThunderBallRenderState state) {
        return state.textureLocation;
    }

    public static class ThunderBallRenderState extends EntityRenderState {
        public List<LightningstoneThunderBallEntity.TrailPoint> trailPoints = List.of();
        public int life;
        public int tickCount;
        public int colorI;
        public int colorII;
        public int colorIII;
        public double xOld;
        public double yOld;
        public double zOld;
        public double x;
        public double y;
        public double z;
        public float bbHeight;
        public Identifier textureLocation;
    }
}
