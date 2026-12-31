package com.woupeolih.toges.client;

import com.woupeolih.toges.Toges;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;

/**
 * Per-render-state custom data keys, filled by NeoForge's official
 * {@code RegisterRenderStateModifiersEvent} (no Mixin needed to extend vanilla EntityRenderState).
 */
public final class TogesRenderData {
    /** Whether the living entity currently has the "无敌宇宙" glow shield. */
    public static final ContextKey<Boolean> TOGE_GLOW =
            new ContextKey<>(Identifier.fromNamespaceAndPath(Toges.MODID, "toge_glow"));

    private TogesRenderData() {
    }
}
