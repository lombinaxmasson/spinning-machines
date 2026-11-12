package com.rotarycraft.addon.rotary.machine;

import com.rotarycraft.addon.rotary.recipe.RotaryRecipeTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class GrinderBlockEntity extends RotaryProcessingBlockEntity {

    public GrinderBlockEntity(BlockPos pos, BlockState state) {
        super(RotaryMachines.GRINDER_BE.get(), pos, state, RotaryProfiles.GRINDER,
                RotaryRecipeTypes.GRINDING.rawType(), 1, 1, 4000);
    }
}
