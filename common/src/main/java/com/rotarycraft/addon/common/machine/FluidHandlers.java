package com.rotarycraft.addon.common.machine;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public final class FluidHandlers {

    private FluidHandlers() {
    }

    public static IFluidHandler inputOnly(FluidTank tank) {
        return new RestrictedTank(tank, true, false);
    }

    public static IFluidHandler outputOnly(FluidTank tank) {
        return new RestrictedTank(tank, false, true);
    }

    private static final class RestrictedTank implements IFluidHandler {

        private final FluidTank tank;
        private final boolean canFill;
        private final boolean canDrain;

        private RestrictedTank(FluidTank tank, boolean canFill, boolean canDrain) {
            this.tank = tank;
            this.canFill = canFill;
            this.canDrain = canDrain;
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tankIndex) {
            return this.tank.getFluidInTank(tankIndex);
        }

        @Override
        public int getTankCapacity(int tankIndex) {
            return this.tank.getTankCapacity(tankIndex);
        }

        @Override
        public boolean isFluidValid(int tankIndex, FluidStack stack) {
            return this.canFill && this.tank.isFluidValid(tankIndex, stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return this.canFill ? this.tank.fill(resource, action) : 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return this.canDrain ? this.tank.drain(resource, action) : FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return this.canDrain ? this.tank.drain(maxDrain, action) : FluidStack.EMPTY;
        }
    }
}
