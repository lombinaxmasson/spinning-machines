package com.rotarycraft.addon.rotary.power;

import com.rotarycraft.addon.common.kinetics.RotaryKineticBlockEntity;
import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import com.rotarycraft.addon.rotary.machine.RotaryProfiles;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class RotaryFeGeneratorBlockEntity extends RotaryKineticBlockEntity {

    public static final float FE_PER_RPM = 1.25F;
    public static final int ENERGY_CAPACITY = 100_000;
    public static final int MAX_EXTRACT = 1_000;

    private int fePerTick() {
        return Math.max(1, Math.round(FE_PER_RPM * Math.abs(this.getSpeed())));
    }

    private final EnergyStorage energy = new EnergyStorage(ENERGY_CAPACITY, 0, MAX_EXTRACT, 0) {
        @Override
        public int receiveEnergy(int toReceive, boolean simulate) {
            int result = super.receiveEnergy(toReceive, simulate);
            if (result > 0 && !simulate) {
                RotaryFeGeneratorBlockEntity.this.setChanged();
            }
            return result;
        }

        @Override
        public int extractEnergy(int toExtract, boolean simulate) {
            int result = super.extractEnergy(toExtract, simulate);
            if (result > 0 && !simulate) {
                RotaryFeGeneratorBlockEntity.this.setChanged();
            }
            return result;
        }
    };

    public RotaryFeGeneratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected RotaryProfile profile() {
        return RotaryProfiles.FE_GENERATOR;
    }

    @Override
    protected boolean isWorking() {
        return this.canGenerate();
    }

    public boolean canGenerate() {
        return this.hasEnoughSpeed() && !this.overStressed
                && this.energy.getEnergyStored() + this.fePerTick() <= ENERGY_CAPACITY;
    }

    public IEnergyStorage energyStorage(Direction side) {
        if (side != null && side == this.getBlockState().getValue(DirectionalKineticBlock.FACING)) {
            return null;
        }
        return this.energy;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level == null || this.level.isClientSide) {
            return;
        }
        if (this.canGenerate()) {
            this.energy.receiveEnergy(this.fePerTick(), false);
        }
        this.pushEnergy();
    }

    private void pushEnergy() {
        if (this.level == null || this.energy.getEnergyStored() <= 0) {
            return;
        }
        for (Direction side : Direction.values()) {
            if (side == this.getBlockState().getValue(DirectionalKineticBlock.FACING)) {
                continue;
            }
            IEnergyStorage target = this.level.getCapability(Capabilities.EnergyStorage.BLOCK,
                    this.worldPosition.relative(side), side.getOpposite());
            if (target == null || !target.canReceive()) {
                continue;
            }
            int accepted = target.receiveEnergy(this.energy.getEnergyStored(), true);
            if (accepted > 0) {
                this.energy.extractEnergy(target.receiveEnergy(accepted, false), false);
            }
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", this.energy.getEnergyStored());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        this.energy.deserializeNBT(registries, IntTag.valueOf(tag.getInt("Energy")));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.translatable("createrotary.goggles.fe_generator",
                        this.canGenerate() ? Component.translatable("createrotary.goggles.running")
                                : Component.translatable("createrotary.goggles.stopped"),
                        this.energy.getEnergyStored(), ENERGY_CAPACITY)
                .withStyle(this.canGenerate() ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
        return added;
    }
}
