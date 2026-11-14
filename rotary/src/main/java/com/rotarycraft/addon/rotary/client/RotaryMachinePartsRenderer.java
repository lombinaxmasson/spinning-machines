package com.rotarycraft.addon.rotary.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.rotarycraft.addon.common.kinetics.RotaryKineticBlockEntity;
import com.rotarycraft.addon.rotary.RotaryAddon;
import com.rotarycraft.addon.rotary.heat.RotaryHeatSources;
import com.rotarycraft.addon.rotary.machine.RotaryMachines;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;

public class RotaryMachinePartsRenderer implements BlockEntityRenderer<RotaryKineticBlockEntity> {

    public record Part(ModelResourceLocation model, float pivotX, float pivotY, float pivotZ,
                       Direction.Axis axis, float ratio) {
    }

    private static final Map<ModelResourceLocation, BakedModel> BAKED = new HashMap<>();

    public static final List<Part> GRINDER_PARTS = List.of(
            part("block/redrawn/grinder/grinder_input", 8.0F, 8.5F, 0.0F, Direction.Axis.Z, 1.0F),
            part("block/redrawn/grinder/grinder_crusher_left", 4.75F, 7.5F, 8.0F, Direction.Axis.Z, -1.0F),
            part("block/redrawn/grinder/grinder_crusher_right", 11.25F, 7.5F, 8.0F, Direction.Axis.Z, 1.0F));

    public static final List<Part> CENTRIFUGE_PARTS = List.of(
            part("block/redrawn/centrifuge/centrifuge_basket", 8.0F, 8.0F, 8.0F, Direction.Axis.Y, -1.0F));

    public static final List<Part> CRYSTALLIZER_PARTS = List.of(
            part("block/redrawn/crystallizer/crystallizer_drive", 8.0F, 8.0F, 8.0F, Direction.Axis.Z, -1.0F));

    public static final List<Part> FRICTION_HEATER_PARTS = List.of(
            part("block/redrawn/friction/friction_heater_rotor", 8.0F, 8.0F, 8.0F, Direction.Axis.Z, -1.0F));

    public static final List<Part> LAVA_MAKER_PARTS = List.of(
            part("block/redrawn/lava_maker/lava_maker_drive", 8.0F, 8.0F, 8.0F, Direction.Axis.Y, -1.0F));

    private static final List<List<Part>> ALL_PARTS = List.of(GRINDER_PARTS, CENTRIFUGE_PARTS,
            CRYSTALLIZER_PARTS, FRICTION_HEATER_PARTS, LAVA_MAKER_PARTS);

    private final List<Part> parts;

    public RotaryMachinePartsRenderer(BlockEntityRendererProvider.Context context, List<Part> parts) {
        this.parts = parts;
    }

    private static Part part(String path, float pivotX, float pivotY, float pivotZ,
                             Direction.Axis axis, float ratio) {
        return new Part(ModelResourceLocation.standalone(
                ResourceLocation.fromNamespaceAndPath(RotaryAddon.MOD_ID, path)),
                pivotX, pivotY, pivotZ, axis, ratio);
    }

    public static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
        for (List<Part> group : ALL_PARTS) {
            for (Part part : group) {
                event.register(part.model());
            }
        }
    }

    public static void modelBakingCompleted(ModelEvent.BakingCompleted event) {
        for (List<Part> group : ALL_PARTS) {
            for (Part part : group) {
                BAKED.put(part.model(), event.getModels().get(part.model()));
            }
        }
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(RotaryMachines.GRINDER.blockEntity().get(),
                context -> new RotaryMachinePartsRenderer(context, GRINDER_PARTS));
        event.registerBlockEntityRenderer(RotaryMachines.CENTRIFUGE.blockEntity().get(),
                context -> new RotaryMachinePartsRenderer(context, CENTRIFUGE_PARTS));
        event.registerBlockEntityRenderer(RotaryMachines.CRYSTALLIZER.blockEntity().get(),
                context -> new RotaryMachinePartsRenderer(context, CRYSTALLIZER_PARTS));
        event.registerBlockEntityRenderer(RotaryHeatSources.FRICTION_HEATER_BE.get(),
                context -> new RotaryMachinePartsRenderer(context, FRICTION_HEATER_PARTS));
        event.registerBlockEntityRenderer(RotaryMachines.LAVA_MAKER_BE.get(),
                context -> new RotaryMachinePartsRenderer(context, LAVA_MAKER_PARTS));
    }

    @Override
    public void render(RotaryKineticBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (this.parts.isEmpty()) {
            return;
        }
        Direction facing = be.getBlockState().getValue(DirectionalKineticBlock.FACING);
        float x = switch (facing) {
            case UP -> 270.0F;
            case DOWN -> 90.0F;
            default -> 0.0F;
        };
        float y = switch (facing) {
            case EAST -> 90.0F;
            case SOUTH -> 180.0F;
            case WEST -> 270.0F;
            default -> 0.0F;
        };
        float baseAngle = RotaryRenderHelper.angleFor(be.getLevel(), be.getTheoreticalSpeed());
        VertexConsumer buffer = bufferSource.getBuffer(RenderType.cutout());

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.mulPose(RotaryRenderHelper.variantQuaternion(x, y));
        poseStack.translate(-0.5D, -0.5D, -0.5D);
        for (Part part : this.parts) {
            BakedModel model = BAKED.get(part.model());
            if (model == null) {
                continue;
            }
            RotaryRenderHelper.renderPart(poseStack, buffer, model,
                    part.pivotX() / 16.0F, part.pivotY() / 16.0F, part.pivotZ() / 16.0F,
                    part.axis(), baseAngle * part.ratio(), packedLight, packedOverlay);
        }
        poseStack.popPose();
    }
}
