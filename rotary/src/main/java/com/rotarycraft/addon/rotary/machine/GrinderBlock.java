package com.rotarycraft.addon.rotary.machine;

import net.minecraft.world.level.block.entity.BlockEntityType;

public class GrinderBlock extends RotaryMachineBlock<GrinderBlockEntity> {

    public GrinderBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<GrinderBlockEntity> getBlockEntityClass() {
        return GrinderBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends GrinderBlockEntity> getBlockEntityType() {
        return RotaryMachines.GRINDER_BE.get();
    }
}
