package com.rotarycraft.addon.common.kinetics;

public record RotaryProfile(String name, double torqueNm, double ratedSpeedRadPerSec) {

    public double powerW() {
        return torqueNm * ratedSpeedRadPerSec;
    }
}
