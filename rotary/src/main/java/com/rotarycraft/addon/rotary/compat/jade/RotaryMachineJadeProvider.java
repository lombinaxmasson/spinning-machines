package com.rotarycraft.addon.rotary.compat.jade;

import com.rotarycraft.addon.rotary.RotaryAddon;
import com.rotarycraft.addon.rotary.machine.GasEngineBlockEntity;
import com.rotarycraft.addon.rotary.machine.RotaryProcessingBlockEntity;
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
            if (!machine.hasRecipeNow()) {
                tooltip.add(Component.translatable("createrotary.goggles.no_recipe")
                        .withStyle(ChatFormatting.DARK_GRAY));
            } else if (Math.abs(machine.currentSpeed()) < machine.requiredRpm()) {
                tooltip.add(Component.translatable("createrotary.goggles.too_slow")
                        .withStyle(ChatFormatting.RED));
            } else {
                int percent = Math.round(machine.progressPercent() * 100.0F);
                tooltip.add(Component.translatable("createrotary.goggles.working", percent)
                        .withStyle(ChatFormatting.GREEN));
            }
            addTank(tooltip, machine.tank());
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
            addTank(tooltip, engine.tank());
        }
    }

    private static void addTank(ITooltip tooltip, FluidTank tank) {
        FluidStack fluid = tank.getFluid();
        if (!fluid.isEmpty()) {
            tooltip.add(Component.translatable("createrotary.goggles.tank",
                            fluid.getHoverName(), fluid.getAmount(), tank.getCapacity())
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
