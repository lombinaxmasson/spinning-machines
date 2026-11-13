package com.rotarycraft.addon.common.kinetics;

import com.simibubi.create.content.kinetics.base.IRotate.SpeedLevel;
import net.minecraft.util.Mth;

public final class RotaryMath {

    private static final float MIN_RPM = 1.0F;

    private RotaryMath() {
    }

    public static float mappedRpm(RotaryProfile profile) {
        return mappedRpm(profile.ratedSpeedRadPerSec());
    }

    public static float mappedRpm(double ratedSpeedRadPerSec) {
        double raw = ratedSpeedRadPerSec * RotaryKineticsConfig.rpmPerRadPerSec();
        return Mth.clamp((float) raw, MIN_RPM, RotaryKineticsConfig.maxRpm());
    }

    public static double compensation(RotaryProfile profile) {
        return compensation(profile.ratedSpeedRadPerSec());
    }

    public static double compensation(double ratedSpeedRadPerSec) {
        double raw = ratedSpeedRadPerSec * RotaryKineticsConfig.rpmPerRadPerSec();
        double mapped = mappedRpm(ratedSpeedRadPerSec);
        return raw > mapped ? raw / mapped : 1.0D;
    }

    public static float stressBase(RotaryProfile profile) {
        return stressBase(profile.torqueNm(), profile.ratedSpeedRadPerSec());
    }

    public static float stressBase(double torqueNm, double ratedSpeedRadPerSec) {
        return (float) (torqueNm * RotaryKineticsConfig.stressScale()
                * compensation(ratedSpeedRadPerSec));
    }

    public static float requiredRpm(RotaryProfile profile) {
        return requiredRpm(profile.ratedSpeedRadPerSec());
    }

    public static float requiredRpm(double ratedSpeedRadPerSec) {
        return mappedRpm(ratedSpeedRadPerSec);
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
