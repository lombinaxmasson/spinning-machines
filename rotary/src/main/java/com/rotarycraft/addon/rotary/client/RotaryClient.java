package com.rotarycraft.addon.rotary.client;

import com.rotarycraft.addon.rotary.fluid.RotaryFluids;
import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

public final class RotaryClient {

    private RotaryClient() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(RotaryClient::clientSetup);
        modBus.addListener(RotaryClient::registerClientExtensions);
        modBus.addListener(RotaryGearboxRenderer::registerAdditionalModels);
        modBus.addListener(RotaryGearboxRenderer::modelBakingCompleted);
        modBus.addListener(RotaryGearboxRenderer::registerRenderers);
        modBus.addListener(RotaryCvtRenderer::registerAdditionalModels);
        modBus.addListener(RotaryCvtRenderer::modelBakingCompleted);
        modBus.addListener(RotaryCvtRenderer::registerRenderers);
        modBus.addListener(RotaryWormRenderer::registerAdditionalModels);
        modBus.addListener(RotaryWormRenderer::modelBakingCompleted);
        modBus.addListener(RotaryWormRenderer::registerRenderers);
        modBus.addListener(RotaryMachinePartsRenderer::registerAdditionalModels);
        modBus.addListener(RotaryMachinePartsRenderer::modelBakingCompleted);
        modBus.addListener(RotaryMachinePartsRenderer::registerRenderers);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> PonderIndex.addPlugin(new RotaryPonderPlugin()));
    }

    private static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerFluidType(tinted(0xFFB47A28), RotaryFluids.LUBRICANT_TYPE);
        event.registerFluidType(tinted(0xFFC9C46A), RotaryFluids.BIOFUEL_TYPE);
        event.registerFluidType(tinted(0xFFD8E8A8), RotaryFluids.ETHANOL_TYPE);
        event.registerFluidType(tinted(0xFFD94A7A), RotaryFluids.JET_FUEL_TYPE);
        event.registerFluidType(tinted(0xFFBFE8FF), RotaryFluids.LIQUID_NITROGEN_TYPE);
    }

    private static IClientFluidTypeExtensions tinted(int tint) {
        return new IClientFluidTypeExtensions() {
            @Override
            public ResourceLocation getStillTexture() {
                return ResourceLocation.withDefaultNamespace("block/water_still");
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return ResourceLocation.withDefaultNamespace("block/water_flow");
            }

            @Override
            public int getTintColor() {
                return tint;
            }
        };
    }
}
