package com.woupeolih.toges.client.renderer;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.layer.LightningstoneEastBeastEyeLayer;
import com.woupeolih.toges.client.model.LightningstoneEastBeastModel;
import com.woupeolih.toges.client.model.TogesRenderState;
import com.woupeolih.toges.entity.boss.LightningstoneEastBeastEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;

public class LightningstoneEastBeastRenderer extends MobRenderer<LightningstoneEastBeastEntity, TogesRenderState, LightningstoneEastBeastModel<TogesRenderState>> {
    private static final Identifier LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/lightningstone_east_beast/lightningstone_east_beast.png");
    private static final Identifier REDSTONE_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/lightningstone_east_beast/redstone_east_beast.png");

    public LightningstoneEastBeastRenderer(EntityRendererProvider.Context context) {
        super(context, new LightningstoneEastBeastModel<>(context.bakeLayer(LightningstoneEastBeastModel.LAYER_LOCATION)), 3.0f);
        this.addLayer(new LightningstoneEastBeastEyeLayer<>(this));
    }

    @Override
    public TogesRenderState createRenderState() {
        return new TogesRenderState();
    }

    @Override
    public void extractRenderState(LightningstoneEastBeastEntity entity, TogesRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.isAggressive = entity.isAggressive();
        state.attackTick = entity.getAttackTick();
        state.togeName = ChatFormatting.stripFormatting(entity.getName().getString());
        state.idle.copyFrom(entity.idleAnimationState);
        state.asleep.copyFrom(entity.asleepAnimationState);
        state.wakeUp.copyFrom(entity.wakeUpAnimationState);
        state.combat.copyFrom(entity.combatAnimationState);
        state.speedCombat.copyFrom(entity.speedCombatAnimationState);
        state.summon.copyFrom(entity.summonAnimationState);
        state.roarStart.copyFrom(entity.roarStartAnimationState);
        state.shoot.copyFrom(entity.shootAnimationState);
        state.rush.copyFrom(entity.rushAnimationState);
        state.die.copyFrom(entity.dieAnimationState);
    }

    @Override
    protected float getFlipDegrees() {
        return 0.0f;
    }

    @Override
    public Identifier getTextureLocation(TogesRenderState state) {
        String string = state.togeName;
        if ("红石东野兽".equals(string) || "Redstone East Beast".equals(string)) {
            return REDSTONE_LOCATION;
        }
        return LOCATION;
    }
}
