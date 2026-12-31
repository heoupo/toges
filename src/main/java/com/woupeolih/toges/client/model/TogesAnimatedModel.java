package com.woupeolih.toges.client.model;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.AnimationState;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * 26.4.1: {@code HierarchicalModel} 已删除。Toges 的“分层模型”（雷石东野兽、炮台、傀儡等）
 * 改为继承 {@link EntityModel}，并在这里补回旧的 {@code animate(...)} / {@code animateWalk(...)} 便利方法。
 * <p>
 * 关键帧动画用 {@code AnimationDefinition#bake(root)} 一次性解析；旧实现找不到骨骼会跳过，
 * 这里先过滤掉网格里不存在的骨骼再 bake，尽量保留原动画的其余部分。
 */
public class TogesAnimatedModel<S extends TogesRenderState> extends EntityModel<S> {
    private final Map<AnimationDefinition, KeyframeAnimation> animationCache = new IdentityHashMap<>();

    public TogesAnimatedModel(ModelPart root) {
        super(root);
    }

    public TogesAnimatedModel(ModelPart root, Function<Identifier, RenderType> renderType) {
        super(root, renderType);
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
            // TODO 26.4: 动画数据异常时不再让渲染崩掉（旧实现按名字查找，找不到就跳过）。
            baked = null;
        }
        this.animationCache.put(definition, baked);
        return baked;
    }
}
