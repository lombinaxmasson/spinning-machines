package com.rotarycraft.addon.rotary.machine;

import net.minecraft.world.level.block.entity.BlockEntityType;

public class CentrifugeBlock extends RotaryMachineBlock<CentrifugeBlockEntity> {

    public CentrifugeBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<CentrifugeBlockEntity> getBlockEntityClass() {
        return CentrifugeBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CentrifugeBlockEntity> getBlockEntityType() {
        return RotaryMachines.CENTRIFUGE_BE.get();
    }
}
