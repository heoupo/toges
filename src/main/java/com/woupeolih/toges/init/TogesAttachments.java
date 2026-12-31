package com.woupeolih.toges.init;

import com.woupeolih.toges.Toges;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.attachment.AttachmentSyncHandler;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * 26.4: NeoForge rejects registering SynchedEntityData from a mixin into foreign entities
 * (LivingEntity), so the former IS_TOGE_GLOW synched boolean is now a synced data attachment.
 */
public final class TogesAttachments {
    public static final DeferredRegister<AttachmentType<?>> REGISTRY =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Toges.MODID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> TOGE_GLOW = REGISTRY.register(
            "toge_glow",
            () -> AttachmentType.<Boolean>builder(() -> false)
                    .serialize(new IAttachmentSerializer<>() {
                        @Override
                        public Boolean read(IAttachmentHolder holder, ValueInput input) {
                            return input.getBooleanOr("IsTogeGlow", false);
                        }

                        @Override
                        public boolean write(Boolean attachment, ValueOutput output) {
                            output.putBoolean("IsTogeGlow", attachment);
                            return true;
                        }
                    })
                    .sync(new AttachmentSyncHandler<>() {
                        @Override
                        public void write(RegistryFriendlyByteBuf buf, Boolean attachment, boolean initialSync) {
                            buf.writeBoolean(attachment);
                        }

                        @Override
                        public Boolean read(IAttachmentHolder holder, RegistryFriendlyByteBuf buf, Boolean previousValue) {
                            return buf.readBoolean();
                        }
                    })
                    .build());

    private TogesAttachments() {
    }
}
