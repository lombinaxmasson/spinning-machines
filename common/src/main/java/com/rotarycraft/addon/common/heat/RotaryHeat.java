package com.rotarycraft.addon.common.heat;

import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class RotaryHeat {

    public static final int AMBIENT_CELSIUS = 20;
    public static final int HEATED_CELSIUS = 200;
    public static final int SUPERHEATED_CELSIUS = 1000;

    private RotaryHeat() {
    }

    public record Info(int temperatureCelsius, HeatLevel level) {
    }

    public interface Source {
        int temperatureCelsius();
    }

    public static HeatLevel levelForTemperature(int temperatureCelsius) {
        if (temperatureCelsius >= SUPERHEATED_CELSIUS) {
            return HeatLevel.SEETHING;
        }
        if (temperatureCelsius >= HEATED_CELSIUS) {
            return HeatLevel.KINDLED;
        }
        return HeatLevel.NONE;
    }

    public static int temperatureForLevel(HeatLevel level) {
        return switch (level) {
            case NONE -> 0;
            case SMOULDERING -> 100;
            case FADING -> 400;
            case KINDLED -> 800;
            case SEETHING -> 1500;
        };
    }

    public static Info scan(Level level, BlockPos pos) {
        int bestTemperature = AMBIENT_CELSIUS;
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = pos.relative(direction);
            BlockEntity blockEntity = level.getBlockEntity(neighbor);
            if (blockEntity instanceof Source source) {
                bestTemperature = Math.max(bestTemperature, source.temperatureCelsius());
                continue;
            }
            HeatLevel heatLevel = BasinBlockEntity.getHeatLevelOf(level.getBlockState(neighbor));
            bestTemperature = Math.max(bestTemperature, temperatureForLevel(heatLevel));
        }
        return new Info(bestTemperature, levelForTemperature(bestTemperature));
    }

    public static int approach(int current, int target) {
        if (target > current) {
            return current + Math.max(1, (target - current) / 8);
        }
        if (target < current) {
            return current - Math.max(1, (current - target) / 24);
        }
        return current;
    }
}
