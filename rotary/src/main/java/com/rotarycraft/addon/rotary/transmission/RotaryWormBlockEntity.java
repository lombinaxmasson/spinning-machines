package com.rotarycraft.addon.rotary.transmission;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class RotaryWormBlockEntity extends RotaryRatioBlockEntity {

    public RotaryWormBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected boolean isSideA(Direction face) {
        return face.getAxis() == this.getBlockState().getValue(RotaryWormBlock.AXIS);
    }

    @Override
    protected boolean isSideB(Direction face) {
        return face == this.getBlockState().getValue(RotaryWormBlock.OUTPUT);
    }

    @Override
    protected float ratioBOverA() {
        return 1.0F / 64.0F;
    }

    @Override
    protected Component ratioLabel() {
        return Component.translatable("createrotary.transmission.worm");
    }
}
