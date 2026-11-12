package com.rotarycraft.addon.rotary.debug;

import com.rotarycraft.addon.common.kinetics.RotaryProfile;

public enum DebugGeneratorPreset {
    DC("DC Motor", 4.0D, 256.0D),
    STEAM("Steam Engine", 32.0D, 512.0D),
    GAS("Gas Engine", 128.0D, 512.0D),
    JET("Jet Engine", 1024.0D, 65536.0D);

    private final RotaryProfile profile;

    DebugGeneratorPreset(String name, double torqueNm, double ratedSpeedRadPerSec) {
        this.profile = new RotaryProfile(name, torqueNm, ratedSpeedRadPerSec);
    }

    public RotaryProfile profile() {
        return this.profile;
    }

    public DebugGeneratorPreset next() {
        DebugGeneratorPreset[] values = values();
        return values[(this.ordinal() + 1) % values.length];
    }
}
