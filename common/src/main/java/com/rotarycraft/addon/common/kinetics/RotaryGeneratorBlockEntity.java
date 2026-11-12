package com.rotarycraft.addon.common.kinetics;

import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class RotaryGeneratorBlockEntity extends GeneratingKineticBlockEntity {

    protected RotaryGeneratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    protected abstract RotaryProfile profile();

    protected float generatedRpm() {
        return RotaryMath.mappedRpm(profile());
    }

    @Override
    public float getGeneratedSpeed() {
        return generatedRpm();
    }

    @Override
    public float calculateAddedStressCapacity() {
        float base = RotaryMath.stressBase(profile());
        this.lastCapacityProvided = base;
        return base;
    }

    protected void onGenerationChanged() {
        this.updateGeneratedRotation();
        this.sendData();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        RotaryProfile profile = this.profile();
        tooltip.add(Component.literal(String.format(Locale.ROOT,
                        "RC engine: %.1f Nm @ %.1f rad/s (%.2f kW)",
                        profile.torqueNm(), profile.ratedSpeedRadPerSec(), profile.powerW() / 1000.0D))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal(String.format(Locale.ROOT,
                        "Map: %.1f SU base, generates %.1f RPM",
                        this.calculateAddedStressCapacity(), Math.abs(this.getGeneratedSpeed())))
                .withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }
}
