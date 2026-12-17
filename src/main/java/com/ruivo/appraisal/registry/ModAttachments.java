package com.ruivo.appraisal.registry;

import com.mojang.serialization.Codec;
import com.ruivo.appraisal.AppraisalMod;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/** Keeps the legacy player level readable for one-time save migration. */
public final class ModAttachments {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, AppraisalMod.MOD_ID);

    public static final Supplier<AttachmentType<Integer>> APPRAISAL_LEVEL = ATTACHMENTS.register(
            "appraisal_level",
            () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT)
                    .build());

    // A live index only. Inventories remain in their block entities.
    public static final Supplier<AttachmentType<com.ruivo.appraisal.machine.PluginSharing>> SHARING =
            ATTACHMENTS.register("plugin_sharing", () -> AttachmentType.builder(
                    com.ruivo.appraisal.machine.PluginSharing::new).build());

    public static final Supplier<AttachmentType<java.util.Set<com.ruivo.appraisal.machine.PluginSharing>>> SHARING_CHUNKS =
            ATTACHMENTS.register("sharing_chunks", () -> AttachmentType.<java.util.Set<com.ruivo.appraisal.machine.PluginSharing>>builder(
                    () -> new java.util.HashSet<>()).build());

    private ModAttachments() {
    }

    public static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
    }
}
