package com.ruivo.appraisal.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.ruivo.appraisal.machine.LavaGeneratorBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import org.joml.Matrix4f;

/**
 * 熔岩发电机的液面。内层是熔岩，外层是冷却液环；两层的液面高度各自按 8000 mB 比例计算。
 */
public class LavaGeneratorRenderer implements BlockEntityRenderer<LavaGeneratorBlockEntity> {

    private static final float FLOOR_Y = 2.0F;
    private static final float DEPTH = 10.0F;

    public LavaGeneratorRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(LavaGeneratorBlockEntity generator, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (generator.getLevel() == null) {
            return;
        }
        int light = LevelRenderer.getLightColor(generator.getLevel(), generator.getBlockPos().above());
        FluidStack hot = generator.getHotFluid();
        if (!hot.isEmpty()) {
            float y = FLOOR_Y + DEPTH * hot.getAmount() / (float) LavaGeneratorBlockEntity.HOT_CAPACITY;
            surface(pose, buffers, hot, 5.0F, 5.0F, 11.0F, 11.0F, y, light);
        }
        FluidStack coolant = generator.getCoolantFluid();
        if (!coolant.isEmpty()) {
            float y = FLOOR_Y + DEPTH * coolant.getAmount()
                    / (float) LavaGeneratorBlockEntity.COOLANT_CAPACITY;
            // outer ring: four long strips plus four corner squares
            surface(pose, buffers, coolant, 2.0F, 4.0F, 4.0F, 12.0F, y, light);
            surface(pose, buffers, coolant, 12.0F, 4.0F, 14.0F, 12.0F, y, light);
            surface(pose, buffers, coolant, 4.0F, 2.0F, 12.0F, 4.0F, y, light);
            surface(pose, buffers, coolant, 4.0F, 12.0F, 12.0F, 14.0F, y, light);
            surface(pose, buffers, coolant, 2.0F, 2.0F, 4.0F, 4.0F, y, light);
            surface(pose, buffers, coolant, 12.0F, 2.0F, 14.0F, 4.0F, y, light);
            surface(pose, buffers, coolant, 2.0F, 12.0F, 4.0F, 14.0F, y, light);
            surface(pose, buffers, coolant, 12.0F, 12.0F, 14.0F, 14.0F, y, light);
        }
        renderItems(generator, pose, buffers, packedLight, packedOverlay, partialTick);
    }

    private static void renderItems(LavaGeneratorBlockEntity generator, PoseStack pose,
                                    MultiBufferSource buffers, int packedLight, int packedOverlay,
                                    float partialTick) {
        if (generator.getLevel() == null) {
            return;
        }
        float time = (generator.getLevel().getGameTime() + partialTick) / 20.0F;
        ItemStack center = generator.getInventory().getStackInSlot(LavaGeneratorBlockEntity.SLOT_CENTER);
        if (!center.isEmpty()) {
            pose.pushPose();
            pose.translate(0.5D, 1.075D + Math.sin(time * 1.4F) * 0.045D, 0.5D);
            pose.mulPose(Axis.YP.rotationDegrees((time * 45.0F) % 360.0F));
            pose.scale(0.4F, 0.4F, 0.4F);
            Minecraft.getInstance().getItemRenderer().renderStatic(center, ItemDisplayContext.FIXED,
                    packedLight, packedOverlay, pose, buffers, null, 0);
            pose.popPose();
        }
        for (int index = 0; index < LavaGeneratorBlockEntity.PLUGIN_COUNT; index++) {
            ItemStack plugin = generator.getInventory()
                    .getStackInSlot(LavaGeneratorBlockEntity.PLUGIN_START + index);
            if (plugin.isEmpty()) {
                continue;
            }
            double x = index % 2 == 0 ? 0.25D : 0.75D;
            double z = index < 2 ? 0.25D : 0.75D;
            pose.pushPose();
            pose.translate(x, 0.99D + Math.sin(time * 1.4F + index) * 0.03D, z);
            pose.mulPose(Axis.YP.rotationDegrees((time * 40.0F + index * 90.0F) % 360.0F));
            pose.scale(0.28F, 0.28F, 0.28F);
            Minecraft.getInstance().getItemRenderer().renderStatic(plugin, ItemDisplayContext.FIXED,
                    packedLight, packedOverlay, pose, buffers, null, 0);
            pose.popPose();
        }
    }

    private static void surface(PoseStack pose, MultiBufferSource buffers, FluidStack stack,
                                float x0, float z0, float x1, float z1, float y, int light) {
        Fluid fluid = stack.getFluid();
        IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(fluid);
        ResourceLocation texture = ext.getStillTexture(stack);
        if (texture == null) {
            return;
        }
        TextureAtlasSprite sprite = Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(texture);
        int tint = ext.getTintColor(stack);
        float red = ((tint >> 16) & 0xFF) / 255.0F;
        float green = ((tint >> 8) & 0xFF) / 255.0F;
        float blue = (tint & 0xFF) / 255.0F;

        VertexConsumer consumer = buffers.getBuffer(RenderType.translucent());
        Matrix4f matrix = pose.last().pose();
        consumer.addVertex(matrix, x0 / 16.0F, y / 16.0F, z0 / 16.0F)
                .setColor(red, green, blue, 1.0F)
                .setUv(sprite.getU(x0 / 16.0F), sprite.getV(z0 / 16.0F))
                .setUv2(light, 0)
                .setNormal(0.0F, 1.0F, 0.0F);
        consumer.addVertex(matrix, x0 / 16.0F, y / 16.0F, z1 / 16.0F)
                .setColor(red, green, blue, 1.0F)
                .setUv(sprite.getU(x0 / 16.0F), sprite.getV(z1 / 16.0F))
                .setUv2(light, 0)
                .setNormal(0.0F, 1.0F, 0.0F);
        consumer.addVertex(matrix, x1 / 16.0F, y / 16.0F, z1 / 16.0F)
                .setColor(red, green, blue, 1.0F)
                .setUv(sprite.getU(x1 / 16.0F), sprite.getV(z1 / 16.0F))
                .setUv2(light, 0)
                .setNormal(0.0F, 1.0F, 0.0F);
        consumer.addVertex(matrix, x1 / 16.0F, y / 16.0F, z0 / 16.0F)
                .setColor(red, green, blue, 1.0F)
                .setUv(sprite.getU(x1 / 16.0F), sprite.getV(z0 / 16.0F))
                .setUv2(light, 0)
                .setNormal(0.0F, 1.0F, 0.0F);
    }
}
