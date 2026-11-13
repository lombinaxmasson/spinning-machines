package com.rotarycraft.addon.rotary.compat.jade;

import com.rotarycraft.addon.common.machine.RotaryMachineBlock;
import com.rotarycraft.addon.rotary.RotaryAddon;
import com.rotarycraft.addon.rotary.engine.RotaryFuelEngineBlock;
import com.rotarycraft.addon.rotary.engine.RotaryWindEngineBlock;
import com.rotarycraft.addon.rotary.power.RotaryFeGeneratorBlock;
import com.rotarycraft.addon.rotary.power.RotaryFeMotorBlock;
import com.rotarycraft.addon.rotary.transmission.RotaryCvtBlock;
import com.rotarycraft.addon.rotary.transmission.RotaryGearboxBlock;
import com.rotarycraft.addon.rotary.transmission.RotaryWormBlock;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin(RotaryAddon.MOD_ID)
public class RotaryJadePlugin implements IWailaPlugin {

    @Override
    public void register(IWailaCommonRegistration registration) {
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(RotaryMachineJadeProvider.INSTANCE, RotaryMachineBlock.class);
        registration.registerBlockComponent(RotaryMachineJadeProvider.INSTANCE, RotaryFuelEngineBlock.class);
        registration.registerBlockComponent(RotaryMachineJadeProvider.INSTANCE, RotaryWindEngineBlock.class);
        registration.registerBlockComponent(RotaryMachineJadeProvider.INSTANCE, RotaryFeMotorBlock.class);
        registration.registerBlockComponent(RotaryMachineJadeProvider.INSTANCE, RotaryFeGeneratorBlock.class);
        registration.registerBlockComponent(RotaryMachineJadeProvider.INSTANCE, RotaryGearboxBlock.class);
        registration.registerBlockComponent(RotaryMachineJadeProvider.INSTANCE, RotaryCvtBlock.class);
        registration.registerBlockComponent(RotaryMachineJadeProvider.INSTANCE, RotaryWormBlock.class);
    }
}
