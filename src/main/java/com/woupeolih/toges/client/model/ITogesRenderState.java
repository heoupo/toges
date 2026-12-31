package com.woupeolih.toges.client.model;

/**
 * 26.4.1: 通用渲染状态约定。模型/图层只能拿到 {@code EntityRenderState}，不再能直接访问实体。
 * Toges 自己的渲染状态（{@link TogesRenderState} / {@link TogesHumanoidRenderState}）都实现该接口，
 * 用于 {@code GlowOtherBodyLayer} 判断是否开启“至耀”发光外壳。
 */
public interface ITogesRenderState {
    boolean isTogeGlow();

    void setTogeGlow(boolean togeGlow);
}
