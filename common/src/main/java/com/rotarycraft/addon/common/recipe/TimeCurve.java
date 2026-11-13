package com.rotarycraft.addon.common.recipe;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import java.util.Locale;

public enum TimeCurve implements StringRepresentable {

    LINEAR("linear", 0.0D),
    SQRT("sqrt", 0.0D),
    LOG("log", 0.25D),
    FIXED("fixed", 0.0D);

    public static final Codec<TimeCurve> CODEC = Codec.STRING.xmap(TimeCurve::byName, TimeCurve::getSerializedName);

    private final String name;
    private final double defaultFactor;

    TimeCurve(String name, double defaultFactor) {
        this.name = name;
        this.defaultFactor = defaultFactor;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    public double defaultFactor() {
        return this.defaultFactor;
    }

    public float progressPerTick(float ratio, double factor) {
        if (ratio <= 0.0F) {
            return 0.0F;
        }
        return switch (this) {
            case LINEAR -> ratio;
            case SQRT -> (float) Math.sqrt(ratio);
            case LOG -> 1.0F + (float) (Math.log(ratio) / Math.log(2.0D) * Math.max(0.0D, factor));
            case FIXED -> 1.0F;
        };
    }

    public static TimeCurve byName(String name) {
        String normalized = name.toLowerCase(Locale.ROOT);
        for (TimeCurve curve : values()) {
            if (curve.name.equals(normalized)) {
                return curve;
            }
        }
        return LINEAR;
    }
}
