package com.ruivo.appraisal.machine;

import com.mojang.serialization.MapCodec;
import com.ruivo.appraisal.plugin.PluginItem;
import net.neoforged.neoforge.capabilities.Capabilities;
import com.ruivo.appraisal.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

/**
 * 衰变发电机方块。中心区域放衰变输入物、取衰变产物，四个角放插件。
 * 插件槽只接受玩家操作，管道和漏斗碰不到。
 */
public class DecayGeneratorBlock extends BaseEntityBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public DecayGeneratorBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(DecayGeneratorBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return MachineShapes.DECAY_GENERATOR;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DecayGeneratorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return (lvl, pos, st, be) -> {
            if (be instanceof DecayGeneratorBlockEntity generator) {
                generator.tick(lvl, pos, st);
            }
        };
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof DecayGeneratorBlockEntity generator)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (GeneratorCornerInteraction.isCenter(hit, pos)) {
            if (!stack.isEmpty() && generator.isDecayInput(stack)
                    && generator.getInventory().getStackInSlot(DecayGeneratorBlockEntity.SLOT_CENTER).isEmpty()) {
                generator.getInventory().setStackInSlot(DecayGeneratorBlockEntity.SLOT_CENTER,
                        stack.copyWithCount(1));
                stack.shrink(1);
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.5F, 1.0F);
                return ItemInteractionResult.CONSUME;
            }
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        int slot = GeneratorCornerInteraction.slot(hit, pos, DecayGeneratorBlockEntity.PLUGIN_START);
        if (!GeneratorCornerInteraction.canInsert(stack)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        return GeneratorCornerInteraction.insert(generator.pluginInventory(), slot, stack,
                GeneratorCornerInteraction.plugin(stack), level, pos);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof DecayGeneratorBlockEntity generator)) {
            return InteractionResult.PASS;
        }

        if (GeneratorCornerInteraction.isCenter(hit, pos)) {
            ItemStack stored = generator.getInventory().getStackInSlot(DecayGeneratorBlockEntity.SLOT_CENTER);
            if (generator.isDecayOutput(stored)) {
                ItemStack extracted = generator.getInventory().extractItem(
                        DecayGeneratorBlockEntity.SLOT_CENTER, 1, false);
                if (!extracted.isEmpty()) {
                    player.getInventory().placeItemBackInInventory(extracted);
                    level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, 1.0F);
                    return InteractionResult.CONSUME;
                }
            }
            return InteractionResult.PASS;
        }

        int slot = GeneratorCornerInteraction.slot(hit, pos, DecayGeneratorBlockEntity.PLUGIN_START);
        ItemStack extracted = GeneratorCornerInteraction.extract(generator.pluginInventory(), slot);
        if (!extracted.isEmpty()) {
            player.getInventory().placeItemBackInInventory(extracted);
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, 1.0F);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state,
                              @Nullable BlockEntity blockEntity, ItemStack tool) {
        ItemStack drop = new ItemStack(this);
        if (blockEntity instanceof DecayGeneratorBlockEntity generator) {
            drop.set(DataComponents.BLOCK_ENTITY_DATA,
                    CustomData.of(generator.saveWithFullMetadata(level.registryAccess())));
        }
        popResource(level, pos, drop);
    }
}
