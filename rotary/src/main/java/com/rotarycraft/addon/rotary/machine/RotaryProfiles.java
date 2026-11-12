package com.rotarycraft.addon.rotary.machine;

import com.rotarycraft.addon.common.kinetics.RotaryProfile;

public final class RotaryProfiles {

    public static final RotaryProfile GRINDER = new RotaryProfile("Grinder", 128.0D, 32.0D);
    public static final RotaryProfile FERMENTER = new RotaryProfile("Fermenter", 32.0D, 128.0D);
    public static final RotaryProfile CENTRIFUGE = new RotaryProfile("Centrifuge", 4.0D, 4096.0D);
    public static final RotaryProfile GAS_ENGINE = new RotaryProfile("Gas Engine", 128.0D, 512.0D);

    private RotaryProfiles() {
    }
}
