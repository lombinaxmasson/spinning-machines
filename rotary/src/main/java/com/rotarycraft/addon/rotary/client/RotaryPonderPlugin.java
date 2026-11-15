package com.rotarycraft.addon.rotary.client;

import com.rotarycraft.addon.common.machine.MachineDefinition;
import com.rotarycraft.addon.rotary.RotaryAddon;
import com.rotarycraft.addon.rotary.engine.RotaryEngines;
import com.rotarycraft.addon.rotary.heat.RotaryHeatSources;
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

    private static final String MACHINE_SCHEMATIC = "machine";

    @Override
    public String getModId() {
        return RotaryAddon.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        for (MachineDefinition machine : RotaryMachines.REGISTRY.machines()) {
            String path = machine.id().getPath();
            if (path.equals("drying_bed") || path.equals("wetter") || path.equals("magnetizer")) {
                continue;
            }
            helper.addStoryBoard(machine.id(), MACHINE_SCHEMATIC,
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

        addThermal(helper, "heater", RotaryHeatSources.HEATER.get().defaultBlockState()
                        .setValue(DirectionalKineticBlock.FACING, Direction.UP), 1.0F, "Heater",
                "Burns solid fuel while powered and heats every adjacent block");
        addThermal(helper, "friction_heater", RotaryHeatSources.FRICTION_HEATER.get().defaultBlockState()
                        .setValue(DirectionalKineticBlock.FACING, Direction.UP), 64.0F, "Friction Heater",
                "Turns rotation directly into heat: the faster it spins, the hotter it gets");
        addThermal(helper, "igniter", RotaryHeatSources.IGNITER.get().defaultBlockState()
                        .setValue(DirectionalKineticBlock.FACING, Direction.UP), 64.0F, "Igniter",
                "Burns fuel into heat and sets nearby flammable blocks and entities on fire");
        addThermal(helper, "big_furnace", RotaryMachines.BIG_FURNACE.get().defaultBlockState()
                        .setValue(DirectionalKineticBlock.FACING, Direction.UP), 1.0F, "Big Furnace",
                "Smelts its 18 input slots in bulk; heat it with adjacent heat sources or its lava tank");
        addFluid(helper, "obsidian", RotaryMachines.OBSIDIAN.get().defaultBlockState()
                        .setValue(DirectionalKineticBlock.FACING, Direction.UP), 128.0F, "Obsidian Machine",
                "Pipe in water and lava; the lava heats it into the obsidian band");
        addFluid(helper, "lava_maker", RotaryMachines.LAVA_MAKER.get().defaultBlockState()
                        .setValue(DirectionalKineticBlock.FACING, Direction.UP), 16.0F, "Lava Maker",
                "Melts stone, cobblestone, netherrack and stone bricks into lava");
        addCustom(helper, "woodcutter", RotaryMachines.WOODCUTTER.get().defaultBlockState()
                        .setValue(DirectionalKineticBlock.FACING, Direction.UP), 16.0F, "Woodcutter",
                "Place the shaft away from the tree; the machine scans the opposite face",
                "It cuts connected logs and leaves and collects the drops",
                "Saplings in the input slot replant the tree at its base");
        addCustom(helper, "sprinkler", RotaryMachines.SPRINKLER.get().defaultBlockState()
                        .setValue(DirectionalKineticBlock.FACING, Direction.UP), 0.0F, "Lawn Sprinkler",
                "Pipe water in; the Sprinkler needs no shaft",
                "It waters farmland, grows crops and puts out fire below",
                "The goggles show the water level");
        addCustom(helper, "fertilizer", RotaryMachines.FERTILIZER.get().defaultBlockState()
                        .setValue(DirectionalKineticBlock.FACING, Direction.UP), 1.0F, "Fertilizer",
                "Supply water and bone meal or compost, and power the shaft",
                "More torque increases the working range",
                "The goggles show the range and remaining fertilizer");
        addCustom(helper, "composter", RotaryMachines.COMPOSTER.get().defaultBlockState()
                        .setValue(DirectionalKineticBlock.FACING, Direction.UP), 0.0F, "Composter",
                "Supply compostable items and yeast, and keep it at 40-70 °C",
                "A gentle heat source such as a Heater works best",
                "The goggles show the temperature and processing status");
        addCustom(helper, "drying_bed", RotaryMachines.DRYING_BED.block().get().defaultBlockState()
                        .setValue(DirectionalKineticBlock.FACING, Direction.UP), 0.0F, "Drying Bed",
                "Pipe water, lava or honey into the Drying Bed",
                "It dries the fluid into salt, gold nuggets or slime balls",
                "Items can be extracted from any side");
        addCustom(helper, "wetter", RotaryMachines.WETTER.block().get().defaultBlockState()
                        .setValue(DirectionalKineticBlock.FACING, Direction.UP), 0.0F, "Wetter",
                "Pipe lubricant or jet fuel into the Wetter",
                "It turns sand into soul sand and cobblestone into netherrack",
                "Insert items and extract the results from any side");
        addCustom(helper, "bedrock_breaker", RotaryMachines.BEDROCK_BREAKER.get().defaultBlockState()
                        .setValue(DirectionalKineticBlock.FACING, Direction.UP), 16.0F, "Bedrock Breaker",
                "Place the shaft on the back and aim the working face at bedrock",
                "It grinds the block in 16 stages and produces bedrock dust",
                "Smelt bedrock dust with HSLA steel in the Blast Furnace");
        addCustom(helper, "pile_driver", RotaryMachines.PILE_DRIVER.get().defaultBlockState()
                        .setValue(DirectionalKineticBlock.FACING, Direction.UP), 1.0F, "Pile Driver",
                "The Pile Driver works on the 3x3 area below it, one layer at a time",
                "Stone becomes cobblestone and stone bricks become cracked",
                "It stops when it hits bedrock; collect drops from the output slots");
        addCustom(helper, "grindstone", RotaryMachines.GRINDSTONE.get().defaultBlockState()
                        .setValue(DirectionalKineticBlock.FACING, Direction.UP), 4.0F, "Grindstone",
                "Right-click a damaged tool into the Grindstone and pipe water in",
                "It repairs one durability per 100 mB of water",
                "Right-click with an empty hand to take the finished tool");
        addCustom(helper, "aggregator", RotaryMachines.AGGREGATOR.get().defaultBlockState()
                        .setValue(DirectionalKineticBlock.FACING, Direction.UP), 256.0F, "Aggregator",
                "The Aggregator condenses water from humid air while powered",
                "Humid biomes and higher speed produce more water",
                "Keep it below 100 °C or it stops working");
        addCustom(helper, "magnetizer", RotaryMachines.MAGNETIZER.block().get().defaultBlockState()
                        .setValue(DirectionalKineticBlock.FACING, Direction.UP), 128.0F, "Magnetizer",
                "Power the Magnetizer with a shaft and insert an item",
                "Iron blocks become lodestone and compasses become recovery compasses",
                "Check the recipe viewer for the required speed");
        addCustom(helper, "gas_tank", RotaryMachines.GAS_TANK.get().defaultBlockState()
                        .setValue(DirectionalKineticBlock.FACING, Direction.UP), 1.0F, "Gas Tank",
                "The Gas Tank stores up to 1,000,000 mB of any fluid",
                "It needs rotational power to accept fluid; draining always works",
                "Use buckets or pipes on any non-shaft side");

        ResourceLocation gasEngine = ResourceLocation.fromNamespaceAndPath(RotaryAddon.MOD_ID, "gas_engine");
        helper.addStoryBoard(gasEngine, MACHINE_SCHEMATIC, RotaryPonderScenes::gasEngine);
    }

    private static void addThermal(PonderSceneRegistrationHelper<ResourceLocation> helper, String path,
                                   BlockState state, float rpm, String title, String note) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(RotaryAddon.MOD_ID, path);
        helper.addStoryBoard(id, MACHINE_SCHEMATIC,
                (builder, util) -> RotaryPonderScenes.thermal(builder, util, id, title, state, rpm, note));
    }

    private static void addFluid(PonderSceneRegistrationHelper<ResourceLocation> helper, String path,
                                 BlockState state, float rpm, String title, String note) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(RotaryAddon.MOD_ID, path);
        helper.addStoryBoard(id, MACHINE_SCHEMATIC,
                (builder, util) -> RotaryPonderScenes.fluid(builder, util, id, title, state, rpm, note));
    }

    private static void addSimple(PonderSceneRegistrationHelper<ResourceLocation> helper, String path,
                                  BlockState state, float rpm, String title) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(RotaryAddon.MOD_ID, path);
        helper.addStoryBoard(id, MACHINE_SCHEMATIC,
                (builder, util) -> RotaryPonderScenes.simple(builder, util, id, title, state, rpm));
    }

    private static void addCustom(PonderSceneRegistrationHelper<ResourceLocation> helper, String path,
                                  BlockState state, float rpm, String title,
                                  String note1, String note2, String note3) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(RotaryAddon.MOD_ID, path);
        helper.addStoryBoard(id, MACHINE_SCHEMATIC,
                (builder, util) -> RotaryPonderScenes.custom(builder, util, id, title, state, rpm,
                        note1, note2, note3));
    }
}
