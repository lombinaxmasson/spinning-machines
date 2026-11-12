package com.rotarycraft.addon.rotary.machine;

import com.rotarycraft.addon.rotary.recipe.RotaryRecipeTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class CentrifugeBlockEntity extends RotaryProcessingBlockEntity {

    public CentrifugeBlockEntity(BlockPos pos, BlockState state) {
        super(RotaryMachines.CENTRIFUGE_BE.get(), pos, state, RotaryProfiles.CENTRIFUGE,
                RotaryRecipeTypes.CENTRIFUGING.rawType(), 1, 3, 10000);
    }
}
