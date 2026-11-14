package com.rotarycraft.addon.rotary.heat;

import com.rotarycraft.addon.common.machine.RotaryMachineBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

public class RotaryHeatSourceBlock<T extends RotaryHeatSourceBlockEntity> extends RotaryMachineBlock<T> {

    public static final EnumProperty<HeatLevel> HEAT_LEVEL = BlazeBurnerBlock.HEAT_LEVEL;

    private final Class<T> blockEntityClass;
    private final Supplier<BlockEntityType<? extends T>> blockEntityType;

    public RotaryHeatSourceBlock(Properties properties, Class<T> blockEntityClass,
                                 Supplier<BlockEntityType<? extends T>> blockEntityType) {
        super(properties);
        this.blockEntityClass = blockEntityClass;
        this.blockEntityType = blockEntityType;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HEAT_LEVEL);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        return this.onBlockEntityUseItemOn(level, pos,
                be -> be.tryInsertFuel(player, hand, hitResult.getDirection()));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hitResult) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        return this.onBlockEntityUse(level, pos, be -> {
            if (be.getItemHandler(hitResult.getDirection()) == null) {
                return InteractionResult.PASS;
            }
            return be.tryExtractOutput(player);
        });
    }

    @Override
    public Class<T> getBlockEntityClass() {
        return this.blockEntityClass;
    }

    @Override
    public BlockEntityType<? extends T> getBlockEntityType() {
        return this.blockEntityType.get();
    }
}
