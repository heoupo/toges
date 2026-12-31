package com.woupeolih.toges.client.model;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;

/**
 * 26.4.1 RenderPearl: 人形 Toges 模型（Toge / TogeNecromancer / Chuckleskull / ChuckleVanguard /
 * Rotspite / ArmoredSpite / MuscleLightningstoneCubeWing / SigmaPig 等）共用的渲染状态。
 * <p>
 * 继承 {@link HumanoidRenderState} 以便模型继承 {@code HumanoidModel<S>} 并使用
 * {@code HumanoidArmorLayer} / {@code HumanoidMobRenderer}。字段与 {@link TogesRenderState} 一致；
 * 渲染器在 {@code extractRenderState} 里按需 copyFrom / 赋值，未赋值时为安全默认值。
 */
public class TogesHumanoidRenderState extends HumanoidRenderState implements ITogesRenderState {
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
    /** 旧 ChuckleVanguardEntity#isShield()：是否举盾（ShieldLayer/TemperedShieldLayer 用）。 */
    public boolean isShield;
    /**
     * 盔甲模型缩放标记（旧 HumanoidArmorLayerMixin 对 SigmaPig / MuscleLightningstoneCubeWing 的缩放）：
     * 0 = 不缩放；1 = SigmaPig；2 = MuscleLightningstoneCubeWing。
     * 由渲染器 extractRenderState 设置，也由 LivingEntityRendererMixin 按实体类型兜底设置。
     */
    public byte armorScaleKind;

    /**
     * 26.4.1: HumanoidArmorLayer no longer copies the parent model's part poses into the vanilla
     * armor model (old 1.21.1 did getParentModel().copyPropertiesTo(armorModel)). Capture the
     * already-posed parent parts here right before the armor layer submits, then
     * HumanoidArmorLayerMixin applies them to the armor model in setupAnim. This keeps helmets and
     * other armor pieces glued to Toge/TogeNecromancer/animated humanoids and to custom rigs such
     * as SigmaPig (whose head is offset and rotated 90 degrees).
     */
    public static final int ARMOR_POSE_PARTS = 6;
    public static final int ARMOR_POSE_STRIDE = 9;
    public final float[] armorPose = new float[ARMOR_POSE_PARTS * ARMOR_POSE_STRIDE];
    public boolean hasArmorPose;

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

    /** 副手物品（旧 {@code entity.getOffhandItem()}）：与 {@link #getMainHandItemStack()} 相对的手。 */
    public ItemStack getOffhandItemStack() {
        return this.mainArm == HumanoidArm.RIGHT ? this.leftHandItemStack : this.rightHandItemStack;
    }

    @Override
    public boolean isTogeGlow() {
        return this.togeGlow;
    }

    @Override
    public void setTogeGlow(boolean togeGlow) {
        this.togeGlow = togeGlow;
    }
}
