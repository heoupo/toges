package com.woupeolih.toges.client.model;

import com.woupeolih.toges.Toges;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.AnimationState;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Toges 人形模型基类。
 * <p>
 * 26.4.1 RenderPearl：{@code PlayerModel} 不再是可泛型继承的基类，且 {@code HierarchicalModel} 已删除，
 * 因此这里改为直接继承 {@link HumanoidModel}（保留 Toges 自己的 {@code head/hat/body/...} 部件字段）。
 * 旧 {@code prepareMobModel}/{@code setupAnim(entity, ...)} 钩子消失，动画改由 RenderState 驱动，
 * 见 {@link TogesHumanoidRenderState}。
 * <p>
 * 关键帧动画：26.4.1 的 {@code AnimationDefinition#bake(root)} 在模型构建时一次性解析骨骼；
 * 旧实现是运行时按名字查找、找不到就跳过，因此这里做了一层“过滤不存在骨骼后再 bake”，
 * 避免 Toges 动画里引用了图层没有的骨骼（如 left_ear/right_ear）时整段动画崩掉。
 */
public class AnimHumanoidModel<S extends TogesHumanoidRenderState> extends HumanoidModel<S> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Toges.MODID, "special_action"), "main");
    public final ModelPart root;
    public final ModelPart head;
    public final ModelPart hat;
    public final ModelPart body;
    public final ModelPart jacket;
    public final ModelPart left_arm;
    public final ModelPart left_sleeve;
    public final ModelPart right_arm;
    public final ModelPart right_sleeve;
    public final ModelPart left_leg;
    public final ModelPart left_pants;
    public final ModelPart right_leg;
    public final ModelPart right_pants;
    private final Map<AnimationDefinition, KeyframeAnimation> animationCache = new IdentityHashMap<>();

    public AnimHumanoidModel(ModelPart root) {
        super(root);
        this.root = root;
        this.head = root.getChild("head");
        this.hat = root.getChild("hat");
        this.body = root.getChild("body");
        this.jacket = root.getChild("jacket");
        this.left_arm = root.getChild("left_arm");
        this.left_sleeve = root.getChild("left_sleeve");
        this.right_arm = root.getChild("right_arm");
        this.right_sleeve = root.getChild("right_sleeve");
        this.left_leg = root.getChild("left_leg");
        this.left_pants = root.getChild("left_pants");
        this.right_leg = root.getChild("right_leg");
        this.right_pants = root.getChild("right_pants");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        partdefinition.addOrReplaceChild("ear", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("cloak", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        // 26.4.1: HumanoidModel 构造函数会取 head 的 "hat" 子节点；root 级别的 hat 保留给 Toges 旧覆盖层。
        head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        partdefinition.addOrReplaceChild("jacket", CubeListBuilder.create().texOffs(16, 32).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 48).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(5.0F, 2.0F, 0.0F));
        partdefinition.addOrReplaceChild("left_sleeve", CubeListBuilder.create().texOffs(48, 48).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offset(5.0F, 2.0F, 0.0F));
        partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-5.0F, 2.0F, 0.0F));
        partdefinition.addOrReplaceChild("right_sleeve", CubeListBuilder.create().texOffs(40, 32).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offset(-5.0F, 2.0F, 0.0F));
        partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(16, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(2.0F, 12.0F, 0.0F));
        partdefinition.addOrReplaceChild("left_pants", CubeListBuilder.create().texOffs(0, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offset(2.0F, 12.0F, 0.0F));
        partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, 12.0F, 0.0F));
        partdefinition.addOrReplaceChild("right_pants", CubeListBuilder.create().texOffs(0, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offset(-2.0F, 12.0F, 0.0F));
        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    /**
     * 默认人形姿势：沿用原版 {@link HumanoidModel#setupAnim} 的逻辑（旧版本这里是 super.setupAnim）。 
     * 各 Toges 模型会整体覆写 setupAnim，用自己的关键帧动画。
     */
    @Override
    public void setupAnim(S state) {
        super.setupAnim(state);
    }

    /** 旧 {@code ModelPart#copyFrom} 在 26.4.1 已删除；这里等价复制位置与旋转（不复制缩放，和旧实现一致）。 */
    protected static void copyPose(ModelPart from, ModelPart to) {
        to.x = from.x;
        to.y = from.y;
        to.z = from.z;
        to.xRot = from.xRot;
        to.yRot = from.yRot;
        to.zRot = from.zRot;
    }

    protected void animate(AnimationState state, AnimationDefinition definition, float tickCount) {
        KeyframeAnimation animation = this.animation(definition);
        if (animation != null) {
            animation.apply(state, tickCount);
        }
    }

    protected void animateWalk(AnimationDefinition definition, float swing, float swingAmount, float speed, float scale) {
        KeyframeAnimation animation = this.animation(definition);
        if (animation != null) {
            animation.applyWalk(swing, swingAmount, speed, scale);
        }
    }

    /**
     * 26.4.1: {@code AnimationDefinition#bake(root)} 对动画里每个骨骼名做严格查找，缺骨骼会抛
     * IllegalArgumentException；旧版 HierarchicalModel 是找不到就跳过。这里先过滤掉当前网格里不存在
     * 的骨骼再 bake，尽量保留原动画的其余部分。
     */
    protected KeyframeAnimation animation(AnimationDefinition definition) {
        if (this.animationCache.containsKey(definition)) {
            return this.animationCache.get(definition);
        }
        KeyframeAnimation baked;
        try {
            Function<String, ModelPart> lookup = this.root().createPartLookup();
            Map<String, List<AnimationChannel>> present = new HashMap<>();
            for (Map.Entry<String, List<AnimationChannel>> entry : definition.boneAnimations().entrySet()) {
                if (lookup.apply(entry.getKey()) != null) {
                    present.put(entry.getKey(), entry.getValue());
                }
            }
            baked = present.isEmpty()
                    ? null
                    : new AnimationDefinition(definition.lengthInSeconds(), definition.looping(), present).bake(this.root());
        } catch (RuntimeException e) {
            // TODO 26.4: 单个动画数据异常时不再让渲染崩掉（旧实现找不到骨骼会静默跳过）。
            baked = null;
        }
        this.animationCache.put(definition, baked);
        return baked;
    }
}
