package com.rotarycraft.addon.common.machine;

import java.util.function.Supplier;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class RotaryProcessingBlock extends RotaryMachineBlock<RotaryProcessingBlockEntity> {

    private final Supplier<BlockEntityType<? extends RotaryProcessingBlockEntity>> blockEntityType;

    public RotaryProcessingBlock(Properties properties,
                                 Supplier<BlockEntityType<? extends RotaryProcessingBlockEntity>> blockEntityType) {
        super(properties);
        this.blockEntityType = blockEntityType;
    }

    @Override
    public Class<RotaryProcessingBlockEntity> getBlockEntityClass() {
        return RotaryProcessingBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RotaryProcessingBlockEntity> getBlockEntityType() {
        return this.blockEntityType.get();
    }
}
