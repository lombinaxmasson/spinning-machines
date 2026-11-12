package com.rotarycraft.addon.rotary.debug;

import com.rotarycraft.addon.common.kinetics.RotaryProfile;

public enum DebugConsumerPreset {
    GRINDER("Grinder", 128.0D, 32.0D),
    COMPACTOR("Compactor", 4096.0D, 64.0D),
    PULSE_FURNACE("Pulse Furnace", 1.0D, 131072.0D);

    private final RotaryProfile profile;

    DebugConsumerPreset(String name, double torqueNm, double ratedSpeedRadPerSec) {
        this.profile = new RotaryProfile(name, torqueNm, ratedSpeedRadPerSec);
    }

    public RotaryProfile profile() {
        return this.profile;
    }

    public DebugConsumerPreset next() {
        DebugConsumerPreset[] values = values();
        return values[(this.ordinal() + 1) % values.length];
    }
}
