package com.rotarycraft.addon.rotary.client;

import com.rotarycraft.addon.rotary.fluid.RotaryFluids;
import com.rotarycraft.addon.rotary.menu.RotaryMenus;
import com.rotarycraft.addon.rotary.transmission.RotaryCvtBlockEntity.RatioValueBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsInputHandler;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsPacket;
import net.createmod.catnip.platform.CatnipServices;
import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class RotaryClient {

    private RotaryClient() {
    }

    public static void init(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, RotaryClient::scrollCvtRatio);
        modBus.addListener(RotaryClient::clientSetup);
        modBus.addListener(RotaryClient::registerClientExtensions);
        modBus.addListener(RotaryClient::registerMenuScreens);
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

    private static void scrollCvtRatio(InputEvent.MouseScrollingEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen != null || !ValueSettingsInputHandler.canInteract(minecraft.player)
                || minecraft.level == null || event.getScrollDeltaY() == 0
                || !(minecraft.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }
        RatioValueBehaviour ratio = BlockEntityBehaviour.get(minecraft.level, hit.getBlockPos(), RatioValueBehaviour.TYPE);
        if (ratio != null && ratio.supportsSide(hit.getDirection())) {
            int step = (int) Math.signum(event.getScrollDeltaY());
            CatnipServices.NETWORK.sendToServer(new ValueSettingsPacket(hit.getBlockPos(), RatioValueBehaviour.SCROLL_ROW, step,
                    null, null, hit.getDirection(), false, ratio.netId()));
            event.setCanceled(true);
        }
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

    private static void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(RotaryMenus.MACHINE.get(), RotaryMachineScreen::new);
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
