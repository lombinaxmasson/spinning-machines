package com.rotarycraft.addon.rotary.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.rotarycraft.addon.rotary.RotaryAddon;
import com.rotarycraft.addon.rotary.transmission.RotaryGearboxBlock;
import com.rotarycraft.addon.rotary.transmission.RotaryGearboxBlockEntity;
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

public class RotaryGearboxRenderer implements BlockEntityRenderer<RotaryGearboxBlockEntity> {

    private static final String[][] SHAFT_NAMES = {
            {"gearbox_2x_shaft_0", "gearbox_2x_shaft_1"},
            {"gearbox_4x_shaft_0", "gearbox_4x_shaft_1", "gearbox_4x_shaft_2"},
            {"gearbox_8x_shaft_0", "gearbox_8x_shaft_1", "gearbox_8x_shaft_2", "gearbox_8x_shaft_3"},
            {"gearbox_16x_shaft_0", "gearbox_16x_shaft_1", "gearbox_16x_shaft_2", "gearbox_16x_shaft_3",
                    "gearbox_16x_shaft_4"},
    };

    private static final ModelResourceLocation[][] SHAFT_LOCATIONS = new ModelResourceLocation[SHAFT_NAMES.length][];
    private static final BakedModel[][] shaftModels = new BakedModel[SHAFT_NAMES.length][];

    static {
        for (int variant = 0; variant < SHAFT_NAMES.length; variant++) {
            String[] names = SHAFT_NAMES[variant];
            SHAFT_LOCATIONS[variant] = new ModelResourceLocation[names.length];
            for (int stage = 0; stage < names.length; stage++) {
                SHAFT_LOCATIONS[variant][stage] = ModelResourceLocation.standalone(
                        ResourceLocation.fromNamespaceAndPath(RotaryAddon.MOD_ID,
                                "block/redrawn/gearbox/" + names[stage]));
            }
        }
    }

    public RotaryGearboxRenderer(BlockEntityRendererProvider.Context context) {
    }

    public static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
        for (ModelResourceLocation[] locations : SHAFT_LOCATIONS) {
            for (ModelResourceLocation location : locations) {
                event.register(location);
            }
        }
    }

    public static void modelBakingCompleted(ModelEvent.BakingCompleted event) {
        for (int variant = 0; variant < SHAFT_LOCATIONS.length; variant++) {
            ModelResourceLocation[] locations = SHAFT_LOCATIONS[variant];
            BakedModel[] models = new BakedModel[locations.length];
            for (int stage = 0; stage < locations.length; stage++) {
                models[stage] = event.getModels().get(locations[stage]);
            }
            shaftModels[variant] = models;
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
        BakedModel[] models = shaftModels[state.getValue(RotaryGearboxBlock.RATIO) - 1];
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
        float fastSpeed = be.speedOnSideB();
        VertexConsumer buffer = bufferSource.getBuffer(RenderType.cutout());

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.mulPose(RotaryRenderHelper.variantQuaternion(x, y));
        poseStack.translate(-0.5D, -0.5D, -0.5D);
        for (int stage = 0; stage < models.length; stage++) {
            BakedModel model = models[stage];
            if (model == null) {
                continue;
            }
            float speed = fastSpeed * (stage % 2 == 0 ? 1.0F : -1.0F) / (1 << stage);
            float pivot = (stage % 2 == 0 ? 6.0F : 10.0F) / 16.0F;
            RotaryRenderHelper.renderPart(poseStack, buffer, model, pivot, pivot, 8.0F / 16.0F,
                    Direction.Axis.Z, RotaryRenderHelper.angleFor(be.getLevel(), speed),
                    packedLight, packedOverlay);
        }
        poseStack.popPose();
    }
}
