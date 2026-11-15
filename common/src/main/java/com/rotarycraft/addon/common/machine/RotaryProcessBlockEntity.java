package com.rotarycraft.addon.common.machine;

import com.rotarycraft.addon.common.kinetics.RotaryKineticBlockEntity;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class RotaryProcessBlockEntity extends RotaryKineticBlockEntity {

    protected float progress;
    protected float duration = 1.0F;
    protected boolean working;
    private int syncCooldown = 10;

    protected RotaryProcessBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    protected abstract boolean canProcess();

    protected float processDuration() {
        return this.duration;
    }

    protected float progressPerTick() {
        return 1.0F;
    }

    protected abstract boolean processOnce();

    protected float defaultDuration() {
        return 1.0F;
    }

    protected void processServerTick() {
        float previousProgress = this.progress;
        boolean active = false;
        if (this.canProcess()) {
            float step = this.progressPerTick();
            if (step > 0.0F) {
                active = true;
                this.progress += step;
                float processDuration = Math.max(1.0F, this.processDuration());
                int guard = 0;
                while (this.progress >= processDuration && guard++ < 16) {
                    if (!this.processOnce()) {
                        this.progress = processDuration;
                        active = false;
                        break;
                    }
                    this.progress -= processDuration;
                }
            }
        }
        if (this.progress != previousProgress) {
            this.setChanged();
        }
        this.setWorking(active);
    }

    protected void setWorking(boolean working) {
        if (this.working == working) {
            return;
        }
        this.working = working;
        this.setChanged();
        this.onWorkingStateChanged();
    }

    @Override
    protected boolean isWorking() {
        return this.working;
    }

    public boolean isWorkingNow() {
        return this.working;
    }

    public float progressPercent() {
        return Mth.clamp(this.progress / Math.max(1.0F, this.processDuration()), 0.0F, 1.0F);
    }

    public void addPausedProgress(Consumer<Component> tooltip) {
        if (!this.working && this.progress > 0.0F) {
            tooltip.accept(Component.translatable("createrotary.goggles.paused_progress",
                            Math.round(this.progressPercent() * 100.0F))
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level == null || this.level.isClientSide) {
            return;
        }
        this.processServerTick();
        if (--this.syncCooldown <= 0) {
            this.syncCooldown = 10;
            this.sendData();
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putFloat("Progress", this.progress);
        tag.putFloat("Duration", this.duration);
        tag.putBoolean("Working", this.working);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        this.progress = tag.getFloat("Progress");
        this.duration = tag.contains("Duration") ? tag.getFloat("Duration") : this.defaultDuration();
        this.working = tag.getBoolean("Working");
    }
}
