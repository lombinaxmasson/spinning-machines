package com.rotarycraft.addon.rotary.engine;

import com.rotarycraft.addon.common.kinetics.RotaryGeneratorBlockEntity;
import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import com.rotarycraft.addon.rotary.machine.RotaryProfiles;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class RotaryWindEngineBlockEntity extends RotaryGeneratorBlockEntity {

    private boolean enabled = true;
    private boolean windy;
    private float windFactor = 1.0F;
    private int checkCooldown = 20;

    public RotaryWindEngineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected RotaryProfile profile() {
        return RotaryProfiles.WIND_ENGINE;
    }

    @Override
    public float getGeneratedSpeed() {
        if (!this.enabled || !this.windy) {
            return 0.0F;
        }
        return KineticBlockEntity.convertToDirection(this.outputRpm(),
                this.getBlockState().getValue(DirectionalKineticBlock.FACING));
    }

    @Override
    public float calculateAddedStressCapacity() {
        if (!this.enabled || !this.windy) {
            this.lastCapacityProvided = 0.0F;
            return 0.0F;
        }
        return super.calculateAddedStressCapacity();
    }

    public boolean isRunningNow() {
        return this.enabled && this.windy;
    }

    public boolean isEnabledNow() {
        return this.enabled;
    }

    public float outputRpm() {
        return Math.abs(this.generatedRpm()) * this.windFactor;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level == null || this.level.isClientSide) {
            return;
        }
        if (--this.checkCooldown > 0) {
            return;
        }
        this.checkCooldown = 20;

        boolean wasWindy = this.windy;
        float previousFactor = this.windFactor;
        this.windy = this.level.canSeeSky(this.worldPosition.above()) && this.worldPosition.getY() >= 60;
        this.windFactor = this.level.isThundering() ? 1.5F : this.level.isRaining() ? 1.25F : 1.0F;
        if (wasWindy != this.windy || previousFactor != this.windFactor) {
            this.onGenerationChanged();
            this.setChanged();
        }
    }

    @Override
    public void initialize() {
        super.initialize();
        if (!this.hasSource() || this.getGeneratedSpeed() > this.getTheoreticalSpeed()) {
            this.updateGeneratedRotation();
        }
    }

    public InteractionResult toggleEnabled(Player player) {
        this.enabled = !this.enabled;
        this.onGenerationChanged();
        this.setChanged();
        if (!this.level.isClientSide) {
            player.displayClientMessage(Component.translatable(
                    "createrotary.engine." + (this.enabled ? "enabled" : "disabled")), true);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putBoolean("Enabled", this.enabled);
        tag.putBoolean("Windy", this.windy);
        tag.putFloat("WindFactor", this.windFactor);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        this.enabled = !tag.contains("Enabled") || tag.getBoolean("Enabled");
        this.windy = tag.getBoolean("Windy");
        this.windFactor = tag.contains("WindFactor") ? tag.getFloat("WindFactor") : 1.0F;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.translatable("createrotary.goggles.engine",
                        Component.translatable("createrotary.engine." + (this.enabled ? "enabled" : "disabled")),
                        this.isRunningNow() ? Component.translatable("createrotary.goggles.running")
                                : Component.translatable("createrotary.goggles.stopped"))
                .withStyle(this.isRunningNow() ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("createrotary.goggles.wind_factor", this.windFactor)
                .withStyle(ChatFormatting.GRAY));
        return added;
    }
}
