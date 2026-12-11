package com.ruivo.appraisal.machine;

import com.ruivo.appraisal.plugin.PluginItem;
import com.ruivo.appraisal.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;

import javax.annotation.Nullable;

/**
 * 发电机四角插件的右键交互。衰变发电机和熔岩发电机共用。
 */
public final class GeneratorCornerInteraction {

    private GeneratorCornerInteraction() {
    }

    public static boolean isCenter(BlockHitResult hit, BlockPos pos) {
        double x = hit.getLocation().x - pos.getX();
        double z = hit.getLocation().z - pos.getZ();
        return x > 0.25D && x < 0.75D && z > 0.25D && z < 0.75D;
    }

    public static int slot(BlockHitResult hit, BlockPos pos, int pluginStart) {
        double x = hit.getLocation().x - pos.getX();
        double z = hit.getLocation().z - pos.getZ();
        return pluginStart + (x < 0.5D ? 0 : 1) + (z < 0.5D ? 0 : 1) * 2;
    }

    @Nullable
    public static PluginItem plugin(ItemStack stack) {
        return stack.getItem() instanceof PluginItem plugin && stack.is(ModTags.Items.PLUGINS)
                ? plugin : null;
    }

    public static boolean canInsert(ItemStack stack) {
        return stack.getCapability(Capabilities.EnergyStorage.ITEM) != null || plugin(stack) != null;
    }

    public static ItemInteractionResult insert(GeneratorPluginInventory inventory, int slot,
                                                ItemStack held, @Nullable PluginItem plugin,
                                                Level level, BlockPos pos) {
        ItemStack existing = inventory.getStackInSlot(slot);
        if (!existing.isEmpty() && !ItemStack.isSameItemSameComponents(existing, held)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        int maxStack = Math.min(64, held.getMaxStackSize());
        int space = maxStack - existing.getCount();
        if (space <= 0) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        int allowed = Math.min(held.getCount(), space);
        if (plugin != null) {
            int limit = plugin.installLimit();
            if (limit != Integer.MAX_VALUE) {
                allowed = Math.min(allowed, Math.max(0, limit - inventory.countPlugin(plugin)));
            }
        }
        if (allowed <= 0) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        inventory.setStackInSlot(slot,
                held.copyWithCount(existing.isEmpty() ? allowed : existing.getCount() + allowed));
        held.shrink(allowed);
        level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.5F, 1.0F);
        return ItemInteractionResult.CONSUME;
    }

    public static ItemStack extract(GeneratorPluginInventory inventory, int slot) {
        ItemStack stack = inventory.getStackInSlot(slot);
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        return inventory.extractItem(slot, stack.getCount(), false);
    }
}
