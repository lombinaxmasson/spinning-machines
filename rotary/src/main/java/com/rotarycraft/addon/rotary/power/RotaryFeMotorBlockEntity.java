package com.rotarycraft.addon.rotary.power;

import com.rotarycraft.addon.common.kinetics.RotaryGeneratorBlockEntity;
import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import com.rotarycraft.addon.rotary.machine.RotaryProfiles;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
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

public class RotaryFeMotorBlockEntity extends RotaryGeneratorBlockEntity {

    public static final float FE_PER_RPM = 1.25F;
    public static final int ENERGY_CAPACITY = 100_000;
    public static final int MAX_RECEIVE = 1_000;

    private int fePerTick() {
        return Math.max(1, Math.round(FE_PER_RPM * Math.abs(this.generatedRpm())));
    }

    private final EnergyStorage energy = new EnergyStorage(ENERGY_CAPACITY, MAX_RECEIVE, 0, 0) {
        @Override
        public int receiveEnergy(int toReceive, boolean simulate) {
            int result = super.receiveEnergy(toReceive, simulate);
            if (result > 0 && !simulate) {
                RotaryFeMotorBlockEntity.this.setChanged();
            }
            return result;
        }

        @Override
        public int extractEnergy(int toExtract, boolean simulate) {
            int result = super.extractEnergy(toExtract, simulate);
            if (result > 0 && !simulate) {
                RotaryFeMotorBlockEntity.this.setChanged();
            }
            return result;
        }
    };

    private boolean running;

    public RotaryFeMotorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected RotaryProfile profile() {
        return RotaryProfiles.FE_MOTOR;
    }

    public IEnergyStorage energyStorage(Direction side) {
        if (side != null && side == this.getBlockState().getValue(DirectionalKineticBlock.FACING)) {
            return null;
        }
        return this.energy;
    }

    @Override
    public float getGeneratedSpeed() {
        if (!this.running) {
            return 0.0F;
        }
        return KineticBlockEntity.convertToDirection(this.generatedRpm(),
                this.getBlockState().getValue(DirectionalKineticBlock.FACING));
    }

    @Override
    public float calculateAddedStressCapacity() {
        if (!this.running) {
            this.lastCapacityProvided = 0.0F;
            return 0.0F;
        }
        return super.calculateAddedStressCapacity();
    }

    public boolean isRunningNow() {
        return this.running;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level == null || this.level.isClientSide) {
            return;
        }
        this.pullEnergy();
        boolean wasRunning = this.running;
        int cost = fePerTick();
        this.running = this.energy.getEnergyStored() >= cost;
        if (this.running) {
            this.energy.extractEnergy(cost, false);
        }
        if (wasRunning != this.running) {
            this.onGenerationChanged();
            this.setChanged();
            this.sendData();
        }
    }

    private void pullEnergy() {
        if (this.level == null || this.energy.getEnergyStored() >= ENERGY_CAPACITY) {
            return;
        }
        for (Direction side : Direction.values()) {
            if (side == this.getBlockState().getValue(DirectionalKineticBlock.FACING)) {
                continue;
            }
            IEnergyStorage source = this.level.getCapability(Capabilities.EnergyStorage.BLOCK,
                    this.worldPosition.relative(side), side.getOpposite());
            if (source == null || !source.canExtract()) {
                continue;
            }
            int wanted = Math.min(MAX_RECEIVE, ENERGY_CAPACITY - this.energy.getEnergyStored());
            int available = source.extractEnergy(wanted, true);
            if (available > 0) {
                this.energy.receiveEnergy(source.extractEnergy(available, false), false);
            }
        }
    }

    @Override
    public void initialize() {
        super.initialize();
        if (!this.hasSource() || this.getGeneratedSpeed() > this.getTheoreticalSpeed()) {
            this.updateGeneratedRotation();
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", this.energy.getEnergyStored());
        tag.putBoolean("Running", this.running);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        this.energy.deserializeNBT(registries, IntTag.valueOf(tag.getInt("Energy")));
        this.running = tag.getBoolean("Running");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.translatable("createrotary.goggles.fe_motor",
                        this.running ? Component.translatable("createrotary.goggles.running")
                                : Component.translatable("createrotary.goggles.stopped"),
                        this.energy.getEnergyStored(), ENERGY_CAPACITY)
                .withStyle(this.running ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
        return added;
    }
}
