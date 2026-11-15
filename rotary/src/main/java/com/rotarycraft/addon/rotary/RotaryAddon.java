package com.rotarycraft.addon.rotary;

import com.rotarycraft.addon.common.AddonConstants;
import com.rotarycraft.addon.common.kinetics.RotaryKineticsConfig;
import com.rotarycraft.addon.common.kinetics.RotaryMath;
import com.rotarycraft.addon.common.machine.MachineDefinition;
import com.rotarycraft.addon.common.machine.MachineRegistry;
import com.rotarycraft.addon.rotary.agriculture.RotaryAgriculture;
import com.rotarycraft.addon.rotary.client.RotaryClient;
import com.rotarycraft.addon.rotary.debug.DebugBlocks;
import com.rotarycraft.addon.rotary.debug.DebugConsumerPreset;
import com.rotarycraft.addon.rotary.debug.DebugGeneratorPreset;
import com.rotarycraft.addon.rotary.engine.RotaryEngines;
import com.rotarycraft.addon.rotary.fluid.RotaryFluids;
import com.rotarycraft.addon.rotary.heat.RotaryHeatSources;
import com.rotarycraft.addon.rotary.machine.RotaryMachines;
import com.rotarycraft.addon.rotary.machine.RotaryProfiles;
import com.rotarycraft.addon.rotary.material.RotaryMaterials;
import com.rotarycraft.addon.rotary.material.RotaryOres;
import com.rotarycraft.addon.rotary.power.RotaryPower;
import com.rotarycraft.addon.rotary.transmission.RotaryTransmissions;
import com.simibubi.create.api.stress.BlockStressValues;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent;

@Mod(AddonConstants.ROTARY_MOD_ID)
public final class RotaryAddon {

    public static final String MOD_ID = AddonConstants.ROTARY_MOD_ID;

    public RotaryAddon(IEventBus modBus, ModContainer container) {
        RotaryFluids.register(modBus);
        RotaryAgriculture.register(modBus);
        RotaryMachines.register(modBus);
        RotaryHeatSources.register(modBus);
        RotaryTransmissions.register(modBus);
        RotaryEngines.register(modBus);
        RotaryPower.register(modBus);
        RotaryMaterials.register(modBus);
        RotaryOres.register(modBus);
        DebugBlocks.register(modBus);
        container.registerConfig(ModConfig.Type.SERVER, RotaryKineticsConfig.SPEC);
        modBus.addListener(this::commonSetup);
        modBus.addListener(this::addCreative);
        modBus.addListener(this::registerCapabilities);
        NeoForge.EVENT_BUS.addListener(RotaryAddon::onFurnaceFuel);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            RotaryClient.init(modBus);
        }
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            BlockStressValues.IMPACTS.register(DebugBlocks.DEBUG_CONSUMER.get(),
                    () -> RotaryMath.stressBase(DebugConsumerPreset.GRINDER.profile()));
            BlockStressValues.CAPACITIES.register(DebugBlocks.DEBUG_GENERATOR.get(),
                    () -> RotaryMath.stressBase(DebugGeneratorPreset.DC.profile()));

            RotaryMachines.REGISTRY.registerStressImpacts();
            RotaryHeatSources.registerStressImpacts();
            BlockStressValues.IMPACTS.register(RotaryMachines.BIG_FURNACE.get(),
                    () -> RotaryMath.stressBase(RotaryProfiles.BIG_FURNACE));
            BlockStressValues.IMPACTS.register(RotaryMachines.OBSIDIAN.get(),
                    () -> RotaryMath.stressBase(RotaryProfiles.OBSIDIAN));
            BlockStressValues.IMPACTS.register(RotaryMachines.LAVA_MAKER.get(),
                    () -> RotaryMath.stressBase(RotaryProfiles.LAVA_MAKER));
            BlockStressValues.IMPACTS.register(RotaryMachines.WOODCUTTER.get(),
                    () -> RotaryMath.stressBase(RotaryProfiles.WOODCUTTER));
            BlockStressValues.IMPACTS.register(RotaryMachines.FERTILIZER.get(),
                    () -> RotaryMath.stressBase(RotaryProfiles.FERTILIZER));
            BlockStressValues.IMPACTS.register(RotaryMachines.SPRINKLER.get(),
                    () -> RotaryMath.stressBase(RotaryProfiles.SPRINKLER));
            BlockStressValues.IMPACTS.register(RotaryMachines.COMPOSTER.get(),
                    () -> RotaryMath.stressBase(RotaryProfiles.COMPOSTER));
            BlockStressValues.IMPACTS.register(RotaryMachines.BEDROCK_BREAKER.get(),
                    () -> RotaryMath.stressBase(RotaryProfiles.BEDROCK_BREAKER));
            BlockStressValues.IMPACTS.register(RotaryMachines.PILE_DRIVER.get(),
                    () -> RotaryMath.stressBase(RotaryProfiles.PILE_DRIVER));
            BlockStressValues.IMPACTS.register(RotaryMachines.GRINDSTONE.get(),
                    () -> RotaryMath.stressBase(RotaryProfiles.GRINDSTONE));
            BlockStressValues.IMPACTS.register(RotaryMachines.AGGREGATOR.get(),
                    () -> RotaryMath.stressBase(RotaryProfiles.AGGREGATOR));
            BlockStressValues.IMPACTS.register(RotaryMachines.GAS_TANK.get(),
                    () -> RotaryMath.stressBase(RotaryProfiles.GAS_TANK));
            BlockStressValues.CAPACITIES.register(RotaryMachines.GAS_ENGINE.get(),
                    () -> RotaryMath.stressBase(RotaryProfiles.GAS_ENGINE));
            BlockStressValues.IMPACTS.register(RotaryTransmissions.GEARBOX.get(), () -> 1.0F);
            BlockStressValues.IMPACTS.register(RotaryTransmissions.CVT.get(), () -> 1.0F);
            BlockStressValues.IMPACTS.register(RotaryTransmissions.WORM.get(), () -> 2.0F);
            BlockStressValues.CAPACITIES.register(RotaryEngines.HP_GAS_ENGINE.get(),
                    () -> RotaryMath.stressBase(RotaryProfiles.HP_GAS_ENGINE));
            BlockStressValues.CAPACITIES.register(RotaryEngines.WIND_ENGINE.get(),
                    () -> RotaryMath.stressBase(RotaryProfiles.WIND_ENGINE));
            BlockStressValues.CAPACITIES.register(RotaryEngines.MICRO_TURBINE.get(),
                    () -> RotaryMath.stressBase(RotaryProfiles.MICRO_TURBINE));
            BlockStressValues.CAPACITIES.register(RotaryEngines.JET_ENGINE.get(),
                    () -> RotaryMath.stressBase(RotaryProfiles.JET_ENGINE));
            BlockStressValues.IMPACTS.register(RotaryPower.FE_GENERATOR.get(),
                    () -> RotaryMath.stressBase(RotaryProfiles.FE_GENERATOR));
            BlockStressValues.CAPACITIES.register(RotaryPower.FE_MOTOR.get(),
                    () -> RotaryMath.stressBase(RotaryProfiles.FE_MOTOR));
        });
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        RotaryMachines.REGISTRY.registerCapabilities(event);
        RotaryHeatSources.registerCapabilities(event);
        MachineRegistry.registerMachineCapabilities(event, RotaryMachines.BIG_FURNACE_BE.get());
        MachineRegistry.registerMachineCapabilities(event, RotaryMachines.OBSIDIAN_BE.get());
        MachineRegistry.registerMachineCapabilities(event, RotaryMachines.LAVA_MAKER_BE.get());
        MachineRegistry.registerMachineCapabilities(event, RotaryMachines.WOODCUTTER_BE.get());
        MachineRegistry.registerMachineCapabilities(event, RotaryMachines.SPRINKLER_BE.get());
        MachineRegistry.registerMachineCapabilities(event, RotaryMachines.FERTILIZER_BE.get());
        MachineRegistry.registerMachineCapabilities(event, RotaryMachines.COMPOSTER_BE.get());
        MachineRegistry.registerMachineCapabilities(event, RotaryMachines.BEDROCK_BREAKER_BE.get());
        MachineRegistry.registerMachineCapabilities(event, RotaryMachines.PILE_DRIVER_BE.get());
        MachineRegistry.registerMachineCapabilities(event, RotaryMachines.GRINDSTONE_BE.get());
        MachineRegistry.registerMachineCapabilities(event, RotaryMachines.AGGREGATOR_BE.get());
        MachineRegistry.registerMachineCapabilities(event, RotaryMachines.GAS_TANK_BE.get());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, RotaryMachines.GAS_ENGINE_BE.get(),
                (be, side) -> be.getFluidHandler(side));
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, RotaryEngines.HP_GAS_ENGINE_BE.get(),
                (be, side) -> be.getFluidHandler(side));
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, RotaryEngines.MICRO_TURBINE_BE.get(),
                (be, side) -> be.getFluidHandler(side));
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, RotaryEngines.JET_ENGINE_BE.get(),
                (be, side) -> be.getFluidHandler(side));
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, DebugBlocks.DEBUG_FLUID_SOURCE_BE.get(),
                (be, side) -> be);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, RotaryPower.FE_MOTOR_BE.get(),
                (be, side) -> be.energyStorage(side));
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, RotaryPower.FE_GENERATOR_BE.get(),
                (be, side) -> be.energyStorage(side));
    }

    private static void onFurnaceFuel(FurnaceFuelBurnTimeEvent event) {
        if (event.getItemStack().is(RotaryMaterials.ANTHRACITE.get())) {
            event.setBurnTime(6400);
        }
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) {
            event.accept(DebugBlocks.DEBUG_GENERATOR_ITEM.get());
            event.accept(DebugBlocks.DEBUG_CONSUMER_ITEM.get());
            event.accept(DebugBlocks.DEBUG_FLUID_SOURCE_ITEM.get());
            event.accept(RotaryAgriculture.CANOLA_SEEDS.get());
            event.accept(RotaryAgriculture.CANOLA_HUSKS.get());
            event.accept(RotaryFluids.LUBRICANT_BUCKET.get());
            event.accept(RotaryFluids.BIOFUEL_BUCKET.get());
            event.accept(RotaryFluids.ETHANOL_BUCKET.get());
            event.accept(RotaryFluids.JET_FUEL_BUCKET.get());
            event.accept(RotaryFluids.LIQUID_NITROGEN_BUCKET.get());
            for (MachineDefinition machine : RotaryMachines.REGISTRY.machines()) {
                event.accept(machine.item().get());
            }
            event.accept(RotaryMachines.GAS_ENGINE_ITEM.get());
            event.accept(RotaryMachines.BIG_FURNACE_ITEM.get());
            event.accept(RotaryMachines.OBSIDIAN_ITEM.get());
            event.accept(RotaryMachines.LAVA_MAKER_ITEM.get());
            event.accept(RotaryMachines.WOODCUTTER_ITEM.get());
            event.accept(RotaryMachines.SPRINKLER_ITEM.get());
            event.accept(RotaryMachines.FERTILIZER_ITEM.get());
            event.accept(RotaryMachines.COMPOSTER_ITEM.get());
            event.accept(RotaryMachines.BEDROCK_BREAKER_ITEM.get());
            event.accept(RotaryMachines.PILE_DRIVER_ITEM.get());
            event.accept(RotaryMachines.GRINDSTONE_ITEM.get());
            event.accept(RotaryMachines.AGGREGATOR_ITEM.get());
            event.accept(RotaryMachines.GAS_TANK_ITEM.get());
            event.accept(RotaryHeatSources.HEATER_ITEM.get());
            event.accept(RotaryHeatSources.FRICTION_HEATER_ITEM.get());
            event.accept(RotaryHeatSources.IGNITER_ITEM.get());
            event.accept(RotaryTransmissions.GEARBOX_ITEM.get());
            event.accept(RotaryTransmissions.CVT_ITEM.get());
            event.accept(RotaryTransmissions.WORM_ITEM.get());
            event.accept(RotaryEngines.HP_GAS_ENGINE_ITEM.get());
            event.accept(RotaryEngines.WIND_ENGINE_ITEM.get());
            event.accept(RotaryEngines.MICRO_TURBINE_ITEM.get());
            event.accept(RotaryEngines.JET_ENGINE_ITEM.get());
            event.accept(RotaryPower.FE_MOTOR_ITEM.get());
            event.accept(RotaryPower.FE_GENERATOR_ITEM.get());
            event.accept(RotaryMaterials.HSLA_STEEL_INGOT.get());
            event.accept(RotaryMaterials.BASE_PANEL.get());
            event.accept(RotaryMaterials.STEEL_GEAR.get());
            event.accept(RotaryMaterials.ANTHRACITE.get());
            event.accept(RotaryMaterials.DRY_ICE.get());
            event.accept(RotaryMaterials.YEAST.get());
            event.accept(RotaryMaterials.COMPOST.get());
            event.accept(RotaryMaterials.SALT.get());
            event.accept(RotaryMaterials.BEDROCK_DUST.get());
            event.accept(RotaryMaterials.BEDROCK_INGOT.get());
            for (RotaryOres.OreKind kind : RotaryOres.KINDS) {
                for (var item : kind.products()) {
                    event.accept(item.get());
                }
            }
        }
    }
}
