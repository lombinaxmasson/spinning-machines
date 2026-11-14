package com.rotarycraft.addon.rotary.heat;

import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import com.rotarycraft.addon.rotary.machine.RotaryProfiles;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class RotaryHeaterBlockEntity extends RotaryFueledHeatSourceBlockEntity {

    public RotaryHeaterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected RotaryProfile profile() {
        return RotaryProfiles.HEATER;
    }

    @Override
    protected int fuelTemperature(int burnTicks) {
        return Mth.clamp(200 + burnTicks / 10, 200, 2000);
    }

    @Override
    protected void serverTick() {
        super.serverTick();
        if (this.temperatureCelsius >= 300 && this.level != null
                && this.level.getGameTime() % 20L == 0L) {
            this.igniteNearbyEntities();
        }
    }

    private void igniteNearbyEntities() {
        AABB area = new AABB(this.worldPosition).inflate(1.5D, 1.0D, 1.5D)
                .move(0.0D, 1.0D, 0.0D);
        for (Entity entity : this.level.getEntities(null, area)) {
            entity.setRemainingFireTicks(Math.max(entity.getRemainingFireTicks(),
                    Math.min(160, this.temperatureCelsius / 25)));
        }
    }
}
