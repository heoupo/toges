package com.woupeolih.toges.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.woupeolih.toges.Toges;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.MoonPhase;
import net.neoforged.api.distmarker.Dist;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.function.Supplier;

/**
 * Toges 自定义维度天空（26.4.1 RenderPearl）。
 * <p>
 * 1.21.1 版用 {@code VertexBuffer}+{@code RenderSystem.setShader}/{@code Tesselator} 立即绘制，并用
 * {@code DimensionSpecialEffects.renderSky} 接管天空；26.4.1 两者都已删除，NeoForge 改为
 * {@link net.neoforged.neoforge.client.CustomSkyboxRenderer}（由 {@code TogesDimensionSpecialEffects} 实现）。
 * 本类负责真正的绘制：与 1.21.1 相同的 Toges 太阳/月亮贴图、天穹、日出日落扇形、星空与地平线下暗幕，
 * 只是改用 RenderPearl 的 {@link RenderPass} + {@link RenderPipelines#sky} 管线，顶点数据在首次渲染时
 * 上传成 {@link GpuBuffer}（旧版是 static {@code VertexBuffer}）。
 * <p>
 * TODO 26.4: 旧版 {@code level.getTimeOfDay()/getSkyColor()/effects().getSunriseColor()} 已随 ClientLevel /
 * DimensionSpecialEffects 移除；现在太阳/月亮/星星角度、天空颜色、日出日落颜色取自
 * {@link SkyRenderState}（由环境属性抽取）。若要让 Toges 维度得到旧版固定时间(13000)的夜空，需要在
 * dimension_type 资源中配置相应 visual 环境属性（见交给 lead 的资源说明）。
 */
public class SkyRenderer {
    private static final Identifier SUN_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/environment/toges_sun.png");
    private static final Identifier MOON_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/environment/toges_moon.png");
    private static final Identifier SKY_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/environment/toges_sky.png");

    private static final float SKY_DISC_RADIUS = 512.0F;
    private static final float SUN_SIZE = 30.0F;
    private static final float SUN_HEIGHT = 100.0F;
    private static final float MOON_SIZE = 20.0F;
    private static final float MOON_HEIGHT = 100.0F;
    private static final float STAR_COUNT = 1500.0F;
    /** 1.21.1 {@code level.getLevelData().getHorizonHeight(level)} 对主世界的值（旧版用于判断是否在地平线下）。 */
    private static final double HORIZON_HEIGHT = 63.0D;

    private static GpuBuffer skyBuffer;
    private static GpuBuffer darkBuffer;
    private static GpuBuffer starBuffer;
    private static int starVertexCount;
    private static GpuBuffer sunBuffer;
    private static GpuBuffer moonBuffer;
    private static GpuBuffer sunriseBuffer;
    private static TextureHandle sunTexture;
    private static TextureHandle moonTexture;
    private static boolean initialized;

    /**
     * 26.4 RenderPearl forbids texture uploads while a render pass is open. Client tick runs outside
     * the frame graph, so refresh the handles for the custom sun/moon textures there before renderSky.
     */
    public static void preloadTextures() {
        sunTexture = Minecraft.getInstance().getTextureManager().getTexture(SUN_LOCATION);
        moonTexture = Minecraft.getInstance().getTextureManager().getTexture(MOON_LOCATION);
    }

    /**
     * 26.4.1 调用入口：{@code CustomSkyboxRenderer#renderSky} 中调用。
     *
     * @return true 表示已绘制自定义天空，阻止原版 SkyRenderer 继续绘制
     */
    public static boolean renderSky(RenderPass renderPass, LevelRenderState levelRenderState, SkyRenderState state, Matrix4fc modelViewMatrix) {
        ensureInitialized();
        renderPass.pushDebugGroup(() -> "Toges sky");

        Matrix4f basePose = new Matrix4f(modelViewMatrix);
        Vector3f skyColor = state.skyColor != null ? new Vector3f(state.skyColor) : new Vector3f(0.0F, 0.0F, 0.0F);
        renderSkyDisc(renderPass, basePose, new Vector4f(skyColor.x(), skyColor.y(), skyColor.z(), 1.0F));
        renderSunriseAndSunset(renderPass, state, basePose);
        renderSunMoonAndStars(renderPass, state, basePose);

        // 旧版：玩家眼睛低于地平线时，用黑色天空穹底盖住下方（平移 12 格后画 -16 的暗穹）。
        double eyeY = levelRenderState.playerRenderState.eyePositionY;
        if (eyeY < HORIZON_HEIGHT) {
            Matrix4f darkPose = new Matrix4f(basePose).translate(0.0F, 12.0F, 0.0F);
            renderSkyDisc(renderPass, darkPose, new Vector4f(0.0F, 0.0F, 0.0F, 1.0F), darkBuffer);
        }

        renderPass.popDebugGroup();
        return true;
    }

    private static void renderSkyDisc(RenderPass renderPass, Matrix4f pose, Vector4f color) {
        renderSkyDisc(renderPass, pose, color, skyBuffer);
    }

    private static void renderSkyDisc(RenderPass renderPass, Matrix4f pose, Vector4f color, GpuBuffer buffer) {
        renderPass.pushDebugGroup(() -> "Toges sky disc");
        GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms().writeTransform(pose, color);
        renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.sky(new RenderPipelines.SkyParameters(net.minecraft.client.renderer.SkyRenderer.SkyElement.SKY_DISC)), renderPass.activeSubpass()));
        RenderSystem.bindDefaultUniforms(renderPass);
        renderPass.setUniform("DynamicTransforms", dynamicTransforms);
        renderPass.setVertexBuffer(0, buffer.slice());
        renderPass.draw(10, 1, 0, 0);
        renderPass.popDebugGroup();
    }

    private static void renderSunriseAndSunset(RenderPass renderPass, SkyRenderState state, Matrix4f basePose) {
        Vector4f sunriseColor = state.sunriseAndSunsetColor != null ? new Vector4f(state.sunriseAndSunsetColor) : new Vector4f(0.0F, 0.0F, 0.0F, 0.0F);
        float alpha = sunriseColor.w();
        if (alpha <= 0.001F) {
            return;
        }
        Matrix4f pose = new Matrix4f(basePose);
        Axis.XP.rotateDegrees(pose, 90.0F);
        float angle = Mth.sin(state.sunAngle) < 0.0F ? 180.0F : 0.0F;
        Axis.ZP.rotateDegrees(pose, angle + 90.0F);
        pose.scale(1.0F, 1.0F, alpha);
        GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms().writeTransform(pose, sunriseColor);
        renderPass.pushDebugGroup(() -> "Toges sunrise sunset");
        renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.sky(new RenderPipelines.SkyParameters(net.minecraft.client.renderer.SkyRenderer.SkyElement.SUNRISE_SUNSET)), renderPass.activeSubpass()));
        RenderSystem.bindDefaultUniforms(renderPass);
        renderPass.setUniform("DynamicTransforms", dynamicTransforms);
        renderPass.setVertexBuffer(0, sunriseBuffer.slice());
        renderPass.draw(18, 1, 0, 0);
        renderPass.popDebugGroup();
    }

    private static void renderSunMoonAndStars(RenderPass renderPass, SkyRenderState state, Matrix4f basePose) {
        Matrix4f pose = new Matrix4f(basePose);
        Axis.YP.rotateDegrees(pose, -90.0F);

        Matrix4f sunPose = new Matrix4f(pose);
        Axis.XP.rotate(sunPose, state.sunAngle);
        renderCelestial(renderPass, sunPose, new Vector4f(1.0F, 1.0F, 1.0F, state.rainBrightness), SUN_LOCATION, 0);

        Matrix4f moonPose = new Matrix4f(pose);
        Axis.XP.rotate(moonPose, state.moonAngle);
        int moonBaseVertex = state.moonPhase.index() * 4;
        renderCelestial(renderPass, moonPose, new Vector4f(1.0F, 1.0F, 1.0F, state.rainBrightness), MOON_LOCATION, moonBaseVertex);

        if (state.starBrightness > 0.0F) {
            Matrix4f starPose = new Matrix4f(pose);
            Axis.XP.rotate(starPose, state.starAngle);
            float b = state.starBrightness;
            GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms().writeTransform(starPose, new Vector4f(b, b, b, b));
            renderPass.pushDebugGroup(() -> "Toges stars");
            renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.sky(new RenderPipelines.SkyParameters(net.minecraft.client.renderer.SkyRenderer.SkyElement.STARS)), renderPass.activeSubpass()));
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", dynamicTransforms);
            renderPass.setVertexBuffer(0, starBuffer.slice());
            renderPass.draw(starVertexCount, 1, 0, 0);
            renderPass.popDebugGroup();
        }
    }

    private static void renderCelestial(RenderPass renderPass, Matrix4f pose, Vector4f color, Identifier textureLocation, int baseVertex) {
        GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms().writeTransform(pose, color);
        renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.sky(new RenderPipelines.SkyParameters(net.minecraft.client.renderer.SkyRenderer.SkyElement.CELESTIAL)), renderPass.activeSubpass()));
        RenderSystem.bindDefaultUniforms(renderPass);
        renderPass.setUniform("DynamicTransforms", dynamicTransforms);
        TextureHandle texture = textureLocation.equals(SUN_LOCATION) ? sunTexture : moonTexture;
        if (texture == null) {
            // Fallback for unusual call orders; normally preloadTextures() has already run in client tick.
            texture = Minecraft.getInstance().getTextureManager().getTexture(textureLocation);
        }
        renderPass.setUniform("Sampler0", texture.textureView(), texture.sampler());
        GpuBuffer buffer = textureLocation.equals(SUN_LOCATION) ? sunBuffer : moonBuffer;
        renderPass.setVertexBuffer(0, buffer.slice());
        renderPass.draw(4, 1, baseVertex, 0);
    }

    private static synchronized void ensureInitialized() {
        if (initialized) {
            return;
        }
        skyBuffer = buildSkyDisc(16.0F, "Toges top sky");
        darkBuffer = buildSkyDisc(-16.0F, "Toges dark sky");
        sunBuffer = buildSunQuad();
        moonBuffer = buildMoonPhases();
        sunriseBuffer = buildSunriseFan();
        starBuffer = buildStars();
        initialized = true;
    }

    private static GpuBuffer upload(String name, MeshData mesh) {
        try (mesh) {
            return RenderSystem.getDevice().createBuffer(() -> name, GpuBuffer.USAGE_VERTEX, mesh.vertexBuffer());
        }
    }

    private static GpuBuffer buildSkyDisc(float y, String name) {
        float radius = Math.signum(y) * SKY_DISC_RADIUS;
        try (ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(10 * DefaultVertexFormat.POSITION.getVertexSize())) {
            BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, PrimitiveTopology.TRIANGLE_FAN, DefaultVertexFormat.POSITION);
            bufferBuilder.addVertex(0.0F, y, 0.0F);
            for (int i = -180; i <= 180; i += 45) {
                bufferBuilder.addVertex(radius * Mth.cos((float) i * ((float) Math.PI / 180.0F)), y, SKY_DISC_RADIUS * Mth.sin((float) i * ((float) Math.PI / 180.0F)));
            }
            return upload(name, bufferBuilder.buildOrThrow());
        }
    }

    private static GpuBuffer buildSunQuad() {
        try (ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(4 * DefaultVertexFormat.POSITION_TEX.getVertexSize())) {
            BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION_TEX);
            bufferBuilder.addVertex(-SUN_SIZE, SUN_HEIGHT, -SUN_SIZE).setUv(0.0F, 0.0F);
            bufferBuilder.addVertex(SUN_SIZE, SUN_HEIGHT, -SUN_SIZE).setUv(1.0F, 0.0F);
            bufferBuilder.addVertex(SUN_SIZE, SUN_HEIGHT, SUN_SIZE).setUv(1.0F, 1.0F);
            bufferBuilder.addVertex(-SUN_SIZE, SUN_HEIGHT, SUN_SIZE).setUv(0.0F, 1.0F);
            return upload("Toges sun", bufferBuilder.buildOrThrow());
        }
    }

    private static GpuBuffer buildMoonPhases() {
        MoonPhase[] phases = MoonPhase.values();
        try (ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(phases.length * 4 * DefaultVertexFormat.POSITION_TEX.getVertexSize())) {
            BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION_TEX);
            for (MoonPhase phase : phases) {
                int n2 = phase.index();
                int n3 = n2 % 4;
                int n = n2 / 4 % 2;
                float u0 = (float) (n3 + 0) / 4.0F;
                float v0 = (float) (n + 0) / 2.0F;
                float u1 = (float) (n3 + 1) / 4.0F;
                float v1 = (float) (n + 1) / 2.0F;
                // 与 1.21.1 SkyRenderer 的月亮四顶点/UV 完全一致
                bufferBuilder.addVertex(-MOON_SIZE, -MOON_HEIGHT, MOON_SIZE).setUv(u1, v1);
                bufferBuilder.addVertex(MOON_SIZE, -MOON_HEIGHT, MOON_SIZE).setUv(u0, v1);
                bufferBuilder.addVertex(MOON_SIZE, -MOON_HEIGHT, -MOON_SIZE).setUv(u0, v0);
                bufferBuilder.addVertex(-MOON_SIZE, -MOON_HEIGHT, -MOON_SIZE).setUv(u1, v0);
            }
            return upload("Toges moon phases", bufferBuilder.buildOrThrow());
        }
    }

    private static GpuBuffer buildSunriseFan() {
        try (ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(18 * DefaultVertexFormat.POSITION_COLOR.getVertexSize())) {
            BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, PrimitiveTopology.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
            bufferBuilder.addVertex(0.0F, 100.0F, 0.0F).setColor(1.0F, 1.0F, 1.0F, 1.0F);
            for (int i = 0; i <= 16; i++) {
                float angle = i * (float) (Math.PI * 2) / 16.0F;
                float sinAngle = Mth.sin(angle);
                float cosAngle = Mth.cos(angle);
                bufferBuilder.addVertex(sinAngle * 120.0F, cosAngle * 120.0F, -cosAngle * 40.0F).setColor(1.0F, 1.0F, 1.0F, 0.0F);
            }
            return upload("Toges sunrise/sunset fan", bufferBuilder.buildOrThrow());
        }
    }

    private static GpuBuffer buildStars() {
        RandomSource randomSource = RandomSource.createThreadLocalInstance(10842L);
        try (ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(DefaultVertexFormat.POSITION.getVertexSize() * 1500 * 4)) {
            BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION);
            for (int i = 0; i < 1500; ++i) {
                double d = randomSource.nextFloat() * 2.0f - 1.0f;
                double d2 = randomSource.nextFloat() * 2.0f - 1.0f;
                double d3 = randomSource.nextFloat() * 2.0f - 1.0f;
                double d4 = 0.15f + randomSource.nextFloat() * 0.1f;
                double d5 = d * d + d2 * d2 + d3 * d3;
                if (!(d5 < 1.0) || !(d5 > 0.01)) continue;
                d5 = 1.0 / Math.sqrt(d5);
                double d6 = (d *= d5) * 100.0;
                double d7 = (d2 *= d5) * 100.0;
                double d8 = (d3 *= d5) * 100.0;
                double d9 = Math.atan2(d, d3);
                double d10 = Math.sin(d9);
                double d11 = Math.cos(d9);
                double d12 = Math.atan2(Math.sqrt(d * d + d3 * d3), d2);
                double d13 = Math.sin(d12);
                double d14 = Math.cos(d12);
                double d15 = randomSource.nextDouble() * 3.141592653589793 * 2.0;
                double d16 = Math.sin(d15);
                double d17 = Math.cos(d15);
                for (int j = 0; j < 4; ++j) {
                    double d18;
                    double d19 = 0.0;
                    double d20 = (double) ((j & 2) - 1) * d4;
                    double d21 = (double) ((j + 1 & 2) - 1) * d4;
                    double d22 = 0.0;
                    double d23 = d20 * d17 - d21 * d16;
                    double d24 = d18 = d21 * d17 + d20 * d16;
                    double d25 = d23 * d13 + 0.0 * d14;
                    double d26 = 0.0 * d13 - d23 * d14;
                    double d27 = d26 * d10 - d24 * d11;
                    double d28 = d25;
                    double d29 = d24 * d10 + d26 * d11;
                    bufferBuilder.addVertex((float) (d6 + d27), (float) (d7 + d28), (float) (d8 + d29));
                }
            }
            try (MeshData mesh = bufferBuilder.buildOrThrow()) {
                starVertexCount = mesh.drawState().vertexCount();
                return RenderSystem.getDevice().createBuffer(() -> "Toges stars", GpuBuffer.USAGE_VERTEX, mesh.vertexBuffer());
            }
        }
    }
}
