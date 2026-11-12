package com.rotarycraft.addon.common.kinetics;

import com.simibubi.create.content.kinetics.base.IRotate.SpeedLevel;
import net.minecraft.util.Mth;

public final class RotaryMath {

    private static final float MIN_RPM = 1.0F;

    private RotaryMath() {
    }

    public static float mappedRpm(RotaryProfile profile) {
        double raw = profile.ratedSpeedRadPerSec() * RotaryKineticsConfig.rpmPerRadPerSec();
        return Mth.clamp((float) raw, MIN_RPM, RotaryKineticsConfig.maxRpm());
    }

    public static double compensation(RotaryProfile profile) {
        double raw = profile.ratedSpeedRadPerSec() * RotaryKineticsConfig.rpmPerRadPerSec();
        double mapped = mappedRpm(profile);
        return raw > mapped ? raw / mapped : 1.0D;
    }

    public static float stressBase(RotaryProfile profile) {
        return (float) (profile.torqueNm() * RotaryKineticsConfig.stressScale() * compensation(profile));
    }

    public static float requiredRpm(RotaryProfile profile) {
        return mappedRpm(profile);
    }

    public static double powerW(RotaryProfile profile) {
        return profile.powerW();
    }

    public static SpeedLevel speedLevel(RotaryProfile profile) {
        return SpeedLevel.of(mappedRpm(profile));
    }

    public static float stressAt(RotaryProfile profile, float rpm) {
        return stressBase(profile) * Math.abs(rpm);
    }
}
