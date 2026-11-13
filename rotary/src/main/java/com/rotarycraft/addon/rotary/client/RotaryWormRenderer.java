package com.rotarycraft.addon.rotary.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.rotarycraft.addon.rotary.RotaryAddon;
import com.rotarycraft.addon.rotary.transmission.RotaryTransmissions;
import com.rotarycraft.addon.rotary.transmission.RotaryWormBlock;
import com.rotarycraft.addon.rotary.transmission.RotaryWormBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;

public class RotaryWormRenderer implements BlockEntityRenderer<RotaryWormBlockEntity> {

    private static final ModelResourceLocation SCREW = part("worm_screw");
    private static final ModelResourceLocation UPPER_GEAR = part("worm_upper_gear");
    private static final ModelResourceLocation LOWER_GEARS = part("worm_lower_gears");
    private static final ModelResourceLocation OUTPUT = part("worm_output");

    private static BakedModel screwModel;
    private static BakedModel upperGearModel;
    private static BakedModel lowerGearsModel;
    private static BakedModel outputModel;

    public RotaryWormRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static ModelResourceLocation part(String name) {
        return ModelResourceLocation.standalone(
                ResourceLocation.fromNamespaceAndPath(RotaryAddon.MOD_ID, "block/redrawn/worm/" + name));
    }

    public static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
        event.register(SCREW);
        event.register(UPPER_GEAR);
        event.register(LOWER_GEARS);
        event.register(OUTPUT);
    }

    public static void modelBakingCompleted(ModelEvent.BakingCompleted event) {
        screwModel = event.getModels().get(SCREW);
        upperGearModel = event.getModels().get(UPPER_GEAR);
        lowerGearsModel = event.getModels().get(LOWER_GEARS);
        outputModel = event.getModels().get(OUTPUT);
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(RotaryTransmissions.WORM_BE.get(), RotaryWormRenderer::new);
    }

    @Override
    public void render(RotaryWormBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        BakedModel screw = screwModel;
        BakedModel upperGear = upperGearModel;
        BakedModel lowerGears = lowerGearsModel;
        BakedModel output = outputModel;
        if (screw == null || upperGear == null || lowerGears == null || output == null) {
            return;
        }
        BlockState state = be.getBlockState();
        if (!(state.getBlock() instanceof RotaryWormBlock)) {
            return;
        }
        Direction outputFace = state.getValue(RotaryWormBlock.OUTPUT);
        float y = state.getValue(RotaryWormBlock.AXIS) != Direction.Axis.X ? 0.0F : switch (outputFace) {
            case NORTH -> 180.0F;
            case EAST -> 270.0F;
            case WEST -> 90.0F;
            default -> 0.0F;
        };
        float inputAngle = RotaryRenderHelper.angleFor(be.getLevel(), be.speedOnSideA());
        float outputAngle = RotaryRenderHelper.angleFor(be.getLevel(), be.speedOnSideB());
        VertexConsumer buffer = bufferSource.getBuffer(RenderType.cutout());

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.mulPose(RotaryRenderHelper.variantQuaternion(0.0F, y));
        poseStack.translate(-0.5D, -0.5D, -0.5D);
        RotaryRenderHelper.renderPart(poseStack, buffer, screw, 0.5F, 0.5F, 0.5F,
                Direction.Axis.X, inputAngle, packedLight, packedOverlay);
        RotaryRenderHelper.renderPart(poseStack, buffer, upperGear, 0.5F, 0.5F, 0.5F,
                Direction.Axis.X, inputAngle, packedLight, packedOverlay);
        RotaryRenderHelper.renderPart(poseStack, buffer, lowerGears, 0.5F, 3.5F / 16.0F, 10.0F / 16.0F,
                Direction.Axis.X, -inputAngle, packedLight, packedOverlay);
        RotaryRenderHelper.renderPart(poseStack, buffer, output, 7.5F / 16.0F, 4.0F / 16.0F, 8.0F / 16.0F,
                Direction.Axis.Z, outputAngle, packedLight, packedOverlay);
        poseStack.popPose();
    }
}
