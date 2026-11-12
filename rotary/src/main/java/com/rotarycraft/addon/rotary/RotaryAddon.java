package com.rotarycraft.addon.rotary;

import com.rotarycraft.addon.common.AddonConstants;
import com.rotarycraft.addon.common.kinetics.RotaryKineticsConfig;
import com.rotarycraft.addon.common.kinetics.RotaryMath;
import com.rotarycraft.addon.rotary.debug.DebugBlocks;
import com.rotarycraft.addon.rotary.debug.DebugConsumerPreset;
import com.rotarycraft.addon.rotary.debug.DebugGeneratorPreset;
import com.simibubi.create.api.stress.BlockStressValues;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

@Mod(AddonConstants.ROTARY_MOD_ID)
public final class RotaryAddon {

    public static final String MOD_ID = AddonConstants.ROTARY_MOD_ID;

    public RotaryAddon(IEventBus modBus, ModContainer container) {
        DebugBlocks.register(modBus);
        container.registerConfig(ModConfig.Type.SERVER, RotaryKineticsConfig.SPEC);
        modBus.addListener(this::commonSetup);
        modBus.addListener(this::addCreative);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            BlockStressValues.IMPACTS.register(DebugBlocks.DEBUG_CONSUMER.get(),
                    () -> RotaryMath.stressBase(DebugConsumerPreset.GRINDER.profile()));
            BlockStressValues.CAPACITIES.register(DebugBlocks.DEBUG_GENERATOR.get(),
                    () -> RotaryMath.stressBase(DebugGeneratorPreset.DC.profile()));
        });
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) {
            event.accept(DebugBlocks.DEBUG_GENERATOR_ITEM.get());
            event.accept(DebugBlocks.DEBUG_CONSUMER_ITEM.get());
        }
    }
}
