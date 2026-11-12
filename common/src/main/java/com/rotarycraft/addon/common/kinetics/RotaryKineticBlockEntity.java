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

    protected boolean isWorking() {
        return true;
    }

    @Override
    public float calculateStressApplied() {
        float base = isWorking() || !RotaryKineticsConfig.dynamicLoad()
                ? RotaryMath.stressBase(profile())
                : 0.0F;
        this.lastStressApplied = base;
        return base;
    }

    public boolean hasEnoughSpeed() {
        return Math.abs(this.getSpeed()) >= RotaryMath.requiredRpm(profile());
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
        RotaryProfile profile = this.profile();
        tooltip.add(Component.literal(String.format(Locale.ROOT,
                        "RC: %.1f Nm @ %.1f rad/s (%.2f kW)",
                        profile.torqueNm(), profile.ratedSpeedRadPerSec(), profile.powerW() / 1000.0D))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal(String.format(Locale.ROOT,
                        "Map: %.1f SU base, needs %.1f RPM",
                        RotaryMath.stressBase(profile), RotaryMath.requiredRpm(profile)))
                .withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }
}
