package com.rotarycraft.addon.rotary.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Quaternionf;

public final class RotaryRenderHelper {

    private RotaryRenderHelper() {
    }

    public static Quaternionf variantQuaternion(float xDegrees, float yDegrees) {
        return new Quaternionf().rotateYXZ(-yDegrees * Mth.DEG_TO_RAD, -xDegrees * Mth.DEG_TO_RAD, 0.0F);
    }

    public static void renderPart(PoseStack poseStack, VertexConsumer buffer, BakedModel model,
                                  float pivotX, float pivotY, float pivotZ,
                                  Direction.Axis axis, float angle, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(pivotX, pivotY, pivotZ);
        poseStack.mulPose(switch (axis) {
            case X -> Axis.XP.rotation(angle);
            case Y -> Axis.YP.rotation(angle);
            case Z -> Axis.ZP.rotation(angle);
        });
        poseStack.translate(-pivotX, -pivotY, -pivotZ);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(
                poseStack.last(), buffer, null, model, 1.0F, 1.0F, 1.0F,
                packedLight, packedOverlay, ModelData.EMPTY, RenderType.cutout());
        poseStack.popPose();
    }

    public static float angleFor(Level level, float rpm) {
        float time = AnimationTickHolder.getRenderTime(level);
        return ((time * rpm * 0.3F) % 360.0F) * Mth.DEG_TO_RAD;
    }
}
