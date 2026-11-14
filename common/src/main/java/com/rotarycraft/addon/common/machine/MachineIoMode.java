package com.rotarycraft.addon.common.machine;

public enum MachineIoMode {

    NONE,
    INPUT,
    OUTPUT,
    BOTH;

    public boolean canInsert() {
        return this == INPUT || this == BOTH;
    }

    public boolean canExtract() {
        return this == OUTPUT || this == BOTH;
    }
}
