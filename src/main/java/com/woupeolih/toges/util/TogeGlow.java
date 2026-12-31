package com.woupeolih.toges.util;

import com.woupeolih.toges.entity.boss.in.ITogeGlowEntity;
import com.woupeolih.toges.init.TogesAttachments;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;

/**
 * 26.4 non-Mixin replacement for the old LivingEntityMixin glow accessors.
 * <p>
 * Entities with their own synched glow flag (Toge/TogeNecromancer/SigmaPig) still implement
 * {@link ITogeGlowEntity}; every other living entity/player uses the synced data attachment
 * {@code toges:toge_glow}. Callers no longer need the mixin-added interface on LivingEntity.
 */
public final class TogeGlow {
    private TogeGlow() {
    }

    public static boolean isGlowing(Entity entity) {
        if (entity instanceof ITogeGlowEntity glow) {
            return glow.isTogeGlow();
        }
        return entity.getData(TogesAttachments.TOGE_GLOW.get());
    }

    public static void setGlowing(Entity entity, boolean glowing) {
        if (entity instanceof ITogeGlowEntity glow) {
            glow.setTogeGlow(glowing);
        } else {
            entity.setData(TogesAttachments.TOGE_GLOW.get(), glowing);
        }
    }

    public static Component prefix() {
        return Component.translatable("nameex.toges.tog");
    }

    public static Component withPrefix(Component base) {
        return Component.translatable("nameex.toges.tog").append(base);
    }

    /** True if {@code name} already starts with the translated prefix (avoids double-prefixing). */
    public static boolean hasPrefix(Component name) {
        return name.getString().startsWith(prefix().getString());
    }
}
