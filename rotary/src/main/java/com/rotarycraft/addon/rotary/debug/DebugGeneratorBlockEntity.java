package com.rotarycraft.addon.rotary.debug;

import com.rotarycraft.addon.common.kinetics.RotaryGeneratorBlockEntity;
import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

public class DebugGeneratorBlockEntity extends RotaryGeneratorBlockEntity {

    private static final int[] GEARS = {1, 2, 4, 8, 16};

    private DebugGeneratorPreset preset = DebugGeneratorPreset.DC;
    private int gearIndex = 0;

    public DebugGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(DebugBlocks.DEBUG_GENERATOR_BE.get(), pos, state);
    }

    @Override
    protected RotaryProfile profile() {
        return this.preset.profile();
    }

    @Override
    public float getGeneratedSpeed() {
        float rpm = super.generatedRpm() / GEARS[this.gearIndex];
        return KineticBlockEntity.convertToDirection(rpm, this.getBlockState().getValue(DebugGeneratorBlock.FACING));
    }

    @Override
    public float calculateAddedStressCapacity() {
        float base = super.calculateAddedStressCapacity() * GEARS[this.gearIndex];
        this.lastCapacityProvided = base;
        return base;
    }

    @Override
    public void initialize() {
        super.initialize();
        if (!this.hasSource() || this.getGeneratedSpeed() > this.getTheoreticalSpeed()) {
            this.updateGeneratedRotation();
        }
    }

    public InteractionResult cyclePreset(Player player) {
        this.preset = this.preset.next();
        this.onGenerationChanged();
        this.setChanged();
        if (!this.level.isClientSide) {
            player.displayClientMessage(Component.literal("Generator preset: " + this.preset.profile().name())
                    .withStyle(ChatFormatting.AQUA), true);
        }
        return InteractionResult.SUCCESS;
    }

    public InteractionResult cycleGear(Player player) {
        this.gearIndex = (this.gearIndex + 1) % GEARS.length;
        this.onGenerationChanged();
        this.setChanged();
        if (!this.level.isClientSide) {
            player.displayClientMessage(Component.literal("Output gear 1:" + GEARS[this.gearIndex])
                    .withStyle(ChatFormatting.AQUA), true);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("preset", this.preset.ordinal());
        tag.putInt("gear", this.gearIndex);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        DebugGeneratorPreset[] values = DebugGeneratorPreset.values();
        int ordinal = tag.getInt("preset");
        if (ordinal >= 0 && ordinal < values.length) {
            this.preset = values[ordinal];
        }
        int gear = tag.getInt("gear");
        if (gear >= 0 && gear < GEARS.length) {
            this.gearIndex = gear;
        }
    }

    @Override
    public boolean addToGoggleTooltip(java.util.List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("Output gear: 1:" + GEARS[this.gearIndex])
                .withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }
}
