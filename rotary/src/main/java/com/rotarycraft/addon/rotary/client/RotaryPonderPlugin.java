package com.rotarycraft.addon.rotary.client;

import com.rotarycraft.addon.rotary.RotaryAddon;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

public class RotaryPonderPlugin implements PonderPlugin {

    @Override
    public String getModId() {
        return RotaryAddon.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ResourceLocation grinder = ResourceLocation.fromNamespaceAndPath(RotaryAddon.MOD_ID, "grinder");
        ResourceLocation gasEngine = ResourceLocation.fromNamespaceAndPath(RotaryAddon.MOD_ID, "gas_engine");
        helper.addStoryBoard(grinder, "grinder", RotaryPonderScenes::grinder);
        helper.addStoryBoard(gasEngine, "gas_engine", RotaryPonderScenes::gasEngine);
    }
}
