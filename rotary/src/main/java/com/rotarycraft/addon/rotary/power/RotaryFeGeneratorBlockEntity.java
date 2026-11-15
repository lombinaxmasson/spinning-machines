package com.rotarycraft.addon.rotary.power;

import com.rotarycraft.addon.common.kinetics.RotaryKineticBlockEntity;
import com.rotarycraft.addon.common.kinetics.RotaryMath;
import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import com.rotarycraft.addon.rotary.machine.RotaryProfiles;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.IRotate.StressImpact;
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
import net.neoforged.neoforge.energy.IEnergyStorage;

public class RotaryFeGeneratorBlockEntity extends RotaryKineticBlockEntity {

    public static final float FE_PER_RPM = 1.25F;
    public static final int ENERGY_CAPACITY = 100_000;
    public static final int MAX_EXTRACT = 1_000;

    private int fePerTick() {
        return Math.max(1, Math.round(FE_PER_RPM * Math.abs(this.getSpeed())));
    }

    private final RotaryFeBuffer energy = new RotaryFeBuffer(ENERGY_CAPACITY, 0, MAX_EXTRACT, this::setChanged);
    private int syncedEnergy;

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
        return this.hasEnoughSpeed() && this.hasTorqueHeadroom()
                && this.energy.getEnergyStored() < ENERGY_CAPACITY;
    }

    private boolean hasTorqueHeadroom() {
        if (!StressImpact.isEnabled()) {
            return true;
        }
        float speed = Math.abs(this.getTheoreticalSpeed());
        float needed = RotaryMath.stressBase(this.profile()) * speed;
        return this.capacity + 1.0E-3F >= this.stress - this.lastStressApplied * speed + needed;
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
            int generated = Math.min(this.fePerTick(), ENERGY_CAPACITY - this.energy.getEnergyStored());
            this.energy.changeStoredEnergy(generated);
        }
        this.pushEnergy();
        float previousStress = this.lastStressApplied;
        if (previousStress != this.calculateStressApplied()) {
            this.onWorkingStateChanged();
        }
        if (this.syncedEnergy != this.energy.getEnergyStored() && this.level.getGameTime() % 10L == 0L) {
            this.syncedEnergy = this.energy.getEnergyStored();
            this.sendData();
        }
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
            int offered = this.energy.extractEnergy(MAX_EXTRACT, true);
            if (offered > 0) {
                this.energy.extractEnergy(target.receiveEnergy(offered, false), false);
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
