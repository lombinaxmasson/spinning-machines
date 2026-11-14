package com.rotarycraft.addon.rotary.heat;

import com.rotarycraft.addon.common.heat.RotaryHeat;
import com.rotarycraft.addon.common.kinetics.RotaryKineticBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

public abstract class RotaryHeatSourceBlockEntity extends RotaryKineticBlockEntity implements RotaryHeat.Source {

    protected int temperatureCelsius = RotaryHeat.AMBIENT_CELSIUS;
    protected int targetTemperatureCelsius = RotaryHeat.AMBIENT_CELSIUS;
    private boolean lastActive;
    private int syncCooldown = 10;

    protected RotaryHeatSourceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public int temperatureCelsius() {
        return this.temperatureCelsius;
    }

    @Override
    protected boolean isWorking() {
        return this.isHeatingActive();
    }

    protected boolean isHeatingActive() {
        return this.targetTemperatureCelsius > RotaryHeat.AMBIENT_CELSIUS;
    }

    protected abstract void serverTick();

    public IItemHandler getItemHandler(Direction side) {
        return null;
    }

    public ItemInteractionResult tryInsertFuel(Player player, InteractionHand hand, Direction side) {
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    public InteractionResult tryExtractOutput(Player player) {
        return InteractionResult.PASS;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level == null || this.level.isClientSide) {
            return;
        }
        this.serverTick();
        this.temperatureCelsius = RotaryHeat.approach(this.temperatureCelsius, this.targetTemperatureCelsius);
        if (this.temperatureCelsius != this.targetTemperatureCelsius) {
            this.setChanged();
        }
        this.updateHeatState();
        boolean activeNow = this.isHeatingActive();
        if (activeNow != this.lastActive) {
            this.lastActive = activeNow;
            this.onWorkingStateChanged();
        }
        if (--this.syncCooldown <= 0) {
            this.syncCooldown = 10;
            this.sendData();
        }
    }

    private void updateHeatState() {
        BlockState state = this.getBlockState();
        if (!state.hasProperty(RotaryHeatSourceBlock.HEAT_LEVEL)) {
            return;
        }
        HeatLevel heatLevel = RotaryHeat.levelForTemperature(this.temperatureCelsius);
        if (state.getValue(RotaryHeatSourceBlock.HEAT_LEVEL) != heatLevel) {
            this.level.setBlock(this.worldPosition,
                    state.setValue(RotaryHeatSourceBlock.HEAT_LEVEL, heatLevel), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Temperature", this.temperatureCelsius);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        this.temperatureCelsius = tag.contains("Temperature")
                ? tag.getInt("Temperature") : RotaryHeat.AMBIENT_CELSIUS;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.translatable("createrotary.goggles.temperature_only", this.temperatureCelsius)
                .withStyle(this.temperatureCelsius >= RotaryHeat.HEATED_CELSIUS
                        ? ChatFormatting.RED : ChatFormatting.GRAY));
        tooltip.add(Component.literal(String.format(Locale.ROOT, "Heat level: %s",
                        RotaryHeat.levelForTemperature(this.temperatureCelsius).getSerializedName()))
                .withStyle(ChatFormatting.DARK_GRAY));
        return added;
    }
}
