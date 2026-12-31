package com.woupeolih.toges.client.model;

import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;

/**
 * 26.4.1: ChadWolf 使用原版 {@link WolfRenderState}（isAngry/isSitting/tailAngle/headRollAngle/
 * shakeAnim 等已由 WolfRenderer 抽取），这里额外带上嘴叼物品渲染需要的字段。
 * <p>
 * 渲染器 extractRenderState 里填：
 * <pre>{@code
 * state.mainArm = entity.getMainArm();
 * state.mainHandItemStack = entity.getMainHandItem();
 * state.offHandItemStack = entity.getOffhandItem();
 * }</pre>
 * 旧 {@code ChadWolfHeldItemLayer} 直接把 ItemStack 交给 ItemInHandRenderer；26.4.1 图层拿不到实体，
 * 因此在 submit 时用 {@code Minecraft.getInstance().getItemModelResolver()} 现场解析这两个 ItemStack。
 */
public class TogesWolfRenderState extends WolfRenderState {
    public HumanoidArm mainArm = HumanoidArm.RIGHT;
    public ItemStack mainHandItemStack = ItemStack.EMPTY;
    public ItemStack offHandItemStack = ItemStack.EMPTY;
}
