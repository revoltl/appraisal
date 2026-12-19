package com.ruivo.appraisal.client;

import com.ruivo.appraisal.AppraisalMod;
import com.ruivo.appraisal.item.ElectricScannerItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.client.event.TextureStitchEvent;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/** Some GUI render paths skip Embeddium's quad visibility tracking. Keep just the two
 * animated layers active when the scanner can be shown, without changing pack options. */
final class ScannerAnimation {
    private static TextureAtlasSprite lens, sparks;
    private static MethodHandle activate;

    static void stitched(TextureStitchEvent.Post event) {
        var atlas = event.getAtlas();
        if (!atlas.location().equals(InventoryMenu.BLOCK_ATLAS) || !ModList.get().isLoaded("embeddium")) return;
        lens = atlas.getSprite(new ResourceLocation("appraisal", "item/electric_scanner"));
        sparks = atlas.getSprite(new ResourceLocation("appraisal", "item/electric_scanner_overlay"));
        try {
            Class<?> api = Class.forName("me.jellysquid.mods.sodium.client.render.texture.SpriteUtil");
            activate = MethodHandles.publicLookup().findStatic(api, "markSpriteActive",
                    MethodType.methodType(void.class, TextureAtlasSprite.class));
        } catch (ReflectiveOperationException | LinkageError unavailable) {
            activate = null; // Older Embeddium versions use ordinary atlas animation.
        }
    }

    static void tick(ClientTickEvent event) {
        if(event.phase != net.minecraftforge.event.TickEvent.Phase.START)return;
        if (activate == null) return;
        var mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (mc.screen == null && !(mc.player.getOffhandItem().getItem() instanceof ElectricScannerItem)) {
            var inventory = mc.player.getInventory();
            int slot = 0;
            while (slot < 9 && !(inventory.getItem(slot).getItem() instanceof ElectricScannerItem)) slot++;
            if (slot == 9) return;
        }
        try {
            activate.invokeExact(lens);
            activate.invokeExact(sparks);
        } catch (Throwable failure) {
            if (failure instanceof Error error) throw error;
            activate = null;
            AppraisalMod.LOGGER.warn("Could not signal scanner sprite visibility", failure);
        }
    }
}
