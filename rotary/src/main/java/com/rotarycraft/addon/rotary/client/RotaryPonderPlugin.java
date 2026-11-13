package com.rotarycraft.addon.rotary.client;

import com.rotarycraft.addon.common.machine.MachineDefinition;
import com.rotarycraft.addon.rotary.RotaryAddon;
import com.rotarycraft.addon.rotary.engine.RotaryEngines;
import com.rotarycraft.addon.rotary.machine.RotaryMachines;
import com.rotarycraft.addon.rotary.power.RotaryPower;
import com.rotarycraft.addon.rotary.transmission.RotaryTransmissions;
import com.rotarycraft.addon.rotary.transmission.RotaryWormBlock;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

public class RotaryPonderPlugin implements PonderPlugin {

    @Override
    public String getModId() {
        return RotaryAddon.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        for (MachineDefinition machine : RotaryMachines.REGISTRY.machines()) {
            helper.addStoryBoard(machine.id(), machine.id().getPath(),
                    (builder, util) -> RotaryPonderScenes.processing(builder, util, machine));
        }

        addSimple(helper, "gearbox", RotaryTransmissions.GEARBOX.get().defaultBlockState()
                .setValue(DirectionalKineticBlock.FACING, Direction.UP), 32.0F, "Gearbox");
        addSimple(helper, "cvt", RotaryTransmissions.CVT.get().defaultBlockState()
                .setValue(DirectionalKineticBlock.FACING, Direction.UP), 32.0F, "CVT");
        addSimple(helper, "worm", RotaryTransmissions.WORM.get().defaultBlockState()
                .setValue(RotatedPillarKineticBlock.AXIS, Direction.Axis.X)
                .setValue(RotaryWormBlock.OUTPUT, Direction.SOUTH), 64.0F, "Worm Drive");
        addSimple(helper, "hp_gas_engine", RotaryEngines.HP_GAS_ENGINE.get().defaultBlockState()
                .setValue(DirectionalKineticBlock.FACING, Direction.UP), 64.0F, "High-Performance Gas Engine");
        addSimple(helper, "wind_engine", RotaryEngines.WIND_ENGINE.get().defaultBlockState()
                .setValue(DirectionalKineticBlock.FACING, Direction.UP), 64.0F, "Wind Engine");
        addSimple(helper, "micro_turbine", RotaryEngines.MICRO_TURBINE.get().defaultBlockState()
                .setValue(DirectionalKineticBlock.FACING, Direction.UP), 256.0F, "Micro Turbine");
        addSimple(helper, "jet_engine", RotaryEngines.JET_ENGINE.get().defaultBlockState()
                .setValue(DirectionalKineticBlock.FACING, Direction.UP), 256.0F, "Jet Engine");
        addSimple(helper, "fe_motor", RotaryPower.FE_MOTOR.get().defaultBlockState()
                .setValue(DirectionalKineticBlock.FACING, Direction.UP), 16.0F, "DC Electric Motor");
        addSimple(helper, "fe_generator", RotaryPower.FE_GENERATOR.get().defaultBlockState()
                .setValue(DirectionalKineticBlock.FACING, Direction.UP), 16.0F, "DC Generator");

        ResourceLocation gasEngine = ResourceLocation.fromNamespaceAndPath(RotaryAddon.MOD_ID, "gas_engine");
        helper.addStoryBoard(gasEngine, "gas_engine", RotaryPonderScenes::gasEngine);
    }

    private static void addSimple(PonderSceneRegistrationHelper<ResourceLocation> helper, String path,
                                  BlockState state, float rpm, String title) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(RotaryAddon.MOD_ID, path);
        helper.addStoryBoard(id, path,
                (builder, util) -> RotaryPonderScenes.simple(builder, util, id, title, state, rpm));
    }
}
