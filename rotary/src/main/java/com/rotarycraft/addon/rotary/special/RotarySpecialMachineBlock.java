package com.rotarycraft.addon.rotary.special;

import com.rotarycraft.addon.common.machine.RotaryItemFluidAccess;
import com.rotarycraft.addon.common.machine.RotaryMachineBlock;
import java.util.function.Supplier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public abstract class RotarySpecialMachineBlock<T extends BlockEntity & RotaryItemFluidAccess>
        extends RotaryMachineBlock<T> {

    private final Class<T> blockEntityClass;
    private final Supplier<BlockEntityType<? extends T>> blockEntityType;

    protected RotarySpecialMachineBlock(Properties properties, Class<T> blockEntityClass,
                                        Supplier<BlockEntityType<? extends T>> blockEntityType) {
        super(properties);
        this.blockEntityClass = blockEntityClass;
        this.blockEntityType = blockEntityType;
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
