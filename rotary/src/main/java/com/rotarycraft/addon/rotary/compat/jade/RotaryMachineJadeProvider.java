package com.rotarycraft.addon.rotary.compat.jade;

import com.rotarycraft.addon.common.heat.RotaryHeat;
import com.rotarycraft.addon.common.machine.RotaryProcessingBlockEntity;
import com.rotarycraft.addon.rotary.RotaryAddon;
import com.rotarycraft.addon.rotary.engine.RotaryFuelEngineBlockEntity;
import com.rotarycraft.addon.rotary.engine.RotaryWindEngineBlockEntity;
import com.rotarycraft.addon.rotary.heat.RotaryHeatSourceBlockEntity;
import com.rotarycraft.addon.rotary.machine.BigFurnaceBlockEntity;
import com.rotarycraft.addon.rotary.machine.GasEngineBlockEntity;
import com.rotarycraft.addon.rotary.machine.LavaMakerBlockEntity;
import com.rotarycraft.addon.rotary.machine.ObsidianBlockEntity;
import com.rotarycraft.addon.rotary.power.RotaryFeGeneratorBlockEntity;
import com.rotarycraft.addon.rotary.power.RotaryFeMotorBlockEntity;
import com.rotarycraft.addon.rotary.transmission.RotaryRatioBlockEntity;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum RotaryMachineJadeProvider implements IBlockComponentProvider {

    INSTANCE;

    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(RotaryAddon.MOD_ID, "machine");

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (accessor.getBlockEntity() instanceof RotaryProcessingBlockEntity machine) {
            if (!machine.isHeatOnly()) {
                tooltip.add(Component.translatable("createrotary.goggles.requirement",
                                number(machine.requiredTorqueNm()), number(machine.requiredRpm()))
                        .withStyle(ChatFormatting.GRAY));
                tooltip.add(Component.translatable("createrotary.goggles.actual",
                                number(machine.networkTorqueNm()),
                                number(Math.abs(machine.getTheoreticalSpeed())))
                        .withStyle(ChatFormatting.DARK_GRAY));
            }

            int requiredTemperature = machine.requiredTemperatureCelsius();
            if (requiredTemperature > 0) {
                tooltip.add(Component.translatable("createrotary.goggles.temperature",
                                machine.temperatureCelsius(), requiredTemperature)
                        .withStyle(machine.hasEnoughTemperatureNow() ? ChatFormatting.GRAY : ChatFormatting.RED));
            } else if (machine.temperatureCelsius() > RotaryHeat.AMBIENT_CELSIUS) {
                tooltip.add(Component.translatable("createrotary.goggles.temperature_only",
                                machine.temperatureCelsius())
                        .withStyle(ChatFormatting.GRAY));
            }

            if (!machine.hasRecipeNow()) {
                tooltip.add(Component.translatable("createrotary.goggles.no_recipe")
                        .withStyle(ChatFormatting.DARK_GRAY));
            } else if (!machine.hasEnoughSpeedNow()) {
                tooltip.add(Component.translatable("createrotary.goggles.too_slow")
                        .withStyle(ChatFormatting.RED));
            } else if (!machine.hasHeatNow()) {
                tooltip.add(Component.translatable("createrotary.goggles.needs_heat")
                        .withStyle(ChatFormatting.RED));
            } else if (!machine.hasEnoughTemperatureNow()) {
                tooltip.add(Component.translatable("createrotary.goggles.needs_temperature", requiredTemperature)
                        .withStyle(ChatFormatting.RED));
            } else if (!machine.hasTorqueHeadroomNow()) {
                tooltip.add(Component.translatable("createrotary.goggles.low_torque")
                        .withStyle(ChatFormatting.RED));
            } else if (machine.isOutputBlockedNow()) {
                tooltip.add(Component.translatable("createrotary.goggles.output_full")
                        .withStyle(ChatFormatting.GOLD));
            } else {
                int percent = Math.round(machine.progressPercent() * 100.0F);
                tooltip.add(Component.translatable("createrotary.goggles.working", percent)
                        .withStyle(ChatFormatting.GREEN));
            }

            addTank(tooltip, "createrotary.goggles.input_tank", machine.inputTank());
            addTank(tooltip, "createrotary.goggles.output_tank", machine.outputTank());
        } else if (accessor.getBlockEntity() instanceof RotaryHeatSourceBlockEntity source) {
            tooltip.add(Component.translatable("createrotary.goggles.temperature_only",
                            source.temperatureCelsius())
                    .withStyle(source.temperatureCelsius() >= RotaryHeat.HEATED_CELSIUS
                            ? ChatFormatting.RED : ChatFormatting.GRAY));
        } else if (accessor.getBlockEntity() instanceof BigFurnaceBlockEntity furnace) {
            tooltip.add(Component.translatable("createrotary.goggles.temperature",
                            furnace.temperatureCelsius(), BigFurnaceBlockEntity.SMELT_TEMPERATURE)
                    .withStyle(furnace.temperatureCelsius() >= BigFurnaceBlockEntity.SMELT_TEMPERATURE
                            ? ChatFormatting.GRAY : ChatFormatting.RED));
            tooltip.add(Component.literal("Items: " + furnace.inputCount() + " / "
                            + BigFurnaceBlockEntity.INPUT_SLOTS)
                    .withStyle(ChatFormatting.DARK_GRAY));
            if (furnace.isWorkingNow()) {
                tooltip.add(Component.translatable("createrotary.goggles.working",
                                Math.round(furnace.progressPercent() * 100.0F))
                        .withStyle(ChatFormatting.GREEN));
            } else if (furnace.isOutputBlocked()) {
                tooltip.add(Component.translatable("createrotary.goggles.output_full")
                        .withStyle(ChatFormatting.GOLD));
            }
            addTank(tooltip, "createrotary.goggles.input_tank", furnace.lavaTank());
        } else if (accessor.getBlockEntity() instanceof ObsidianBlockEntity obsidian) {
            tooltip.add(Component.translatable("createrotary.goggles.obsidian_temperature",
                            obsidian.temperatureCelsius(), ObsidianBlockEntity.OBSIDIAN_MIN,
                            ObsidianBlockEntity.OBSIDIAN_MAX)
                    .withStyle(obsidian.temperatureCelsius() >= ObsidianBlockEntity.OBSIDIAN_MIN
                            && obsidian.temperatureCelsius() <= ObsidianBlockEntity.OBSIDIAN_MAX
                            ? ChatFormatting.GREEN : ChatFormatting.RED));
            if (obsidian.isWorkingNow()) {
                tooltip.add(Component.translatable("createrotary.goggles.working",
                                Math.round(obsidian.progressPercent() * 100.0F))
                        .withStyle(ChatFormatting.GREEN));
            } else if (obsidian.isOutputBlocked()) {
                tooltip.add(Component.translatable("createrotary.goggles.output_full")
                        .withStyle(ChatFormatting.GOLD));
            }
            addTank(tooltip, "createrotary.goggles.input_tank", obsidian.waterTank());
            addTank(tooltip, "createrotary.goggles.input_tank", obsidian.lavaTank());
        } else if (accessor.getBlockEntity() instanceof LavaMakerBlockEntity lavaMaker) {
            tooltip.add(Component.translatable("createrotary.goggles.temperature_only",
                            lavaMaker.temperatureCelsius())
                    .withStyle(lavaMaker.temperatureCelsius() >= 600
                            ? ChatFormatting.RED : ChatFormatting.GRAY));
            if (lavaMaker.isWorkingNow()) {
                tooltip.add(Component.translatable("createrotary.goggles.lava_maker_energy",
                                Math.round(lavaMaker.energyJoules() / 1000.0D))
                        .withStyle(ChatFormatting.GREEN));
            }
            addTank(tooltip, "createrotary.goggles.output_tank", lavaMaker.lavaTank());
        } else if (accessor.getBlockEntity() instanceof GasEngineBlockEntity engine) {
            tooltip.add(Component.translatable("createrotary.goggles.engine",
                            Component.translatable("createrotary.gas_engine."
                                    + (engine.isEnabledNow() ? "enabled" : "disabled")),
                            engine.isRunningNow()
                                    ? Component.translatable("createrotary.goggles.running")
                                    : Component.translatable("createrotary.goggles.stopped"))
                    .withStyle(engine.isRunningNow() ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
            tooltip.add(Component.translatable("createrotary.jade.output", Math.round(engine.outputRpm()))
                    .withStyle(ChatFormatting.GRAY));
            addTank(tooltip, "createrotary.goggles.tank", engine.tank());
        } else if (accessor.getBlockEntity() instanceof RotaryFuelEngineBlockEntity engine) {
            tooltip.add(Component.translatable("createrotary.goggles.engine",
                            Component.translatable("createrotary.engine."
                                    + (engine.isEnabledNow() ? "enabled" : "disabled")),
                            engine.isRunningNow()
                                    ? Component.translatable("createrotary.goggles.running")
                                    : Component.translatable("createrotary.goggles.stopped"))
                    .withStyle(engine.isRunningNow() ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
            tooltip.add(Component.translatable("createrotary.jade.output", Math.round(engine.outputRpm()))
                    .withStyle(ChatFormatting.GRAY));
            addTank(tooltip, "createrotary.goggles.tank", engine.fuelTank());
            if (engine.spec().needsCoolant()) {
                addTank(tooltip, "createrotary.goggles.coolant", engine.coolantTank());
            }
        } else if (accessor.getBlockEntity() instanceof RotaryWindEngineBlockEntity engine) {
            tooltip.add(Component.translatable("createrotary.goggles.engine",
                            Component.translatable("createrotary.engine."
                                    + (engine.isEnabledNow() ? "enabled" : "disabled")),
                            engine.isRunningNow()
                                    ? Component.translatable("createrotary.goggles.running")
                                    : Component.translatable("createrotary.goggles.stopped"))
                    .withStyle(engine.isRunningNow() ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
            tooltip.add(Component.translatable("createrotary.jade.output", Math.round(engine.outputRpm()))
                    .withStyle(ChatFormatting.GRAY));
        } else if (accessor.getBlockEntity() instanceof RotaryFeMotorBlockEntity motor) {
            tooltip.add(Component.translatable("createrotary.goggles.fe_motor",
                            motor.isRunningNow() ? Component.translatable("createrotary.goggles.running")
                                    : Component.translatable("createrotary.goggles.stopped"),
                            motor.energyStorage(null).getEnergyStored(),
                            motor.energyStorage(null).getMaxEnergyStored())
                    .withStyle(motor.isRunningNow() ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
        } else if (accessor.getBlockEntity() instanceof RotaryFeGeneratorBlockEntity generator) {
            tooltip.add(Component.translatable("createrotary.goggles.fe_generator",
                            generator.canGenerate() ? Component.translatable("createrotary.goggles.running")
                                    : Component.translatable("createrotary.goggles.stopped"),
                            generator.energyStorage(null).getEnergyStored(),
                            generator.energyStorage(null).getMaxEnergyStored())
                    .withStyle(generator.canGenerate() ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
        } else if (accessor.getBlockEntity() instanceof RotaryRatioBlockEntity ratio) {
            tooltip.add(Component.literal(String.format(Locale.ROOT, "A %.1f RPM -> B %.1f RPM",
                            Math.abs(ratio.speedOnSideA()), Math.abs(ratio.speedOnSideB())))
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    private static void addTank(ITooltip tooltip, String key, FluidTank tank) {
        FluidStack fluid = tank.getFluid();
        if (!fluid.isEmpty()) {
            tooltip.add(Component.translatable(key, fluid.getHoverName(), fluid.getAmount(), tank.getCapacity())
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    private static String number(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }
}
