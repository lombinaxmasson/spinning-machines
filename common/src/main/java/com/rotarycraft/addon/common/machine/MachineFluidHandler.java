package com.rotarycraft.addon.common.machine;

import java.util.List;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public final class MachineFluidHandler implements IFluidHandler {

    private final List<FluidTank> inputTanks;
    private final FluidTank outputTank;

    public MachineFluidHandler(List<FluidTank> inputTanks, FluidTank outputTank) {
        this.inputTanks = List.copyOf(inputTanks);
        this.outputTank = outputTank;
    }

    @Override
    public int getTanks() {
        return this.inputTanks.size() + 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        if (tank < this.inputTanks.size()) {
            return this.inputTanks.get(tank).getFluidInTank(0);
        }
        return this.outputTank.getFluidInTank(0);
    }

    @Override
    public int getTankCapacity(int tank) {
        if (tank < this.inputTanks.size()) {
            return this.inputTanks.get(tank).getTankCapacity(0);
        }
        return this.outputTank.getTankCapacity(0);
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return tank < this.inputTanks.size() && this.inputTanks.get(tank).isFluidValid(0, stack);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        FluidTank best = null;
        int accepted = 0;
        for (FluidTank tank : this.inputTanks) {
            int amount = tank.fill(resource, FluidAction.SIMULATE);
            if (amount > accepted) {
                accepted = amount;
                best = tank;
            }
        }
        if (best == null || accepted <= 0) {
            return 0;
        }
        return best.fill(resource, action);
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        return this.outputTank.drain(resource, action);
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        return this.outputTank.drain(maxDrain, action);
    }
}
