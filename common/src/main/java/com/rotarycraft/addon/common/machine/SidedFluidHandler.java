package com.rotarycraft.addon.common.machine;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

final class SidedFluidHandler implements IFluidHandler {

    private final MachineFluidHandler parent;
    private final int[] tanks;

    SidedFluidHandler(MachineFluidHandler parent, int[] tanks) {
        this.parent = parent;
        this.tanks = tanks.clone();
    }

    @Override
    public int getTanks() {
        return this.tanks.length;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return this.parent.getFluidInTank(this.tanks[tank]);
    }

    @Override
    public int getTankCapacity(int tank) {
        return this.parent.getTankCapacity(this.tanks[tank]);
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        int parentTank = this.tanks[tank];
        return this.parent.mode(parentTank).canInsert() && this.parent.isFluidValid(parentTank, stack);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        FluidTank best = null;
        int accepted = 0;
        for (int tank : this.tanks) {
            if (!this.parent.mode(tank).canInsert()) {
                continue;
            }
            int amount = this.parent.tank(tank).fill(resource, FluidAction.SIMULATE);
            if (amount > accepted) {
                accepted = amount;
                best = this.parent.tank(tank);
            }
        }
        if (best == null || accepted <= 0) {
            return 0;
        }
        return best.fill(resource, action);
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        for (int tank : this.tanks) {
            if (!this.parent.mode(tank).canExtract()) {
                continue;
            }
            FluidStack drained = this.parent.tank(tank).drain(resource, action);
            if (!drained.isEmpty()) {
                return drained;
            }
        }
        return FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        for (int tank : this.tanks) {
            if (!this.parent.mode(tank).canExtract()) {
                continue;
            }
            FluidStack drained = this.parent.tank(tank).drain(maxDrain, action);
            if (!drained.isEmpty()) {
                return drained;
            }
        }
        return FluidStack.EMPTY;
    }
}
