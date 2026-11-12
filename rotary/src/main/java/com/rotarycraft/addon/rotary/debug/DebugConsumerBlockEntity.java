package com.rotarycraft.addon.rotary.debug;

import com.rotarycraft.addon.common.kinetics.RotaryKineticBlockEntity;
import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

public class DebugConsumerBlockEntity extends RotaryKineticBlockEntity {

    private DebugConsumerPreset preset = DebugConsumerPreset.GRINDER;
    private boolean active = true;

    public DebugConsumerBlockEntity(BlockPos pos, BlockState state) {
        super(DebugBlocks.DEBUG_CONSUMER_BE.get(), pos, state);
    }

    @Override
    protected RotaryProfile profile() {
        return this.preset.profile();
    }

    @Override
    protected boolean isWorking() {
        return this.active;
    }

    public InteractionResult cyclePreset(Player player) {
        this.preset = this.preset.next();
        this.onWorkingStateChanged();
        this.setChanged();
        if (!this.level.isClientSide) {
            player.displayClientMessage(Component.literal("Consumer preset: " + this.preset.profile().name())
                    .withStyle(ChatFormatting.AQUA), true);
        }
        return InteractionResult.SUCCESS;
    }

    public InteractionResult toggleActive(Player player) {
        this.active = !this.active;
        this.onWorkingStateChanged();
        this.setChanged();
        if (!this.level.isClientSide) {
            player.displayClientMessage(Component.literal("Consumer active: " + this.active)
                    .withStyle(ChatFormatting.AQUA), true);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("preset", this.preset.ordinal());
        tag.putBoolean("active", this.active);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        DebugConsumerPreset[] values = DebugConsumerPreset.values();
        int ordinal = tag.getInt("preset");
        if (ordinal >= 0 && ordinal < values.length) {
            this.preset = values[ordinal];
        }
        this.active = !tag.contains("active") || tag.getBoolean("active");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("Active: " + this.active + ", speed ok: " + this.hasEnoughSpeed())
                .withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }
}
