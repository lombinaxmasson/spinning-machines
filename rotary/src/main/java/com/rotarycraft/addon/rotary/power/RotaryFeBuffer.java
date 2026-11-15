package com.rotarycraft.addon.rotary.power;

import net.neoforged.neoforge.energy.EnergyStorage;

final class RotaryFeBuffer extends EnergyStorage {

    private final Runnable onChanged;

    RotaryFeBuffer(int capacity, int maxReceive, int maxExtract, Runnable onChanged) {
        super(capacity, maxReceive, maxExtract);
        this.onChanged = onChanged;
    }

    void changeStoredEnergy(int change) {
        this.energy += change;
        this.onChanged.run();
    }

    @Override
    public int receiveEnergy(int amount, boolean simulate) {
        int received = super.receiveEnergy(amount, simulate);
        if (received > 0 && !simulate) {
            this.onChanged.run();
        }
        return received;
    }

    @Override
    public int extractEnergy(int amount, boolean simulate) {
        int extracted = super.extractEnergy(amount, simulate);
        if (extracted > 0 && !simulate) {
            this.onChanged.run();
        }
        return extracted;
    }
}
