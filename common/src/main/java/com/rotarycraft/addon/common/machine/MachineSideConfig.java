package com.rotarycraft.addon.common.machine;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class MachineSideConfig {

    private final List<ItemRule> itemRules;
    private final Map<Integer, MachineIoMode> itemModes;
    private final List<FluidRule> fluidRules;
    private final Map<Integer, MachineIoMode> fluidModes;

    private MachineSideConfig(List<ItemRule> itemRules, Map<Integer, MachineIoMode> itemModes,
                              List<FluidRule> fluidRules, Map<Integer, MachineIoMode> fluidModes) {
        this.itemRules = List.copyOf(itemRules);
        this.itemModes = Map.copyOf(itemModes);
        this.fluidRules = List.copyOf(fluidRules);
        this.fluidModes = Map.copyOf(fluidModes);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static MachineSideConfig defaults(int inputSlots, int outputSlots,
                                             int inputTanks, int outputTanks, boolean noShaft) {
        EnumSet<MachineFace> faces = noShaft
                ? MachineFace.allFaces()
                : MachineFace.allExcept(MachineFace.FRONT);
        Builder builder = builder();
        int itemSlots = inputSlots + outputSlots;
        if (itemSlots > 0) {
            builder.items(faces, range(itemSlots));
            for (int i = 0; i < inputSlots; i++) {
                builder.itemMode(i, MachineIoMode.INPUT);
            }
            for (int i = inputSlots; i < itemSlots; i++) {
                builder.itemMode(i, MachineIoMode.OUTPUT);
            }
        }
        int tanks = inputTanks + outputTanks;
        if (tanks > 0) {
            builder.fluids(faces, range(tanks));
            for (int i = 0; i < inputTanks; i++) {
                builder.fluidMode(i, MachineIoMode.INPUT);
            }
            for (int i = inputTanks; i < tanks; i++) {
                builder.fluidMode(i, MachineIoMode.OUTPUT);
            }
        }
        return builder.build();
    }

    private static int[] range(int count) {
        int[] values = new int[count];
        for (int i = 0; i < count; i++) {
            values[i] = i;
        }
        return values;
    }

    public int[] itemSlots(MachineFace face) {
        LinkedHashSet<Integer> slots = new LinkedHashSet<>();
        for (ItemRule rule : this.itemRules) {
            if (rule.faces().contains(face)) {
                for (int slot : rule.slots()) {
                    slots.add(slot);
                }
            }
        }
        return slots.stream().mapToInt(Integer::intValue).toArray();
    }

    public int[] fluidTanks(MachineFace face) {
        LinkedHashSet<Integer> tanks = new LinkedHashSet<>();
        for (FluidRule rule : this.fluidRules) {
            if (rule.faces().contains(face)) {
                for (int tank : rule.tanks()) {
                    tanks.add(tank);
                }
            }
        }
        return tanks.stream().mapToInt(Integer::intValue).toArray();
    }

    public MachineIoMode itemMode(int slot) {
        return this.itemModes.getOrDefault(slot, MachineIoMode.NONE);
    }

    public MachineIoMode fluidMode(int tank) {
        return this.fluidModes.getOrDefault(tank, MachineIoMode.NONE);
    }

    public record ItemRule(EnumSet<MachineFace> faces, int[] slots) {

        public ItemRule {
            faces = EnumSet.copyOf(faces);
            slots = slots.clone();
        }

        @Override
        public int[] slots() {
            return this.slots.clone();
        }
    }

    public record FluidRule(EnumSet<MachineFace> faces, int[] tanks) {

        public FluidRule {
            faces = EnumSet.copyOf(faces);
            tanks = tanks.clone();
        }

        @Override
        public int[] tanks() {
            return this.tanks.clone();
        }
    }

    public static final class Builder {

        private final List<ItemRule> itemRules = new ArrayList<>();
        private final Map<Integer, MachineIoMode> itemModes = new TreeMap<>();
        private final List<FluidRule> fluidRules = new ArrayList<>();
        private final Map<Integer, MachineIoMode> fluidModes = new TreeMap<>();

        private Builder() {
        }

        public Builder items(EnumSet<MachineFace> faces, int... slots) {
            if (!faces.isEmpty() && slots.length > 0) {
                this.itemRules.add(new ItemRule(faces, slots));
            }
            return this;
        }

        public Builder itemMode(int slot, MachineIoMode mode) {
            this.itemModes.put(slot, mode);
            return this;
        }

        public Builder fluids(EnumSet<MachineFace> faces, int... tanks) {
            if (!faces.isEmpty() && tanks.length > 0) {
                this.fluidRules.add(new FluidRule(faces, tanks));
            }
            return this;
        }

        public Builder fluidMode(int tank, MachineIoMode mode) {
            this.fluidModes.put(tank, mode);
            return this;
        }

        public MachineSideConfig build() {
            return new MachineSideConfig(this.itemRules, this.itemModes, this.fluidRules, this.fluidModes);
        }
    }
}
