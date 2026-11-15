package com.rotarycraft.addon.rotary.special;

import com.rotarycraft.addon.common.kinetics.RotaryMath;
import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import com.rotarycraft.addon.common.machine.MachineFace;
import com.rotarycraft.addon.common.machine.MachineFluidHandler;
import com.rotarycraft.addon.common.machine.MachineIoMode;
import com.rotarycraft.addon.common.machine.MachineSideConfig;
import com.rotarycraft.addon.common.machine.MachineSides;
import com.rotarycraft.addon.common.machine.RotaryItemFluidAccess;
import com.rotarycraft.addon.common.machine.RotaryProcessBlockEntity;
import com.rotarycraft.addon.rotary.machine.RotaryProfiles;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.IRotate.StressImpact;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;

public class GasTankBlockEntity extends RotaryProcessBlockEntity implements RotaryItemFluidAccess {

    public static final int CAPACITY = 1_000_000;
    private static final MachineSideConfig SIDES = MachineSideConfig.builder()
            .fluids(MachineFace.allExcept(MachineFace.FRONT), 0)
            .fluidMode(0, MachineIoMode.BOTH)
            .build();

    private final FluidTank tank = new FluidTank(CAPACITY) {
        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (!GasTankBlockEntity.this.canCompress()) {
                return 0;
            }
            return super.fill(resource, action);
        }

        @Override
        protected void onContentsChanged() {
            GasTankBlockEntity.this.setChanged();
        }
    };
    private final IFluidHandler fluidHandler =
            new MachineFluidHandler(List.of(this.tank), List.of(MachineIoMode.BOTH));

    public GasTankBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected RotaryProfile profile() {
        return RotaryProfiles.GAS_TANK;
    }

    public FluidTank tank() {
        return this.tank;
    }

    @Override
    public IItemHandler getItemHandler(Direction side) {
        return null;
    }

    @Override
    public IFluidHandler getFluidHandler(Direction side) {
        Direction facing = this.getBlockState().getValue(DirectionalKineticBlock.FACING);
        return MachineSides.fluids(facing, side, (MachineFluidHandler) this.fluidHandler, SIDES);
    }

    @Override
    protected boolean canProcess() {
        return false;
    }

    @Override
    protected boolean processOnce() {
        return false;
    }

    @Override
    protected void processServerTick() {
        this.setWorking(this.canCompress() && this.tank.getFluidAmount() < this.tank.getCapacity());
    }

    private boolean canCompress() {
        return this.level != null && this.hasEnoughSpeed() && this.hasTorqueHeadroom();
    }

    private boolean hasTorqueHeadroom() {
        if (!StressImpact.isEnabled()) {
            return true;
        }
        float speed = Math.abs(this.getTheoreticalSpeed());
        if (speed < 1.0E-4F) {
            return false;
        }
        float needed = RotaryMath.stressBase(this.requiredTorqueNm(), this.requiredSpeedRadPerSec()) * speed;
        float own = this.lastStressApplied * speed;
        return this.capacity + 1.0E-3F >= this.stress - own + needed;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        CompoundTag tankTag = new CompoundTag();
        this.tank.writeToNBT(registries, tankTag);
        tag.put("Tank", tankTag);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Tank")) {
            this.tank.readFromNBT(registries, tag.getCompound("Tank"));
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        this.addStatusTooltip(tooltip::add);
        return added;
    }

    public void addStatusTooltip(Consumer<Component> tooltip) {
        if (!this.tank.isEmpty()) {
            tooltip.accept(Component.translatable("createrotary.goggles.tank",
                            this.tank.getFluid().getHoverName(), this.tank.getFluidAmount(),
                            this.tank.getCapacity())
                    .withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.accept(Component.translatable("createrotary.goggles.empty_tank")
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
        boolean powered = this.canCompress();
        tooltip.accept(Component.translatable(powered
                        ? "createrotary.goggles.compressing" : "createrotary.goggles.no_power")
                .withStyle(powered ? ChatFormatting.GREEN : ChatFormatting.RED));
    }
}
