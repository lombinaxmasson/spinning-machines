package com.rotarycraft.addon.common.kinetics;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class RotaryKineticBlockEntity extends KineticBlockEntity {

    protected RotaryKineticBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    protected abstract RotaryProfile profile();

    public double requiredTorqueNm() {
        return this.profile().torqueNm();
    }

    public double requiredSpeedRadPerSec() {
        return this.profile().ratedSpeedRadPerSec();
    }

    public float requiredRpm() {
        return RotaryMath.requiredRpm(this.requiredSpeedRadPerSec());
    }

    public float networkTorqueNm() {
        float speed = Math.abs(this.getTheoreticalSpeed());
        return speed < 1.0E-4F ? 0.0F : this.capacity / speed;
    }

    protected boolean isWorking() {
        return true;
    }

    @Override
    public float calculateStressApplied() {
        float base = this.isWorking() || !RotaryKineticsConfig.dynamicLoad()
                ? RotaryMath.stressBase(this.requiredTorqueNm(), this.requiredSpeedRadPerSec())
                : 0.0F;
        this.lastStressApplied = base;
        return base;
    }

    public boolean hasEnoughSpeed() {
        return Math.abs(this.getSpeed()) >= this.requiredRpm();
    }

    protected void onWorkingStateChanged() {
        if (this.hasLevel() && !this.level.isClientSide && this.hasNetwork()) {
            this.getOrCreateNetwork().updateStressFor(this, this.calculateStressApplied());
            this.getOrCreateNetwork().updateStress();
        }
        this.sendData();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        double torque = this.requiredTorqueNm();
        double speed = this.requiredSpeedRadPerSec();
        tooltip.add(Component.literal(String.format(Locale.ROOT,
                        "RC: %.1f Nm @ %.1f rad/s (%.2f kW)",
                        torque, speed, torque * speed / 1000.0D))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal(String.format(Locale.ROOT,
                        "Map: %.1f SU base, needs %.1f RPM",
                        RotaryMath.stressBase(torque, speed), this.requiredRpm()))
                .withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }
}
