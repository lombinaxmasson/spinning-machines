package com.rotarycraft.addon.rotary.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.rotarycraft.addon.rotary.RotaryAddon;
import com.rotarycraft.addon.rotary.transmission.RotaryGearboxBlock;
import com.rotarycraft.addon.rotary.transmission.RotaryGearboxBlockEntity;
import com.rotarycraft.addon.rotary.transmission.RotaryTransmissions;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;

public class RotaryGearboxRenderer implements BlockEntityRenderer<RotaryGearboxBlockEntity> {

    // The 2x and 8x trains use a final 1:1 mesh to return to the central axis.
    private static final float[][] SHAFT_SPEED_FACTORS = {
            {1.0F, -0.5F, 0.5F},
            {1.0F, -0.5F, 0.25F},
            {1.0F, -0.5F, 0.25F, -0.125F, 0.125F},
            {1.0F, -0.5F, 0.25F, -0.125F, 0.0625F},
    };
    private static final float[][] SHAFT_CENTERS = {
            {8.0F, 8.0F}, {11.4F, 11.4F}, {8.0F, 8.0F}, {4.6F, 11.4F}, {8.0F, 8.0F},
    };
    private static final int VARIANT_COUNT = SHAFT_SPEED_FACTORS.length;

    private static final ModelResourceLocation[][] SHAFT_LOCATIONS = new ModelResourceLocation[VARIANT_COUNT][];
    private static final ModelResourceLocation[] PORT_IN_LOCATIONS = new ModelResourceLocation[VARIANT_COUNT];
    private static final ModelResourceLocation[] PORT_OUT_LOCATIONS = new ModelResourceLocation[VARIANT_COUNT];
    private static final ModelResourceLocation[] SUPPORT_LOCATIONS = new ModelResourceLocation[VARIANT_COUNT];
    private static final BakedModel[][] shaftModels = new BakedModel[VARIANT_COUNT][];
    private static final BakedModel[] portInModels = new BakedModel[VARIANT_COUNT];
    private static final BakedModel[] portOutModels = new BakedModel[VARIANT_COUNT];
    private static final BakedModel[] supportModels = new BakedModel[VARIANT_COUNT];

    static {
        for (int variant = 0; variant < VARIANT_COUNT; variant++) {
            String prefix = "gearbox_" + (2 << variant) + "x";
            int shaftCount = SHAFT_SPEED_FACTORS[variant].length;
            SHAFT_LOCATIONS[variant] = new ModelResourceLocation[shaftCount];
            for (int stage = 0; stage < shaftCount; stage++) {
                SHAFT_LOCATIONS[variant][stage] = location(prefix + "_shaft_" + stage);
            }
            PORT_IN_LOCATIONS[variant] = location(prefix + "_port_in");
            PORT_OUT_LOCATIONS[variant] = location(prefix + "_port_out");
            SUPPORT_LOCATIONS[variant] = location(prefix + "_supports");
        }
    }

    private static ModelResourceLocation location(String name) {
        return ModelResourceLocation.standalone(
                ResourceLocation.fromNamespaceAndPath(RotaryAddon.MOD_ID, "block/redrawn/gearbox/" + name));
    }

    public RotaryGearboxRenderer(BlockEntityRendererProvider.Context context) {
    }

    public static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
        for (int variant = 0; variant < VARIANT_COUNT; variant++) {
            for (ModelResourceLocation location : SHAFT_LOCATIONS[variant]) {
                event.register(location);
            }
            event.register(PORT_IN_LOCATIONS[variant]);
            event.register(PORT_OUT_LOCATIONS[variant]);
            event.register(SUPPORT_LOCATIONS[variant]);
        }
    }

    public static void modelBakingCompleted(ModelEvent.BakingCompleted event) {
        for (int variant = 0; variant < VARIANT_COUNT; variant++) {
            ModelResourceLocation[] locations = SHAFT_LOCATIONS[variant];
            BakedModel[] models = new BakedModel[locations.length];
            for (int stage = 0; stage < locations.length; stage++) {
                models[stage] = event.getModels().get(locations[stage]);
            }
            shaftModels[variant] = models;
            portInModels[variant] = event.getModels().get(PORT_IN_LOCATIONS[variant]);
            portOutModels[variant] = event.getModels().get(PORT_OUT_LOCATIONS[variant]);
            supportModels[variant] = event.getModels().get(SUPPORT_LOCATIONS[variant]);
        }
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(RotaryTransmissions.GEARBOX_BE.get(), RotaryGearboxRenderer::new);
    }

    @Override
    public void render(RotaryGearboxBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        BlockState state = be.getBlockState();
        if (!(state.getBlock() instanceof RotaryGearboxBlock)) {
            return;
        }
        int variant = state.getValue(RotaryGearboxBlock.RATIO) - 1;
        BakedModel[] models = shaftModels[variant];
        if (models == null) {
            return;
        }
        Direction facing = state.getValue(DirectionalKineticBlock.FACING);
        float x = switch (facing) {
            case UP -> 270.0F;
            case DOWN -> 90.0F;
            default -> 0.0F;
        };
        float y = facing.getAxis().isHorizontal() ? (facing.toYRot() + 180.0F) % 360.0F : 0.0F;
        boolean inverted = be.inverted();
        // Local +Z points away from FACING before the inner assembly is flipped.
        float rotationSign = facing.getAxisDirection().getStep() * (inverted ? 1.0F : -1.0F);
        boolean stopped = be.getSpeed() == 0.0F;
        float fastSpeed = stopped ? 0.0F : be.speedOnSideB() * rotationSign;
        float slowSpeed = stopped ? 0.0F : be.speedOnSideA() * rotationSign;
        float portOffset = KineticBlockEntityRenderer.getRotationOffsetForPosition(
                be, be.getBlockPos(), facing.getAxis()) * Mth.DEG_TO_RAD * rotationSign;
        VertexConsumer buffer = bufferSource.getBuffer(RenderType.cutout());

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.mulPose(RotaryRenderHelper.variantQuaternion(x, y));
        if (inverted) {
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        }
        poseStack.translate(-0.5D, -0.5D, -0.5D);
        renderCenteredPart(poseStack, buffer, supportModels[variant], 0.0F, packedLight, packedOverlay);
        renderCenteredPart(poseStack, buffer, portInModels[variant],
                RotaryRenderHelper.angleFor(be.getLevel(), fastSpeed) + portOffset, packedLight, packedOverlay);
        renderCenteredPart(poseStack, buffer, portOutModels[variant],
                RotaryRenderHelper.angleFor(be.getLevel(), slowSpeed) + portOffset, packedLight, packedOverlay);

        for (int stage = 0; stage < models.length; stage++) {
            BakedModel model = models[stage];
            if (model == null) {
                continue;
            }
            float speed = fastSpeed * SHAFT_SPEED_FACTORS[variant][stage];
            float[] center = SHAFT_CENTERS[stage];
            RotaryRenderHelper.renderPart(poseStack, buffer, model, center[0] / 16.0F, center[1] / 16.0F, 0.5F,
                    Direction.Axis.Z, RotaryRenderHelper.angleFor(be.getLevel(), speed),
                    packedLight, packedOverlay);
        }
        poseStack.popPose();
    }

    private static void renderCenteredPart(PoseStack poseStack, VertexConsumer buffer, BakedModel model,
                                           float angle, int packedLight, int packedOverlay) {
        if (model != null) {
            RotaryRenderHelper.renderPart(poseStack, buffer, model, 0.5F, 0.5F, 0.5F,
                    Direction.Axis.Z, angle, packedLight, packedOverlay);
        }
    }
}
