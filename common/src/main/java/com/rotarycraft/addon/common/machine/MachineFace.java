package com.rotarycraft.addon.common.machine;

import java.util.Arrays;
import java.util.EnumSet;
import net.minecraft.core.Direction;

public enum MachineFace {

    FRONT,
    BACK,
    LEFT,
    RIGHT,
    TOP,
    BOTTOM;

    public static EnumSet<MachineFace> allFaces() {
        return EnumSet.allOf(MachineFace.class);
    }

    public static EnumSet<MachineFace> allExcept(MachineFace... excluded) {
        EnumSet<MachineFace> faces = allFaces();
        faces.removeAll(Arrays.asList(excluded));
        return faces;
    }

    public static MachineFace relative(Direction facing, Direction side) {
        if (side == facing) {
            return FRONT;
        }
        if (side == facing.getOpposite()) {
            return BACK;
        }
        if (facing.getAxis().isHorizontal()) {
            if (side == Direction.UP) {
                return TOP;
            }
            if (side == Direction.DOWN) {
                return BOTTOM;
            }
            return side == facing.getCounterClockWise() ? LEFT : RIGHT;
        }
        return switch (side) {
            case NORTH -> TOP;
            case SOUTH -> BOTTOM;
            case WEST -> LEFT;
            case EAST -> RIGHT;
            default -> BACK;
        };
    }
}
