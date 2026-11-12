package com.rotarycraft.addon.rotary.agriculture;

import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;

public class CanolaCropBlock extends CropBlock {

    public CanolaCropBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return RotaryAgriculture.CANOLA_SEEDS.get();
    }
}
