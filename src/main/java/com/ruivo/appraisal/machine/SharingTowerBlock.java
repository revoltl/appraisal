package com.ruivo.appraisal.machine;

import com.mojang.serialization.MapCodec;
import com.ruivo.appraisal.AppraisalConfig;
import com.ruivo.appraisal.network.SharingHighlights;
import com.ruivo.appraisal.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

public final class SharingTowerBlock extends BaseEntityBlock {
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 16, 15);

    public SharingTowerBlock(Properties properties) { super(properties); }

    @Override protected MapCodec<? extends BaseEntityBlock> codec() { return simpleCodec(SharingTowerBlock::new); }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PluginBoxBlock.FACING);
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState base = context.getLevel().getBlockState(context.getClickedPos().below());
        return base.is(ModBlocks.PLUGIN_BOX.get())
                ? defaultBlockState().setValue(PluginBoxBlock.FACING, base.getValue(PluginBoxBlock.FACING)) : null;
    }

    @Override protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).is(ModBlocks.PLUGIN_BOX.get());
    }

    @Override protected BlockState updateShape(BlockState state, Direction side, BlockState other,
            LevelAccessor level, BlockPos pos, BlockPos neighbor) {
        if (side == Direction.DOWN) {
            return other.is(ModBlocks.PLUGIN_BOX.get())
                    ? state.setValue(PluginBoxBlock.FACING, other.getValue(PluginBoxBlock.FACING))
                    : Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, side, other, level, pos, neighbor);
    }

    @Override protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor,
                                              BlockPos from, boolean moved) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof SharingTowerBlockEntity tower) tower.updatePower();
    }

    @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SharingTowerBlockEntity(pos, state);
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                         Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer server && level.getBlockEntity(pos) instanceof SharingTowerBlockEntity tower
                && tower.network() != null) {
            var network = tower.network();
            int limit = AppraisalConfig.MAX_SHARING_TOWERS.get();
            if (!player.isShiftKeyDown()) PacketDistributor.sendToPlayer(server, new SharingHighlights(pos, network.highlights()));
            int active = network.activeReceivers();
            player.displayClientMessage(Component.translatable("gui.appraisal.sharing.info",
                    Component.translatable("gui.appraisal.sharing." + tower.status().name().toLowerCase(java.util.Locale.ROOT)),
                    network.enabledCount(), limit < 0 ? "∞" : String.valueOf(limit), active), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.appraisal.sharing.place").withColor(0x6ef6df));
    }
}
