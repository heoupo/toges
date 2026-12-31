package com.woupeolih.toges.client.model;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;
import net.neoforged.api.distmarker.Dist;

/**
 * 26.4.1 RenderPearl: 非人形 Toges 模型（雷石东野兽、炮台、傀儡等）共用的渲染状态。
 * <p>
 * 旧模型 {@code setupAnim(entity, limbSwing, ...)} 直接读取实体字段；26.4.1 改为
 * {@code setupAnim(state)}，所有动画驱动字段都在这里。渲染器在
 * {@code extractRenderState(entity, state, partialTicks)} 中拷贝：
 * <pre>{@code
 * state.isNormal = entity.isNormal();
 * state.isAggressive = entity.isAggressive();
 * state.isLeftHanded = entity.isLeftHanded();
 * state.attackTick = entity.getAttackTick();
 * state.togeName = ChatFormatting.stripFormatting(entity.getName().getString());
 * state.idle.copyFrom(entity.idleAnimationState);
 * // ... 其余需要的 AnimationState 同理
 * }</pre>
 * 所有字段都有安全默认值，渲染器没有填也不会崩。
 */
public class TogesRenderState extends LivingEntityRenderState implements ITogesRenderState {
    /** 至耀发光外壳开关（旧 ITogeGlowEntity#isTogeGlow）。 */
    public boolean togeGlow;
    /** 旧 entity.isNormal()。 */
    public boolean isNormal;
    /** 旧 entity.isAggressive()。 */
    public boolean isAggressive;
    /** 旧 entity.isLeftHanded()。 */
    public boolean isLeftHanded;
    /** 旧 entity.getAttackTick()。 */
    public int attackTick;
    /** 去除格式后的自定义名（贴图按名字切换红石版时使用；空白表示无自定义名）。 */
    public String togeName = "";
    /** 旧 Rotspite 系 isUnderWaterConverting()。 */
    public boolean isUnderWaterConverting;

    public final AnimationState idle = new AnimationState();
    public final AnimationState start = new AnimationState();
    public final AnimationState attack = new AnimationState();
    public final AnimationState idleBowLeft = new AnimationState();
    public final AnimationState idleBowRight = new AnimationState();
    public final AnimationState asleep = new AnimationState();
    public final AnimationState wakeUp = new AnimationState();
    public final AnimationState combat = new AnimationState();
    public final AnimationState speedCombat = new AnimationState();
    public final AnimationState summon = new AnimationState();
    public final AnimationState shoot = new AnimationState();
    public final AnimationState roarStart = new AnimationState();
    public final AnimationState rush = new AnimationState();
    public final AnimationState die = new AnimationState();
    public final AnimationState mines = new AnimationState();
    public final AnimationState ray = new AnimationState();
    public final AnimationState attack1 = new AnimationState();
    public final AnimationState attack2 = new AnimationState();
    public final AnimationState dead = new AnimationState();
    public final AnimationState dance = new AnimationState();

    @Override
    public boolean isTogeGlow() {
        return this.togeGlow;
    }

    @Override
    public void setTogeGlow(boolean togeGlow) {
        this.togeGlow = togeGlow;
    }
}
