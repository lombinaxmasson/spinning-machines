package com.rotarycraft.addon.rotary.compat.jade;

import com.rotarycraft.addon.rotary.RotaryAddon;
import com.rotarycraft.addon.rotary.machine.RotaryMachineBlock;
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
    }
}
