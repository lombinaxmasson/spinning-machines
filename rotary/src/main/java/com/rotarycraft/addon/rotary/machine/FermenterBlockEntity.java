package com.rotarycraft.addon.rotary.machine;

import com.rotarycraft.addon.rotary.recipe.RotaryRecipeTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class FermenterBlockEntity extends RotaryProcessingBlockEntity {

    public FermenterBlockEntity(BlockPos pos, BlockState state) {
        super(RotaryMachines.FERMENTER_BE.get(), pos, state, RotaryProfiles.FERMENTER,
                RotaryRecipeTypes.FERMENTING.rawType(), 1, 0, 4000);
    }
}
