package com.woupeolih.toges.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.entity.projectile.LightningstoneBeamEntity;
import com.woupeolih.toges.init.TogesRenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * 26.4.1 RenderPearl 移植说明：
 * <ul>
 *   <li>旧 {@code render()} 内部的平滑进度更新（self/target progress）搬到
 *       {@link #extractRenderState}，并把 target/进度/生命周期/坐标/尺寸/贴图/光柱缩放
 *       快照进 {@link BeamRenderState}。</li>
 *   <li>所有立即模式几何（光束核心、环绕带、火花、原点射线、端点光球、顶焰、玩家方块）
 *       都用 {@code SubmitNodeCollector#submitCustomGeometry(poseStack, RenderType, (pose, consumer) -> ...)}
 *       提交；顶点仍用 {@code consumer.addVertex(matrix, ...)} + setColor/setUv/setOverlay/setLight/setNormal。</li>
 *   <li>旧的多缓冲选择（glow overlay / glow / ...）变成对每个层各调用一次 submitCustomGeometry，
 *       对应的 {@link TogesRenderType} 仍保留旧的混合/深度（LIGHTNING = SRC_ALPHA,ONE；overlay 不做深度测试）。</li>
 * </ul>
 */
public class LightningstoneBeamRenderer<T extends LightningstoneBeamEntity> extends EntityRenderer<T, LightningstoneBeamRenderer.BeamRenderState> {
    private static final Identifier TEXTURE_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/projectiles/lightningstone_beam.png");

    public LightningstoneBeamRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public BeamRenderState createRenderState() {
        return new BeamRenderState();
    }

    @Override
    public void extractRenderState(T t, BeamRenderState state, float partialTick) {
        super.extractRenderState(t, state, partialTick);

        float targetX = t.getTargetX();
        float targetY = t.getTargetY();
        float targetZ = t.getTargetZ();
        float selfX = (float) t.getX();
        float selfY = (float) t.getY();
        float selfZ = (float) t.getZ();
        if (t.renderInitialized && t.life >= 10) {
            t.selfXProgress = selfX;
            t.selfYProgress = selfY;
            t.selfZProgress = selfZ;
            float targetSmooth = 0.35F;
            t.targetXProgress = Mth.lerp(targetSmooth, t.targetXProgress, targetX);
            t.targetYProgress = Mth.lerp(targetSmooth, t.targetYProgress, targetY);
            t.targetZProgress = Mth.lerp(targetSmooth, t.targetZProgress, targetZ);
        } else {
            t.selfXProgress = selfX;
            t.selfYProgress = selfY;
            t.selfZProgress = selfZ;
            t.targetXProgress = targetX;
            t.targetYProgress = targetY;
            t.targetZProgress = targetZ;
            t.renderInitialized = true;
        }

        state.selfXProgress = t.selfXProgress;
        state.selfYProgress = t.selfYProgress;
        state.selfZProgress = t.selfZProgress;
        state.targetXProgress = t.targetXProgress;
        state.targetYProgress = t.targetYProgress;
        state.targetZProgress = t.targetZProgress;
        state.xo = t.xo;
        state.yo = t.yo;
        state.zo = t.zo;
        state.tickCount = t.tickCount;
        state.bbHeight = t.getBbHeight();
        state.entityId = t.getId();
        state.beamScale = t.getBeamScale();
        state.beamLocation = t.getBeamLocation();
    }

    @Override
    public void submit(BeamRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        if (state.tickCount > 3) {
            float partialTick = state.partialTick;
            float startX = Mth.lerp(partialTick, (float) state.xo, state.selfXProgress);
            float startY = Mth.lerp(partialTick, (float) state.yo, state.selfYProgress);
            float startZ = Mth.lerp(partialTick, (float) state.zo, state.selfZProgress);
            float f13 = state.targetXProgress - startX;
            float f14 = state.targetYProgress - startY;
            float f15 = state.targetZProgress - startZ;
            poseStack.pushPose();
            poseStack.translate(0.0F, state.bbHeight / 2.0F, 0.0F);
            this.renderLightLock(state, f13, f14, f15, partialTick, state.tickCount, poseStack, submitNodeCollector, state.lightCoords);
            poseStack.popPose();
            super.submit(state, poseStack, submitNodeCollector, camera);
        }
    }

    public Identifier getTextureLocation(BeamRenderState state) {
        return TEXTURE_LOCATION;
    }

    private static Quaternionf rotationBetween(Vector3f from, Vector3f to) {
        Vector3f f = (new Vector3f(from)).normalize();
        Vector3f t = (new Vector3f(to)).normalize();
        float dot = f.dot(t);
        if (dot > 0.999999F) {
            return new Quaternionf();
        } else if (dot < -0.999999F) {
            Vector3f axis = (new Vector3f(1.0F, 0.0F, 0.0F)).cross(f);
            if (axis.lengthSquared() < 1.0E-6F) {
                axis = (new Vector3f(0.0F, 1.0F, 0.0F)).cross(f);
            }

            axis.normalize();
            return (new Quaternionf()).fromAxisAngleRad(axis.x(), axis.y(), axis.z(), (float)Math.PI);
        } else {
            return (new Quaternionf()).rotationTo(f, t);
        }
    }

    public void renderLightLock(BeamRenderState state, float f, float f2, float f3, float f4, int n, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n2) {
        float totalDistance = Mth.sqrt(f * f + f2 * f2 + f3 * f3);
        poseStack.pushPose();
        Vector3f dir = new Vector3f(f, f2, f3);
        if (dir.lengthSquared() > 1.0E-6F) {
            dir.normalize();
            Vector3f zAxis = new Vector3f(0.0F, 0.0F, 1.0F);
            Quaternionf rot = rotationBetween(zAxis, dir);
            poseStack.rotate(rot);
        }

        Identifier tex = state.beamLocation;
        float widthMul = state.beamScale;
        this.renderBeamCore(tex, f4, n, poseStack, submitNodeCollector, n2, totalDistance, widthMul);
        if (totalDistance < 0.05F) {
            poseStack.popPose();
        } else {
            float time = (float)n + f4;
            int seed = state.entityId;
            this.renderOrbitingBands(tex, time, seed, poseStack, submitNodeCollector, n2, totalDistance, widthMul);
            this.renderSparkles(tex, time, seed, poseStack, submitNodeCollector, n2, totalDistance, widthMul);
            this.renderOriginRays(tex, time, seed, poseStack, submitNodeCollector, n2, totalDistance, widthMul);
            this.renderPlayerCube(tex, time, seed, poseStack, submitNodeCollector, n2, totalDistance, widthMul);
            this.renderEndpointOrb(state, tex, time, seed, poseStack, submitNodeCollector, n2, totalDistance, widthMul);
            this.renderTopFlare(tex, time, seed, poseStack, submitNodeCollector, n2, totalDistance);
            this.renderTopFlareSelf(state, tex, time, seed, poseStack, submitNodeCollector, n2, totalDistance);
            poseStack.popPose();
        }
    }

    private void renderBeamCore(Identifier tex, float f4, int n, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, float totalDistance, float widthMul) {
        float uvBottom = 0.0F - ((float)n + f4) * 0.01F;
        float uvTop = totalDistance / 32.0F - ((float)n + f4) * 0.01F;
        float beamWidth = 0.15F * widthMul;
        float halfWidth = beamWidth / 2.0F;

        for(boolean glow : new boolean[]{true, false}) {
            int a = glow ? 20 : 255;
            net.minecraft.client.renderer.rendertype.RenderType renderType = glow ? TogesRenderType.glowDoubleSidedLightningOverlay(tex) : TogesRenderType.glowDoubleSided(tex);
            submitNodeCollector.submitCustomGeometry(poseStack, renderType, (pose, consumer) -> {
                Matrix4f matrix4f = pose.pose();
                Matrix3f matrix3f = pose.normal();
                Vector3f fixedNormal = new Vector3f(0.0F, 0.0F, 1.0F);
                addQuad(consumer, matrix4f, matrix3f, fixedNormal, light, -halfWidth, -halfWidth, totalDistance, 0.0F, 0.0F, halfWidth, -halfWidth, totalDistance, 1.0F, 0.0F, halfWidth, halfWidth, totalDistance, 1.0F, 1.0F, -halfWidth, halfWidth, totalDistance, 0.0F, 1.0F, 145, 160, 241, a);
                addQuad(consumer, matrix4f, matrix3f, fixedNormal, light, -halfWidth, halfWidth, 0.0F, 0.0F, 1.0F, halfWidth, halfWidth, 0.0F, 1.0F, 1.0F, halfWidth, -halfWidth, 0.0F, 1.0F, 0.0F, -halfWidth, -halfWidth, 0.0F, 0.0F, 0.0F, 145, 160, 241, a);
                addQuad(consumer, matrix4f, matrix3f, fixedNormal, light, -halfWidth, halfWidth, 0.0F, 0.0F, uvBottom, halfWidth, halfWidth, 0.0F, 1.0F, uvBottom, halfWidth, halfWidth, totalDistance, 1.0F, uvTop, -halfWidth, halfWidth, totalDistance, 0.0F, uvTop, 126, 136, 233, a);
                addQuad(consumer, matrix4f, matrix3f, fixedNormal, light, -halfWidth, -halfWidth, totalDistance, 0.0F, uvTop, halfWidth, -halfWidth, totalDistance, 1.0F, uvTop, halfWidth, -halfWidth, 0.0F, 1.0F, uvBottom, -halfWidth, -halfWidth, 0.0F, 0.0F, uvBottom, 126, 136, 233, a);
                addQuad(consumer, matrix4f, matrix3f, fixedNormal, light, -halfWidth, -halfWidth, totalDistance, 0.0F, uvTop, -halfWidth, -halfWidth, 0.0F, 0.0F, uvBottom, -halfWidth, halfWidth, 0.0F, 1.0F, uvBottom, -halfWidth, halfWidth, totalDistance, 1.0F, uvTop, 87, 86, 218, a);
                addQuad(consumer, matrix4f, matrix3f, fixedNormal, light, halfWidth, -halfWidth, 0.0F, 0.0F, uvBottom, halfWidth, -halfWidth, totalDistance, 0.0F, uvTop, halfWidth, halfWidth, totalDistance, 1.0F, uvTop, halfWidth, halfWidth, 0.0F, 1.0F, uvBottom, 87, 86, 218, a);
            });
        }
    }

    private void renderOrbitingBands(Identifier tex, float time, int seed, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, float totalDistance, float widthMul) {
        int strandCount = 2;
        int segments = 24;
        float drillSpeed = 0.15F;
        float maxTwist = ((float)Math.PI * 2F);
        float wrapRadius = 0.22F * widthMul;
        float bandHalfWidth = 0.045F * widthMul;

        submitNodeCollector.submitCustomGeometry(poseStack, TogesRenderType.glowDoubleSidedLightningOverlay(tex), (pose, consumer) -> {
            Matrix4f matrix = pose.pose();
            Matrix3f normal = pose.normal();

            for(int s = 0; s < strandCount; ++s) {
                float strandPhase = (float)s * (float)Math.PI;
                boolean blueBand = s == 0;
                Vec3[] leftPoints = new Vec3[segments + 1];
                Vec3[] rightPoints = new Vec3[segments + 1];
                int[] rr = new int[segments + 1];
                int[] gg = new int[segments + 1];
                int[] bb = new int[segments + 1];
                int[] aa = new int[segments + 1];

                for(int i = 0; i <= segments; ++i) {
                    float progress = (float)i / (float)segments;
                    float z = progress * totalDistance;
                    float angle = time * drillSpeed + progress * maxTwist + strandPhase + (float)seed * 0.1F;
                    float wobble = 0.08F * Mth.sin(time * 0.3F + progress * 6.0F + (float)s);
                    float currentRadius = wrapRadius * (1.0F + wobble);
                    float cos = Mth.cos(angle);
                    float sin = Mth.sin(angle);
                    Vec3 point = new Vec3( (cos * currentRadius),  (sin * currentRadius),  z);
                    Vec3 tangent = (new Vec3( (-sin),  cos,  0.0F)).normalize();
                    leftPoints[i] = point.add(tangent.scale( (-bandHalfWidth)));
                    rightPoints[i] = point.add(tangent.scale( bandHalfWidth));
                    if (blueBand) {
                        rr[i] = (int)Mth.lerp(progress, 54.0F, 40.0F);
                        gg[i] = (int)Mth.lerp(progress, 10.0F, 0.0F);
                        bb[i] = (int)Mth.lerp(progress, 182.0F, 156.0F);
                    } else {
                        rr[i] = (int)Mth.lerp(progress, 86.0F, 207.0F);
                        gg[i] = (int)Mth.lerp(progress, 87.0F, 214.0F);
                        bb[i] = (int)Mth.lerp(progress, 193.0F, 249.0F);
                    }

                    float alpha = 0.9F * (0.5F + 0.5F * Mth.sin(progress * (float)Math.PI));
                    aa[i] = (int)Math.clamp(alpha * 255.0F, 30.0F, 230.0F);
                }

                for(int i = 0; i < segments; ++i) {
                    float u0 = (float)i / (float)segments;
                    float u1 = (float)(i + 1) / (float)segments;
                    addDoubleSidedQuad(consumer, matrix, normal, light, leftPoints[i], rr[i], gg[i], bb[i], aa[i], u0, 0.0F, rightPoints[i], rr[i], gg[i], bb[i], aa[i], u0, 1.0F, rightPoints[i + 1], rr[i + 1], gg[i + 1], bb[i + 1], aa[i + 1], u1, 1.0F, leftPoints[i + 1], rr[i + 1], gg[i + 1], bb[i + 1], aa[i + 1], u1, 0.0F);
                }
            }
        });
    }

    private void renderSparkles(Identifier tex, float time, int seed, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, float totalDistance, float widthMul) {
        int sparkCount = 18;
        float cycleLength = 32.0F;

        submitNodeCollector.submitCustomGeometry(poseStack, TogesRenderType.glowDoubleSidedLightningOverlay(tex), (pose, consumer) -> {
            Matrix4f matrix = pose.pose();
            Matrix3f normal = pose.normal();

            for(int i = 0; i < sparkCount; ++i) {
                float s = (float)i * 63.117F + (float)seed * 9.31F;
                float cycleOffset = hash(s) * cycleLength;
                float localTime = (time + cycleOffset) % cycleLength;
                float riseProgress = localTime / cycleLength;
                float height = riseProgress * totalDistance;
                float angle = hash(s + 1.0F) * ((float)Math.PI * 2F) + time * (0.1F + hash(s + 2.0F) * 0.08F);
                float radius = (0.06F + hash(s + 3.0F) * 0.1F) * widthMul;
                float x = Mth.cos(angle) * radius;
                float y = Mth.sin(angle) * radius;
                float size = (0.03F + hash(s + 4.0F) * 0.02F) * widthMul;
                float fadeIn = Math.clamp(riseProgress * 8.0F, 0.0F, 1.0F);
                float fadeOut = Math.clamp((1.0F - riseProgress) * 4.0F, 0.0F, 1.0F);
                int alpha = (int)(200.0F * fadeIn * fadeOut);
                if (alpha > 2) {
                    int r = (int)Mth.lerp(hash(s + 6.0F), 150.0F, 190.0F);
                    int g = (int)Mth.lerp(hash(s + 6.0F), 170.0F, 220.0F);
                    int b = 255;
                    Vec3 center = new Vec3( x,  y,  height);
                    float sparkAngle = hash(s + 5.0F) * (float)Math.PI;
                    Vec3 right = (new Vec3( Mth.cos(sparkAngle),  Mth.sin(sparkAngle),  0.0F)).scale( size);
                    Vec3 up = new Vec3( 0.0F,  0.0F,  size);
                    Vec3 v0 = center.subtract(right).subtract(up);
                    Vec3 v1 = center.add(right).subtract(up);
                    Vec3 v2 = center.add(right).add(up);
                    Vec3 v3 = center.subtract(right).add(up);
                    addVertex(consumer, matrix, normal, v0, r, g, b, alpha, 0.0F, 0.0F, light);
                    addVertex(consumer, matrix, normal, v1, r, g, b, alpha, 1.0F, 0.0F, light);
                    addVertex(consumer, matrix, normal, v2, r, g, b, alpha, 1.0F, 1.0F, light);
                    addVertex(consumer, matrix, normal, v3, r, g, b, alpha, 0.0F, 1.0F, light);
                }
            }
        });
    }

    private void renderOriginRays(Identifier tex, float time, int seed, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, float totalDistance, float widthMul) {
        int rayCount = 10;
        float spin = time * 0.04F;
        float maxRayLength = Math.min(3.5F, totalDistance * 0.6F) * widthMul;

        submitNodeCollector.submitCustomGeometry(poseStack, TogesRenderType.glowDoubleSidedLightningOverlay(tex), (pose, consumer) -> {
            Matrix4f matrix = pose.pose();
            Matrix3f normal = pose.normal();
            Vec3 origin = new Vec3( 0.0F,  0.0F,  0.0F);

            for(int i = 0; i < rayCount; ++i) {
                float angle = (float)((double)(i * 2) * Math.PI / (double)rayCount) + spin + hash((float)(seed + i)) * 0.5F;
                float flick = 0.5F + 0.5F * Mth.sin(time * 0.25F + (float)i * 2.1F + (float)seed);
                float rayLength = maxRayLength * (0.55F + 0.45F * flick);
                float rayHalfWidth = 0.02F * widthMul;
                Vec3 outDir = (new Vec3( Mth.cos(angle),  Mth.sin(angle),  -0.15F)).normalize();
                Vec3 tip = origin.add(outDir.scale( rayLength));
                Vec3 perp = (new Vec3( (-Mth.sin(angle)),  Mth.cos(angle),  0.0F)).scale( rayHalfWidth);
                Vec3 v0 = origin.subtract(perp);
                Vec3 v1 = origin.add(perp);
                int alphaBase = (int)(70.0F * (0.6F + 0.4F * flick));
                addVertex(consumer, matrix, normal, v0, 150, 100, 255, alphaBase, 0.0F, 0.0F, light);
                addVertex(consumer, matrix, normal, v1, 150, 100, 255, alphaBase, 1.0F, 0.0F, light);
                addVertex(consumer, matrix, normal, tip, 210, 230, 255, 0, 0.5F, 1.0F, light);
                addVertex(consumer, matrix, normal, tip, 210, 230, 255, 0, 0.5F, 1.0F, light);
            }
        });
    }

    private void renderEndpointOrb(BeamRenderState state, Identifier tex, float time, int seed, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, float totalDistance, float widthMul) {
        float pulse = 1.0F + 0.08F * Mth.sin(time * 0.4F + (float)seed);
        float coreSize = 0.22F * widthMul * pulse * state.beamScale / 1.5F;

        submitNodeCollector.submitCustomGeometry(poseStack, TogesRenderType.glowDoubleSidedLightningOverlay(tex), (pose, consumer) -> {
            Matrix4f matrix = pose.pose();
            Matrix3f normal = pose.normal();

            int coreAlpha = 220;
            Vec3 c = new Vec3( 0.0F,  0.0F,  (totalDistance - 0.06F));
            Vec3 rgt = new Vec3( coreSize,  0.0F,  0.0F);
            Vec3 upv = new Vec3( 0.0F,  coreSize,  0.0F);
            addVertex(consumer, matrix, normal, c.subtract(rgt).subtract(upv), 235, 245, 255, coreAlpha, 0.0F, 0.0F, light);
            addVertex(consumer, matrix, normal, c.add(rgt).subtract(upv), 235, 245, 255, coreAlpha, 1.0F, 0.0F, light);
            addVertex(consumer, matrix, normal, c.add(rgt).add(upv), 235, 245, 255, coreAlpha, 1.0F, 1.0F, light);
            addVertex(consumer, matrix, normal, c.subtract(rgt).add(upv), 235, 245, 255, coreAlpha, 0.0F, 1.0F, light);
            float haloSize = coreSize * 1.9F;
            Vec3 rgt2 = new Vec3( haloSize,  0.0F,  0.0F);
            Vec3 upv2 = new Vec3( 0.0F,  haloSize,  0.0F);
            int haloAlpha = 150;
            addVertex(consumer, matrix, normal, c.subtract(rgt2).subtract(upv2), 140, 110, 255, haloAlpha, 0.0F, 0.0F, light);
            addVertex(consumer, matrix, normal, c.add(rgt2).subtract(upv2), 140, 110, 255, haloAlpha, 1.0F, 0.0F, light);
            addVertex(consumer, matrix, normal, c.add(rgt2).add(upv2), 140, 110, 255, haloAlpha, 1.0F, 1.0F, light);
            addVertex(consumer, matrix, normal, c.subtract(rgt2).add(upv2), 140, 110, 255, haloAlpha, 0.0F, 1.0F, light);
        });
    }

    private void renderTopFlare(Identifier tex, float time, int seed, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, float totalDistance) {
        int petals = 7;
        float spin = time * 0.09F;

        submitNodeCollector.submitCustomGeometry(poseStack, TogesRenderType.glowDoubleSidedLightningOverlay(tex), (pose, consumer) -> {
            Matrix4f matrix = pose.pose();
            Matrix3f normal = pose.normal();

            for(int i = 0; i < petals; ++i) {
                float angle = (float)((double)(i * 2) * Math.PI / (double)petals) + spin;
                float flick = 0.15F * Mth.sin(time * 0.5F + (float)i * 1.7F + (float)seed);
                float petalLength = 0.28F + flick;
                float petalWidth = 0.05F;
                Vec3 base = new Vec3( 0.0F,  0.0F,  0.0F);
                Vec3 dirOut = (new Vec3( Mth.cos(angle),  Mth.sin(angle),  0.35F)).normalize();
                Vec3 tip = base.add(dirOut.scale( petalLength));
                Vec3 perp = (new Vec3( (-Mth.sin(angle)),  Mth.cos(angle),  0.0F)).scale( petalWidth);
                Vec3 v0 = base.subtract(perp);
                Vec3 v1 = base.add(perp);
                int alphaBase = 200;
                int alphaTip = 30;
                addVertex(consumer, matrix, normal, v0, 120, 80, 255, alphaBase, 0.0F, 0.0F, light);
                addVertex(consumer, matrix, normal, v1, 120, 80, 255, alphaBase, 1.0F, 0.0F, light);
                addVertex(consumer, matrix, normal, tip, 200, 220, 255, alphaTip, 0.5F, 1.0F, light);
                addVertex(consumer, matrix, normal, tip, 200, 220, 255, alphaTip, 0.5F, 1.0F, light);
            }

            float coreSize = 0.1F;
            int coreAlpha = 180;
            Vec3 c = new Vec3( 0.0F,  0.0F,  0.0F);
            Vec3 rgt = new Vec3( coreSize,  0.0F,  0.0F);
            Vec3 upv = new Vec3( 0.0F,  coreSize,  0.0F);
            addVertex(consumer, matrix, normal, c.subtract(rgt).subtract(upv), 220, 230, 255, coreAlpha, 0.0F, 0.0F, light);
            addVertex(consumer, matrix, normal, c.add(rgt).subtract(upv), 220, 230, 255, coreAlpha, 1.0F, 0.0F, light);
            addVertex(consumer, matrix, normal, c.add(rgt).add(upv), 160, 180, 255, (int)((float)coreAlpha * 0.5F), 1.0F, 1.0F, light);
            addVertex(consumer, matrix, normal, c.subtract(rgt).add(upv), 160, 180, 255, (int)((float)coreAlpha * 0.5F), 0.0F, 1.0F, light);
        });
    }

    private void renderTopFlareSelf(BeamRenderState state, Identifier tex, float time, int seed, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, float totalDistance) {
        int petals = 7;
        float spin = time * 0.09F;
        float flareScale = 2.0F * state.beamScale;
        float selfZ = totalDistance - 0.28F;

        submitNodeCollector.submitCustomGeometry(poseStack, TogesRenderType.glowDoubleSidedLightningOverlay(tex), (pose, consumer) -> {
            Matrix4f matrix = pose.pose();
            Matrix3f normal = pose.normal();

            for(int i = 0; i < petals; ++i) {
                float angle = (float)((double)(i * 2) * Math.PI / (double)petals) + spin;
                float flick = 0.4F * Mth.sin(time * 0.5F + (float)i * 1.7F + (float)seed);
                float petalLength = (1.2F + flick) * flareScale;
                float petalWidth = 0.16F * flareScale;
                Vec3 base = new Vec3( 0.0F,  0.0F,  selfZ);
                Vec3 dirOut = (new Vec3( Mth.cos(angle),  Mth.sin(angle),  -0.35F)).normalize();
                Vec3 tip = base.add(dirOut.scale( petalLength));
                Vec3 perp = (new Vec3( (-Mth.sin(angle)),  Mth.cos(angle),  0.0F)).scale( petalWidth);
                Vec3 v0 = base.subtract(perp);
                Vec3 v1 = base.add(perp);
                int alphaBase = 220;
                int alphaTip = 40;
                addVertex(consumer, matrix, normal, v0, 120, 80, 255, alphaBase, 0.0F, 0.0F, light);
                addVertex(consumer, matrix, normal, v1, 120, 80, 255, alphaBase, 1.0F, 0.0F, light);
                addVertex(consumer, matrix, normal, tip, 200, 220, 255, alphaTip, 0.5F, 1.0F, light);
                addVertex(consumer, matrix, normal, tip, 200, 220, 255, alphaTip, 0.5F, 1.0F, light);
            }

            float coreSize = 0.3F * flareScale;
            int coreAlpha = 220;
            Vec3 c = new Vec3(0.0F, 0.0F, selfZ);
            Vec3 rgt = new Vec3(coreSize, 0.0F, 0.0F);
            Vec3 upv = new Vec3(0.0F,  coreSize,  0.0F);
            addVertex(consumer, matrix, normal, c.subtract(rgt).subtract(upv), 220, 230, 255, coreAlpha, 0.0F, 0.0F, light);
            addVertex(consumer, matrix, normal, c.add(rgt).subtract(upv), 220, 230, 255, coreAlpha, 1.0F, 0.0F, light);
            addVertex(consumer, matrix, normal, c.add(rgt).add(upv), 160, 180, 255, (int)((float)coreAlpha * 0.5F), 1.0F, 1.0F, light);
            addVertex(consumer, matrix, normal, c.subtract(rgt).add(upv), 160, 180, 255, (int)((float)coreAlpha * 0.5F), 0.0F, 1.0F, light);
        });
    }

    private void renderPlayerCube(Identifier tex, float time, int seed, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, float totalDistance, float widthMul) {
        submitNodeCollector.submitCustomGeometry(poseStack, TogesRenderType.glowDoubleSidedLightningOverlay(tex), (pose, consumer) -> {
            Matrix4f matrix = pose.pose();
            Matrix3f normal = pose.normal();
            float size = 0.13F * widthMul;
            float angleY = time * 0.6F + (float)seed * 0.3F;
            float angleX = time * 0.4F + (float)seed * 0.7F;
            Quaternionf spin = (new Quaternionf()).rotateY(angleY).rotateX(angleX);
            float cubeZ = 0.3F;
            Vec3 center = new Vec3( 0.0F,  0.0F,  cubeZ);
            Vector3f[] corners = new Vector3f[8];

            for(int b = 0; b < 8; ++b) {
                float xs = (b & 1) == 0 ? -size : size;
                float ys = (b & 2) == 0 ? -size : size;
                float zs = (b & 4) == 0 ? -size : size;
                Vector3f v = new Vector3f(xs, ys, zs);
                spin.transform(v);
                corners[b] = v;
            }

            int r = 170;
            int g = 190;
            int b2 = 255;
            int a = 170;
            renderCubeFace(consumer, matrix, normal, light, center, corners, 4, 6, 7, 5, r, g, b2, a);
            renderCubeFace(consumer, matrix, normal, light, center, corners, 1, 3, 2, 0, r, g, b2, a);
            renderCubeFace(consumer, matrix, normal, light, center, corners, 2, 3, 7, 6, r, g, b2, a);
            renderCubeFace(consumer, matrix, normal, light, center, corners, 0, 4, 5, 1, r, g, b2, a);
            renderCubeFace(consumer, matrix, normal, light, center, corners, 1, 5, 7, 3, 230, 240, 255, a);
            renderCubeFace(consumer, matrix, normal, light, center, corners, 0, 2, 6, 4, 230, 240, 255, a);
        });
    }

    private static void renderCubeFace(VertexConsumer consumer, Matrix4f matrix, Matrix3f normal, int light, Vec3 center, Vector3f[] corners, int i0, int i1, int i2, int i3, int r, int g, int b, int a) {
        addVertex(consumer, matrix, normal, center.add(new Vec3(corners[i0])), r, g, b, a, 0.0F, 0.0F, light);
        addVertex(consumer, matrix, normal, center.add(new Vec3(corners[i1])), r, g, b, a, 1.0F, 0.0F, light);
        addVertex(consumer, matrix, normal, center.add(new Vec3(corners[i2])), r, g, b, a, 1.0F, 1.0F, light);
        addVertex(consumer, matrix, normal, center.add(new Vec3(corners[i3])), r, g, b, a, 0.0F, 1.0F, light);
    }

    private static void addQuad(VertexConsumer consumer, Matrix4f matrix, Matrix3f normal, Vector3f fixedNormal, int light, float x0, float y0, float z0, float u0, float v0, float x1, float y1, float z1, float u1, float v1, float x2, float y2, float z2, float u2, float v2, float x3, float y3, float z3, float u3, float v3, int r, int g, int b, int a) {
        emitQuad(consumer, matrix, normal, fixedNormal, light, x0, y0, z0, u0, v0, x1, y1, z1, u1, v1, x2, y2, z2, u2, v2, x3, y3, z3, u3, v3, r, g, b, a);
        emitQuad(consumer, matrix, normal, fixedNormal, light, x0, y0, z0, u0, v0, x3, y3, z3, u3, v3, x2, y2, z2, u2, v2, x1, y1, z1, u1, v1, r, g, b, a);
    }

    private static void emitQuad(VertexConsumer consumer, Matrix4f matrix, Matrix3f normal, Vector3f fixedNormal, int light, float x0, float y0, float z0, float u0, float v0, float x1, float y1, float z1, float u1, float v1, float x2, float y2, float z2, float u2, float v2, float x3, float y3, float z3, float u3, float v3, int r, int g, int b, int a) {
        Vector3f transformedNormal = normal.transform(new Vector3f(fixedNormal));
        consumer.addVertex(matrix, x0, y0, z0).setColor(r, g, b, a).setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(transformedNormal.x, transformedNormal.y, transformedNormal.z);
        consumer.addVertex(matrix, x1, y1, z1).setColor(r, g, b, a).setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(transformedNormal.x, transformedNormal.y, transformedNormal.z);
        consumer.addVertex(matrix, x2, y2, z2).setColor(r, g, b, a).setUv(u2, v2).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(transformedNormal.x, transformedNormal.y, transformedNormal.z);
        consumer.addVertex(matrix, x3, y3, z3).setColor(r, g, b, a).setUv(u3, v3).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(transformedNormal.x, transformedNormal.y, transformedNormal.z);
    }

    private static void addDoubleSidedQuad(VertexConsumer consumer, Matrix4f matrix, Matrix3f normal, int light, Vec3 p0, int r0, int g0, int b0, int a0, float u0, float v0, Vec3 p1, int r1, int g1, int b1, int a1, float u1, float v1, Vec3 p2, int r2, int g2, int b2, int a2, float u2, float v2, Vec3 p3, int r3, int g3, int b3, int a3, float u3, float v3) {
        addVertex(consumer, matrix, normal, p0, r0, g0, b0, a0, u0, v0, light);
        addVertex(consumer, matrix, normal, p1, r1, g1, b1, a1, u1, v1, light);
        addVertex(consumer, matrix, normal, p2, r2, g2, b2, a2, u2, v2, light);
        addVertex(consumer, matrix, normal, p3, r3, g3, b3, a3, u3, v3, light);
        addVertex(consumer, matrix, normal, p0, r0, g0, b0, a0, u0, v0, light);
        addVertex(consumer, matrix, normal, p3, r3, g3, b3, a3, u3, v3, light);
        addVertex(consumer, matrix, normal, p2, r2, g2, b2, a2, u2, v2, light);
        addVertex(consumer, matrix, normal, p1, r1, g1, b1, a1, u1, v1, light);
    }

    private static void addVertex(VertexConsumer consumer, Matrix4f matrix, Matrix3f normal, Vec3 pos, int r, int g, int b, int a, float u, float v, int light) {
        Vector3f transformedNormal = normal.transform(new Vector3f(0.0F, 0.0F, 1.0F));
        consumer.addVertex(matrix, (float)pos.x, (float)pos.y, (float)pos.z).setColor(r, g, b, a).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(transformedNormal.x, transformedNormal.y, transformedNormal.z);
    }

    private static float hash(float seed) {
        float x = Mth.sin(seed * 12.9898F) * 43758.547F;
        return x - (float)Mth.floor(x);
    }

    @Override
    public boolean shouldRender(T entity, Frustum frustum, double d, double d2, double d3, float partialTicks) {
        if (!entity.shouldRender(d, d2, d3)) {
            return false;
        } else if (entity.noCulling) {
            return true;
        } else {
            AABB aabb = entity.getBoundingBoxForCulling().inflate( 128.0F);
            if (aabb.hasNaN() || aabb.getSize() == (double)0.0F) {
                aabb = new AABB(entity.getX() - (double)128.0F, entity.getY() - (double)128.0F, entity.getZ() - (double)128.0F, entity.getX() + (double)128.0F, entity.getY() + (double)128.0F, entity.getZ() + (double)128.0F);
            }

            return frustum.isVisible(aabb);
        }
    }

    public static class BeamRenderState extends EntityRenderState {
        public float selfXProgress;
        public float selfYProgress;
        public float selfZProgress;
        public float targetXProgress;
        public float targetYProgress;
        public float targetZProgress;
        public double xo;
        public double yo;
        public double zo;
        public int tickCount;
        public float bbHeight;
        public int entityId;
        public float beamScale;
        public Identifier beamLocation;
    }
}
