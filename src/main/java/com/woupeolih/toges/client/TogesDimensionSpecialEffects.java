package com.woupeolih.toges.client;

import com.mojang.renderpearl.api.commands.RenderPass;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.neoforged.neoforge.client.CustomSkyboxRenderer;
import org.joml.Matrix4fc;

/**
 * 26.4.1 RenderPearl：旧 {@code DimensionSpecialEffects}（含 {@code getBrightnessDependentFogColor}、
 * {@code isFoggyAt}、{@code renderSky(ClientLevel, ...)}）已从 Minecraft / NeoForge 删除。
 * 维度天空改为 NeoForge 的 {@link CustomSkyboxRenderer}：在 {@code TogesClient} 里注册到
 * {@code NeoForgeClientRegistries.CUSTOM_SKYBOX_RENDERER}（id {@code toges:toges}），并由 dimension_type
 * 的 {@code attributes: {"neoforge:custom_skybox": "toges:toges"}} 引用（同时需要 {@code "skybox": "overworld"}
 * 才会进入天空渲染阶段，否则 LevelRenderer 会直接清屏）。
 * <p>
 * 旧 {@code getBrightnessDependentFogColor} 的雾色在 26.4.1 属于环境属性（环境属性 map / fog 管线），
 * 不再能由本类覆写；雾色回归原版公式（TODO 26.4: 如需保留旧 0.94/0.91 系数需在资源里配置 visual 属性）。
 */
public class TogesDimensionSpecialEffects implements CustomSkyboxRenderer {
    @Override
    public boolean renderSky(RenderPass renderPass, LevelRenderState levelRenderState, SkyRenderState skyRenderState, Matrix4fc modelViewMatrix) {
        return SkyRenderer.renderSky(renderPass, levelRenderState, skyRenderState, modelViewMatrix);
    }
}
