package com.rotarycraft.addon.rotary;

import com.rotarycraft.addon.common.AddonConstants;
import com.rotarycraft.addon.common.kinetics.RotaryKineticsConfig;
import com.rotarycraft.addon.common.kinetics.RotaryMath;
import com.rotarycraft.addon.rotary.agriculture.RotaryAgriculture;
import com.rotarycraft.addon.rotary.client.RotaryClient;
import com.rotarycraft.addon.rotary.debug.DebugBlocks;
import com.rotarycraft.addon.rotary.debug.DebugConsumerPreset;
import com.rotarycraft.addon.rotary.debug.DebugGeneratorPreset;
import com.rotarycraft.addon.rotary.fluid.RotaryFluids;
import com.rotarycraft.addon.rotary.machine.RotaryMachines;
import com.rotarycraft.addon.rotary.machine.RotaryProfiles;
import com.rotarycraft.addon.rotary.material.RotaryMaterials;
import com.rotarycraft.addon.rotary.recipe.RotaryRecipeTypes;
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
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

@Mod(AddonConstants.ROTARY_MOD_ID)
public final class RotaryAddon {

    public static final String MOD_ID = AddonConstants.ROTARY_MOD_ID;

    public RotaryAddon(IEventBus modBus, ModContainer container) {
        RotaryFluids.register(modBus);
        RotaryRecipeTypes.register(modBus);
        RotaryAgriculture.register(modBus);
        RotaryMachines.register(modBus);
        RotaryMaterials.register(modBus);
        DebugBlocks.register(modBus);
        container.registerConfig(ModConfig.Type.SERVER, RotaryKineticsConfig.SPEC);
        modBus.addListener(this::commonSetup);
        modBus.addListener(this::addCreative);
        modBus.addListener(this::registerCapabilities);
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

            BlockStressValues.IMPACTS.register(RotaryMachines.GRINDER.get(),
                    () -> RotaryMath.stressBase(RotaryProfiles.GRINDER));
            BlockStressValues.IMPACTS.register(RotaryMachines.FERMENTER.get(),
                    () -> RotaryMath.stressBase(RotaryProfiles.FERMENTER));
            BlockStressValues.IMPACTS.register(RotaryMachines.CENTRIFUGE.get(),
                    () -> RotaryMath.stressBase(RotaryProfiles.CENTRIFUGE));
            BlockStressValues.CAPACITIES.register(RotaryMachines.GAS_ENGINE.get(),
                    () -> RotaryMath.stressBase(RotaryProfiles.GAS_ENGINE));
        });
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, RotaryMachines.GRINDER_BE.get(),
                (be, side) -> be.getItemHandler(side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, RotaryMachines.FERMENTER_BE.get(),
                (be, side) -> be.getItemHandler(side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, RotaryMachines.CENTRIFUGE_BE.get(),
                (be, side) -> be.getItemHandler(side));

        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, RotaryMachines.GRINDER_BE.get(),
                (be, side) -> be.getFluidHandler(side));
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, RotaryMachines.FERMENTER_BE.get(),
                (be, side) -> be.getFluidHandler(side));
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, RotaryMachines.CENTRIFUGE_BE.get(),
                (be, side) -> be.getFluidHandler(side));
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, RotaryMachines.GAS_ENGINE_BE.get(),
                (be, side) -> be.getFluidHandler(side));
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) {
            event.accept(DebugBlocks.DEBUG_GENERATOR_ITEM.get());
            event.accept(DebugBlocks.DEBUG_CONSUMER_ITEM.get());
            event.accept(RotaryAgriculture.CANOLA_SEEDS.get());
            event.accept(RotaryAgriculture.CANOLA_HUSKS.get());
            event.accept(RotaryFluids.LUBRICANT_BUCKET.get());
            event.accept(RotaryFluids.ETHANOL_BUCKET.get());
            event.accept(RotaryMachines.GRINDER_ITEM.get());
            event.accept(RotaryMachines.FERMENTER_ITEM.get());
            event.accept(RotaryMachines.CENTRIFUGE_ITEM.get());
            event.accept(RotaryMachines.GAS_ENGINE_ITEM.get());
            event.accept(RotaryMaterials.HSLA_STEEL_INGOT.get());
            event.accept(RotaryMaterials.BASE_PANEL.get());
            event.accept(RotaryMaterials.STEEL_GEAR.get());
        }
    }
}
