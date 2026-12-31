package com.woupeolih.toges.event;

/**
 * 26.4.1: {@code RegisterDimensionSpecialEffectsEvent} 与 {@code DimensionSpecialEffects} 已从
 * NeoForge / Minecraft 移除，旧的自定义维度天空注册入口不再存在。
 *
 * <p>维度天空/雾效改由 NeoForge 的 {@code CustomSkyboxRenderer} 机制实现：client-renderers 将
 * {@code TogesDimensionSpecialEffects} 迁移为 {@code CustomSkyboxRenderer} 并在 {@code TogesClient}
 * 中注册（对应 dimension_type 资源通过 attributes 引用）。因此本类不再注册客户端事件，
 * 仅保留类型以兼容旧引用。</p>
 */
public final class DimensionEvent {
    private DimensionEvent() {
    }
}
