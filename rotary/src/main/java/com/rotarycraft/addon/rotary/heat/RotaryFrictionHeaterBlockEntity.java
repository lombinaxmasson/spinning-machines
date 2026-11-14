package com.rotarycraft.addon.rotary.heat;

import com.rotarycraft.addon.common.heat.RotaryHeat;
import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import com.rotarycraft.addon.rotary.machine.RotaryProfiles;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class RotaryFrictionHeaterBlockEntity extends RotaryHeatSourceBlockEntity {

    public RotaryFrictionHeaterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected RotaryProfile profile() {
        return RotaryProfiles.FRICTION_HEATER;
    }

    @Override
    protected void serverTick() {
        if (!this.hasEnoughSpeed()) {
            this.targetTemperatureCelsius = RotaryHeat.AMBIENT_CELSIUS;
            return;
        }
        float rpm = Math.abs(this.getTheoreticalSpeed());
        this.targetTemperatureCelsius = Mth.clamp((int) (200.0F + 7.0F * rpm), 200, 2000);
    }

    @Override
    protected boolean isHeatingActive() {
        return this.hasEnoughSpeed();
    }
}
