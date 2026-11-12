package com.rotarycraft.addon.rotary.machine;

import net.minecraft.world.level.block.entity.BlockEntityType;

public class FermenterBlock extends RotaryMachineBlock<FermenterBlockEntity> {

    public FermenterBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<FermenterBlockEntity> getBlockEntityClass() {
        return FermenterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FermenterBlockEntity> getBlockEntityType() {
        return RotaryMachines.FERMENTER_BE.get();
    }
}
