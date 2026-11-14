package com.rotarycraft.addon.common.machine;

import java.util.ArrayList;
import java.util.List;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public final class MachineFluidHandler implements IFluidHandler {

    private final List<FluidTank> tanks;
    private final List<MachineIoMode> modes;

    public MachineFluidHandler(List<FluidTank> inputTanks, FluidTank outputTank) {
        List<FluidTank> all = new ArrayList<>(inputTanks);
        List<MachineIoMode> allModes = new ArrayList<>();
        for (int i = 0; i < inputTanks.size(); i++) {
            allModes.add(MachineIoMode.INPUT);
        }
        all.add(outputTank);
        allModes.add(MachineIoMode.OUTPUT);
        this.tanks = List.copyOf(all);
        this.modes = List.copyOf(allModes);
    }

    public MachineFluidHandler(List<FluidTank> tanks, List<MachineIoMode> modes) {
        if (tanks.size() != modes.size()) {
            throw new IllegalArgumentException("Tank and mode counts must match");
        }
        this.tanks = List.copyOf(tanks);
        this.modes = List.copyOf(modes);
    }

    public FluidTank tank(int tank) {
        return this.tanks.get(tank);
    }

    public MachineIoMode mode(int tank) {
        return this.modes.get(tank);
    }

    @Override
    public int getTanks() {
        return this.tanks.size();
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return this.tanks.get(tank).getFluidInTank(0);
    }

    @Override
    public int getTankCapacity(int tank) {
        return this.tanks.get(tank).getTankCapacity(0);
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return this.modes.get(tank).canInsert() && this.tanks.get(tank).isFluidValid(0, stack);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        FluidTank best = null;
        int accepted = 0;
        for (int i = 0; i < this.tanks.size(); i++) {
            if (!this.modes.get(i).canInsert()) {
                continue;
            }
            int amount = this.tanks.get(i).fill(resource, FluidAction.SIMULATE);
            if (amount > accepted) {
                accepted = amount;
                best = this.tanks.get(i);
            }
        }
        if (best == null || accepted <= 0) {
            return 0;
        }
        return best.fill(resource, action);
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        for (int i = 0; i < this.tanks.size(); i++) {
            if (!this.modes.get(i).canExtract()) {
                continue;
            }
            FluidStack drained = this.tanks.get(i).drain(resource, action);
            if (!drained.isEmpty()) {
                return drained;
            }
        }
        return FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        for (int i = 0; i < this.tanks.size(); i++) {
            if (!this.modes.get(i).canExtract()) {
                continue;
            }
            FluidStack drained = this.tanks.get(i).drain(maxDrain, action);
            if (!drained.isEmpty()) {
                return drained;
            }
        }
        return FluidStack.EMPTY;
    }
}
