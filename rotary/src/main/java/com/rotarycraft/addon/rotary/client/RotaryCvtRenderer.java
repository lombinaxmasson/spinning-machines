package com.rotarycraft.addon.rotary.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.rotarycraft.addon.rotary.RotaryAddon;
import com.rotarycraft.addon.rotary.transmission.RotaryCvtBlockEntity;
import com.rotarycraft.addon.rotary.transmission.RotaryTransmissions;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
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

public class RotaryCvtRenderer implements BlockEntityRenderer<RotaryCvtBlockEntity> {

    private static final ModelResourceLocation SHAFT = ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(RotaryAddon.MOD_ID, "block/redrawn/cvt/cvt_shaft"));

    private static BakedModel shaftModel;

    public RotaryCvtRenderer(BlockEntityRendererProvider.Context context) {
    }

    public static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
        event.register(SHAFT);
    }

    public static void modelBakingCompleted(ModelEvent.BakingCompleted event) {
        shaftModel = event.getModels().get(SHAFT);
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(RotaryTransmissions.CVT_BE.get(), RotaryCvtRenderer::new);
    }

    @Override
    public void render(RotaryCvtBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        BakedModel shaft = shaftModel;
        if (shaft == null) {
            return;
        }
        BlockState state = be.getBlockState();
        if (!(state.getBlock() instanceof DirectionalKineticBlock)) {
            return;
        }
        Direction facing = state.getValue(DirectionalKineticBlock.FACING);
        float x = switch (facing) {
            case UP -> 270.0F;
            case DOWN -> 90.0F;
            default -> 0.0F;
        };
        float y = switch (facing) {
            case NORTH -> 90.0F;
            case EAST -> 180.0F;
            case SOUTH -> 270.0F;
            default -> 0.0F;
        };
        float angle = RotaryRenderHelper.angleFor(be.getLevel(), be.getTheoreticalSpeed());
        VertexConsumer buffer = bufferSource.getBuffer(RenderType.cutout());

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.mulPose(RotaryRenderHelper.variantQuaternion(x, y));
        poseStack.translate(-0.5D, -0.5D, -0.5D);
        RotaryRenderHelper.renderPart(poseStack, buffer, shaft, 0.5F, 0.5F, 0.5F,
                Direction.Axis.X, angle, packedLight, packedOverlay);
        poseStack.popPose();
    }
}
