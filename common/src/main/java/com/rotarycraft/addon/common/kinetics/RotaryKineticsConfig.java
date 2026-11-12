package com.rotarycraft.addon.common.kinetics;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class RotaryKineticsConfig {

    public static final ModConfigSpec SPEC;

    private static final ModConfigSpec.DoubleValue STRESS_SCALE;
    private static final ModConfigSpec.DoubleValue RPM_PER_RAD_PER_SEC;
    private static final ModConfigSpec.IntValue MAX_RPM;
    private static final ModConfigSpec.BooleanValue DYNAMIC_LOAD;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("kinetics");
        STRESS_SCALE = builder
                .comment("Scale applied to RC torque when converting to Create stress units.")
                .defineInRange("stressScale", 1.0D, 0.01D, 100.0D);
        RPM_PER_RAD_PER_SEC = builder
                .comment("Create RPM per RC rad/s. 1/16 maps 4096 rad/s to 256 RPM.")
                .defineInRange("rpmPerRadPerSec", 1.0D / 16.0D, 0.001D, 1.0D);
        MAX_RPM = builder
                .comment("Maximum mapped RPM. Keep this in sync with Create's maxRotationSpeed.")
                .defineInRange("maxRpm", 256, 64, 4096);
        DYNAMIC_LOAD = builder
                .comment("Only apply a machine's stress impact while it is working.")
                .define("dynamicLoad", true);
        builder.pop();
        SPEC = builder.build();
    }

    private RotaryKineticsConfig() {
    }

    public static double stressScale() {
        return SPEC.isLoaded() ? STRESS_SCALE.get() : 1.0D;
    }

    public static double rpmPerRadPerSec() {
        return SPEC.isLoaded() ? RPM_PER_RAD_PER_SEC.get() : 1.0D / 16.0D;
    }

    public static float maxRpm() {
        return SPEC.isLoaded() ? MAX_RPM.get().floatValue() : 256.0F;
    }

    public static boolean dynamicLoad() {
        return !SPEC.isLoaded() || DYNAMIC_LOAD.get();
    }
}
