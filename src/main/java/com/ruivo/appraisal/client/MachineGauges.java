package com.ruivo.appraisal.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

/** 鉴定机和模型训练机共用的电量计和带刻度的冷却液槽。 */
final class MachineGauges {
    private static final ResourceLocation ENERGY_BACK = texture("energy_back");
    private static final ResourceLocation ENERGY_FULL = texture("energy_full");
    private static final ResourceLocation COOLANT_BACK = texture("coolant_back");
    private static final ResourceLocation COOLANT_GLASS = texture("coolant_glass");

    static final int ENERGY_X = 7;
    static final int ENERGY_WIDTH = 8;
    static final int COOLANT_X = 17;
    static final int COOLANT_WIDTH = 14;
    static final int Y = 14;
    static final int HEIGHT = 58;
    private static final int FILL_HEIGHT = HEIGHT - 2;
    private static final int TILE = 16;

    private MachineGauges() {}

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath("appraisal", "textures/gui/" + name + ".png");
    }

    static int fillHeight(int amount, int capacity) {
        if (amount <= 0 || capacity <= 0) return 0;
        return Math.clamp((long) amount * FILL_HEIGHT / capacity, 1, FILL_HEIGHT);
    }

    static void renderEnergy(GuiGraphics g, int left, int top, int energy, int energyMax) {
        int y = top + Y;
        int x = left + ENERGY_X;
        g.blit(ENERGY_BACK, x, y, 0, 0, ENERGY_WIDTH, HEIGHT, ENERGY_WIDTH, HEIGHT);
        int charge = fillHeight(energy, energyMax);
        if (charge > 0) {
            int offset = HEIGHT - 1 - charge;
            g.blit(ENERGY_FULL, x + 1, y + offset, 1, offset, ENERGY_WIDTH - 2, charge, ENERGY_WIDTH, HEIGHT);
        }
    }

    static void render(GuiGraphics g, int left, int top, int energy, int energyMax,
                       FluidStack coolant, int capacity) {
        renderEnergy(g, left, top, energy, energyMax);
        int y = top + Y;
        int x = left + COOLANT_X;
        g.blit(COOLANT_BACK, x, y, 0, 0, COOLANT_WIDTH, HEIGHT, COOLANT_WIDTH, HEIGHT);
        int liquid = fillHeight(coolant.getAmount(), capacity);
        if (liquid > 0) {
            int surface = y + HEIGHT - 1 - liquid;
            renderFluid(g, coolant, x + 1, surface, COOLANT_WIDTH - 2, liquid);
            g.fill(x + 1, surface, x + COOLANT_WIDTH - 1, surface + 1, 0x70FFFFFF);
        }
        RenderSystem.enableBlend();
        try {
            g.blit(COOLANT_GLASS, x, y, 0, 0, COOLANT_WIDTH, HEIGHT, COOLANT_WIDTH, HEIGHT);
        } finally {
            RenderSystem.disableBlend();
        }
    }

    private static void renderFluid(GuiGraphics g, FluidStack stack, int x, int y, int width, int height) {
        IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(stack.getFluid());
        ResourceLocation still = ext.getStillTexture(stack);
        int tint = ext.getTintColor(stack);
        TextureAtlasSprite sprite = still == null ? null
                : Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(still);
        if (sprite == null || sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation())) {
            g.fill(x, y, x + width, y + height, tint);
            return;
        }

        // 从槽底平铺方块图集中的动画帧，只裁掉液面上方和右侧多出的像素。
        g.enableScissor(x, y, x + width, y + height);
        try {
            for (int bottom = y + height; bottom > y; bottom -= TILE) {
                g.blit(x, bottom - TILE, 0, TILE, TILE, sprite,
                        (tint >> 16 & 255) / 255F, (tint >> 8 & 255) / 255F,
                        (tint & 255) / 255F, (tint >>> 24) / 255F);
            }
        } finally {
            g.disableScissor();
        }
    }
}
