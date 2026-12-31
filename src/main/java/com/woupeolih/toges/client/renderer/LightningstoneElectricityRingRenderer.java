package com.woupeolih.toges.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.entity.projectile.LightningstoneElectricityRingEntity;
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
import net.neoforged.api.distmarker.Dist;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * 26.4.1 RenderPearl：环状电弧的立即模式顶点改由 {@code submitCustomGeometry} 提交；
 * 旧 {@code render()} 里直接读实体的 life/颜色/贴图，现在在 {@code extractRenderState} 快照进
 * {@link RingRenderState}。三个发光层的 RenderType 与旧版一致（glowDoubleSidedLightningAdd /
 * glowDoubleSidedLightning）。
 */
public class LightningstoneElectricityRingRenderer<T extends LightningstoneElectricityRingEntity> extends EntityRenderer<T, LightningstoneElectricityRingRenderer.RingRenderState> {
    private static final Identifier GLOW_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/projectiles/ray.png");
    private static final int SEGMENTS = 48;
    private static final int TUBE_SEGMENTS = 16;
    private static final float RADIUS_SCALE = 0.8F;
    private static final float TUBE_RADIUS = 0.075F;
    // 26.4: old Mth.clamp tolerated min>max and effectively used WAVE_COUNT*8 (1024) segments;
    // Math.clamp rejects an inverted range, so keep the old effective resolution while clamping validly.
    private static final int MAX_SEGMENTS = 1024;
    private static final int LIGHT = 15728880;

    //波浪参数
    private static final int WAVE_COUNT = 128;
    private static final float WAVE_AMPLITUDE = 0.01F;
    private static final float WAVE_SPEED = 0.25F;
    private static final boolean WAVE_VERTICAL = false;

    private static final float[] TUBE_COS = new float[TUBE_SEGMENTS + 1];
    private static final float[] TUBE_SIN = new float[TUBE_SEGMENTS + 1];

    static {
        for (int j = 0; j <= TUBE_SEGMENTS; j++) {
            float phi = (float) j / (float) TUBE_SEGMENTS * Mth.TWO_PI;
            TUBE_COS[j] = Mth.cos(phi);
            TUBE_SIN[j] = Mth.sin(phi);
        }
    }

    private final int[] tubeR = new int[TUBE_SEGMENTS + 1];
    private final int[] tubeG = new int[TUBE_SEGMENTS + 1];
    private final int[] tubeB = new int[TUBE_SEGMENTS + 1];

    // 复用的临时数组，避免每帧 new
    private final float[] path0 = new float[6];   // 0..2 位置, 3..5 归一化切线
    private final float[] path1 = new float[6];
    private final float[] width0 = new float[3];  // 归一化宽度方向
    private final float[] width1 = new float[3];

    public LightningstoneElectricityRingRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public RingRenderState createRenderState() {
        return new RingRenderState();
    }

    @Override
    public void extractRenderState(T entity, RingRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.life = entity.life;
        state.maxLife = entity.getMaxLife();
        state.colorInner = entity.beamLightI();
        state.colorMiddle = entity.beamLightII();
        state.colorOuter = entity.beamLightIII();
        state.textureLocation = entity.TextureLocation();
    }

    @Override
    protected int getBlockLightLevel(T entity, BlockPos blockPos) {
        return 15;
    }

    @Override
    public void submit(RingRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        poseStack.pushPose();
        this.renderTrail(state, poseStack, submitNodeCollector);
        poseStack.popPose();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }

    private void renderTrail(RingRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
        float partialTicks = state.partialTick;
        float lifeSmooth = state.life + partialTicks;
        float R = lifeSmooth * RADIUS_SCALE;
        if (R <= 0.01F) return;

        float overallFade = 1.0F - (float) state.life / state.maxLife;
        float alpha = Math.min(0.6F, 0.8F * (1.0F - overallFade * 0.7F));
        if (alpha <= 0.0F) return;

        int baseAlpha = (int) (alpha * 200.0F);

        int colorInner = state.colorInner;
        int colorMiddle = state.colorMiddle;
        int colorOuter = state.colorOuter;

        // 波浪相位：让波纹随实体寿命流动
        float phase = lifeSmooth * WAVE_SPEED;

        // 分段数要足够采样到波峰，否则波纹会被“削平”
        int segs = Math.clamp((int) (R * 16.0F), WAVE_COUNT * 8, MAX_SEGMENTS);

        float coreHalf = TUBE_RADIUS * 0.35F;
        float midHalf  = TUBE_RADIUS * 0.70F;
        float glowHalf = TUBE_RADIUS * 1.60F;

        int glowAlpha = (int) (baseAlpha * 0.35F);
        submitNodeCollector.submitCustomGeometry(poseStack, TogesRenderType.glowDoubleSidedLightningAdd(GLOW_LOCATION), (pose, glowAdd) ->
                drawRingRibbon(glowAdd, pose.pose(), pose.normal(), segs, R, glowHalf, colorOuter, glowAlpha, phase));

        int midAlpha = (int) (baseAlpha * 0.75F);
        submitNodeCollector.submitCustomGeometry(poseStack, TogesRenderType.glowDoubleSidedLightning(GLOW_LOCATION), (pose, glowMid) ->
                drawRingRibbon(glowMid, pose.pose(), pose.normal(), segs, R, midHalf, colorMiddle, midAlpha, phase));

        submitNodeCollector.submitCustomGeometry(poseStack, TogesRenderType.glowDoubleSidedLightning(GLOW_LOCATION), (pose, core) ->
                drawRingRibbon(core, pose.pose(), pose.normal(), segs, R, coreHalf, colorInner, baseAlpha, phase));
    }

    private void drawRingRibbon(VertexConsumer consumer, Matrix4f matrix, Matrix3f normal,
                                int segs, float radius, float halfWidth,
                                int color, int alpha, float phase) {
        int r = color >> 16 & 255;
        int g = color >> 8 & 255;
        int b = color & 255;

        for (int i = 0; i < segs; i++) {
            float t0 = (float) i / (float) segs;
            float t1 = (float) (i + 1) / (float) segs;
            float th0 = t0 * Mth.TWO_PI;
            float th1 = t1 * Mth.TWO_PI;

            // 两个互相正交的薄片（沿 Y 轴展开 + 沿径向展开）
            addRibbonQuad(consumer, matrix, normal, radius, halfWidth,
                    th0, th1, false, phase, r, g, b, alpha, t0, t1);

            addRibbonQuad(consumer, matrix, normal, radius, halfWidth,
                    th0, th1, true, phase, r, g, b, alpha, t0, t1);
        }
    }

    private void addRibbonQuad(VertexConsumer consumer, Matrix4f matrix, Matrix3f normal,
                               float radius, float halfWidth,
                               float th0, float th1, boolean radialWidth, float phase,
                               int r, int g, int b, int alpha,
                               float u0, float u1) {
        // 采样波浪曲线两端：位置 + 切线
        sampleWavePath(th0, radius, phase, path0);
        sampleWavePath(th1, radius, phase, path1);
        normalizeVec3(path0, 3);
        normalizeVec3(path1, 3);

        // 与切线正交的宽度方向
        computeWidth(th0, radialWidth, path0, width0);
        computeWidth(th1, radialWidth, path1, width1);

        float x0 = path0[0], y0 = path0[1], z0 = path0[2];
        float x1 = path1[0], y1 = path1[1], z1 = path1[2];

        float ax0 = x0 + width0[0] * halfWidth;
        float ay0 = y0 + width0[1] * halfWidth;
        float az0 = z0 + width0[2] * halfWidth;

        float bx0 = x0 - width0[0] * halfWidth;
        float by0 = y0 - width0[1] * halfWidth;
        float bz0 = z0 - width0[2] * halfWidth;

        float ax1 = x1 + width1[0] * halfWidth;
        float ay1 = y1 + width1[1] * halfWidth;
        float az1 = z1 + width1[2] * halfWidth;

        float bx1 = x1 - width1[0] * halfWidth;
        float by1 = y1 - width1[1] * halfWidth;
        float bz1 = z1 - width1[2] * halfWidth;

        // 法线 = 切线 × 宽度方向
        float tx = path0[3], ty = path0[4], tz = path0[5];
        float wx = width0[0], wy = width0[1], wz = width0[2];

        float nx = ty * wz - tz * wy;
        float ny = tz * wx - tx * wz;
        float nz = tx * wy - ty * wx;

        float len = Mth.sqrt(nx * nx + ny * ny + nz * nz);
        if (len < 1.0E-5F) {
            nx = 0.0F;
            ny = 1.0F;
            nz = 0.0F;
        } else {
            nx /= len;
            ny /= len;
            nz /= len;
        }

        addVertex(consumer, matrix, normal, ax0, ay0, az0, nx, ny, nz,
                r, g, b, alpha, u0, 0.0F);
        addVertex(consumer, matrix, normal, bx0, by0, bz0, nx, ny, nz,
                r, g, b, alpha, u0, 1.0F);
        addVertex(consumer, matrix, normal, bx1, by1, bz1, nx, ny, nz,
                r, g, b, alpha, u1, 1.0F);
        addVertex(consumer, matrix, normal, ax1, ay1, az1, nx, ny, nz,
                r, g, b, alpha, u1, 0.0F);
    }

    private static void sampleWavePath(float theta, float radius, float phase, float[] out) {
        float a = (float) WAVE_COUNT * theta + phase;
        float s = Mth.sin(a);
        float c = Mth.cos(a);
        float ct = Mth.cos(theta);
        float st = Mth.sin(theta);

        if (WAVE_VERTICAL) {
            // Y 轴上下起伏：环的平面轮廓仍是圆，但高度随角度波动
            float dy = radius * WAVE_AMPLITUDE * (float) WAVE_COUNT * c; // dY/dθ
            out[0] = radius * ct;
            out[1] = radius * WAVE_AMPLITUDE * s;
            out[2] = radius * st;
            out[3] = -radius * st;
            out[4] = dy;
            out[5] = radius * ct;
        } else {
            // 半径随角度做正弦调制：圆环变成波浪/花瓣形
            float rr = radius * (1.0F + WAVE_AMPLITUDE * s);
            float dr = radius * WAVE_AMPLITUDE * (float) WAVE_COUNT * c; // dr/dθ
            out[0] = rr * ct;
            out[1] = 0.0F;
            out[2] = rr * st;
            out[3] = dr * ct - rr * st;
            out[4] = 0.0F;
            out[5] = dr * st + rr * ct;
        }
    }

    private static void computeWidth(float theta, boolean radialWidth, float[] path, float[] out) {
        float tx = path[3], ty = path[4], tz = path[5];
        float wx, wy, wz;

        if (radialWidth) {
            wx = Mth.cos(theta);
            wy = 0.0F;
            wz = Mth.sin(theta);
        } else {
            wx = 0.0F;
            wy = 1.0F;
            wz = 0.0F;
        }

        float dot = wx * tx + wy * ty + wz * tz;
        wx -= dot * tx;
        wy -= dot * ty;
        wz -= dot * tz;

        float len = Mth.sqrt(wx * wx + wy * wy + wz * wz);
        if (len < 1.0E-5F) {
            // 退化兜底
            wx = ty; wy = -tx; wz = 0.0F;
            len = Mth.sqrt(wx * wx + wy * wy + wz * wz);
            if (len < 1.0E-5F) {
                wx = 1.0F; wy = 0.0F; wz = 0.0F; len = 1.0F;
            }
        }
        out[0] = wx / len;
        out[1] = wy / len;
        out[2] = wz / len;
    }

    private static void normalizeVec3(float[] v, int offset) {
        float x = v[offset], y = v[offset + 1], z = v[offset + 2];
        float len = Mth.sqrt(x * x + y * y + z * z);
        if (len < 1.0E-5F) {
            v[offset] = 0.0F;
            v[offset + 1] = 1.0F;
            v[offset + 2] = 0.0F;
        } else {
            v[offset] = x / len;
            v[offset + 1] = y / len;
            v[offset + 2] = z / len;
        }
    }

    private void addVertex(VertexConsumer consumer, Matrix4f matrix, Matrix3f normal,
                           float x, float y, float z,
                           float nx, float ny, float nz,
                           int r, int g, int b, int alpha, float u, float v) {
        Vector3f transformedNormal = normal.transform(new Vector3f(nx, ny, nz));
        consumer.addVertex(matrix, x, y, z)
                .setColor(r, g, b, alpha)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LIGHT)
                .setNormal(transformedNormal.x, transformedNormal.y, transformedNormal.z);
    }

    public Identifier getTextureLocation(RingRenderState state) {
        return state.textureLocation;
    }

    public static class RingRenderState extends EntityRenderState {
        public int life;
        public int maxLife;
        public int colorInner;
        public int colorMiddle;
        public int colorOuter;
        public Identifier textureLocation;
    }
}
