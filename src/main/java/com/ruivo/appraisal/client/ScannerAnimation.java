package com.ruivo.appraisal.client;

import com.ruivo.appraisal.AppraisalMod;
import com.ruivo.appraisal.item.ElectricScannerItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.TextureAtlasStitchedEvent;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/** Some GUI render paths skip Sodium's quad visibility tracking. Keep just the two
 * animated layers active when the scanner can be shown, without changing pack options. */
final class ScannerAnimation {
    private static TextureAtlasSprite lens, sparks;
    private static MethodHandle activate;

    static void stitched(TextureAtlasStitchedEvent event) {
        var atlas = event.getAtlas();
        if (!atlas.location().equals(InventoryMenu.BLOCK_ATLAS) || !ModList.get().isLoaded("sodium")) return;
        lens = atlas.getSprite(ResourceLocation.fromNamespaceAndPath("appraisal", "item/electric_scanner"));
        sparks = atlas.getSprite(ResourceLocation.fromNamespaceAndPath("appraisal", "item/electric_scanner_overlay"));
        try {
            Class<?> api = Class.forName("net.caffeinemc.mods.sodium.api.texture.SpriteUtil");
            activate = MethodHandles.publicLookup().findVirtual(api, "markSpriteActive",
                    MethodType.methodType(void.class, TextureAtlasSprite.class)).bindTo(api.getField("INSTANCE").get(null));
        } catch (ReflectiveOperationException | LinkageError unavailable) {
            activate = null; // Older Sodium versions use ordinary atlas animation.
        }
    }

    static void tick(ClientTickEvent.Pre event) {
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
