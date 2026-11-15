package com.rotarycraft.addon.rotary.transmission;

import com.simibubi.create.content.kinetics.transmission.SplitShaftBlockEntity;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class RotaryRatioBlockEntity extends SplitShaftBlockEntity {

    protected RotaryRatioBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    protected abstract boolean isSideA(Direction face);

    protected abstract boolean isSideB(Direction face);

    protected abstract float ratioBOverA();

    protected abstract Component ratioLabel();

    @Override
    public float getRotationSpeedModifier(Direction face) {
        boolean sideA = this.isSideA(face);
        boolean sideB = this.isSideB(face);
        if (!sideA && !sideB) {
            return 0.0F;
        }
        if (this.hasSource() && this.isSideB(this.getSourceFacing())) {
            return sideB ? 1.0F : 1.0F / this.ratioBOverA();
        }
        return sideA ? 1.0F : this.ratioBOverA();
    }

    public float speedOnSideA() {
        return this.sideSpeeds()[0];
    }

    public float speedOnSideB() {
        return this.sideSpeeds()[1];
    }

    private float[] sideSpeeds() {
        float own = this.getTheoreticalSpeed();
        if (!this.hasSource()) {
            return new float[]{own, own};
        }
        Direction source = this.getSourceFacing();
        if (this.isSideB(source)) {
            return new float[]{own / this.ratioBOverA(), own};
        }
        return new float[]{own, own * this.ratioBOverA()};
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        this.addRatioTooltip(tooltip::add);
        return added;
    }

    public void addRatioTooltip(Consumer<Component> tooltip) {
        tooltip.accept(this.ratioLabel().copy().withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.literal(String.format(Locale.ROOT,
                        "A %.1f RPM -> B %.1f RPM",
                        Math.abs(this.speedOnSideA()), Math.abs(this.speedOnSideB())))
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
