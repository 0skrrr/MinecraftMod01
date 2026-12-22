package dev.oskrrr.backrooms.features.rifts.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.oskrrr.backrooms.features.rifts.RiftSeam;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public final class RiftRenderer {
    private static final double MAX_VIEW_DISTANCE = 64.0;
    private static final float SURFACE_OFFSET = 0.004F;
    private static final float HALF_WIDTH = (float) RiftSeam.WIDTH / 2;
    private static final float PIECE_LENGTH = 1.0F / 8.0F;
    private static final Identifier HALLWAY_WALL = Identifier.withDefaultNamespace("textures/block/dark_oak_planks.png");
    private static final RenderType VIEW = RenderTypes.entitySolid(HALLWAY_WALL);
    private static final int DIM_LIGHT = ARGB.color(255, 70, 62, 52);

    private RiftRenderer() {
    }

    public static void submit(SubmitNodeCollector collector, PoseStack poseStack, Vec3 camera) {
        ClientRifts.forEachLoaded(seam -> {
            if (seam.strip().distanceToSqr(camera) <= MAX_VIEW_DISTANCE * MAX_VIEW_DISTANCE) {
                submitSeam(collector, poseStack, camera, seam);
            }
        });
    }

    private static void submitSeam(SubmitNodeCollector collector, PoseStack poseStack, Vec3 camera, RiftSeam seam) {
        Vec3 start = Vec3.atLowerCornerOf(seam.origin());
        Vec3 offset = start.subtract(camera);
        poseStack.pushPose();
        poseStack.translate(offset.x, offset.y, offset.z);
        collector.submitCustomGeometry(poseStack, VIEW, (pose, buffer) -> drawSeam(pose, buffer, seam, start, camera));
        poseStack.popPose();
    }

    private static void drawSeam(PoseStack.Pose pose, VertexConsumer buffer, RiftSeam seam, Vec3 start, Vec3 camera) {
        for (float from = 0; from < seam.length(); from += PIECE_LENGTH) {
            float to = Math.min(from + PIECE_LENGTH, seam.length());
            drawCorner(pose, buffer, seam, start, camera, from, -HALF_WIDTH);
            drawCorner(pose, buffer, seam, start, camera, from, HALF_WIDTH);
            drawCorner(pose, buffer, seam, start, camera, to, HALF_WIDTH);
            drawCorner(pose, buffer, seam, start, camera, to, -HALF_WIDTH);
        }
    }

    private static void drawCorner(PoseStack.Pose pose, VertexConsumer buffer, RiftSeam seam, Vec3 start, Vec3 camera,
                                   float along, float across) {
        Direction alongDirection = seam.along().getPositive();
        Direction acrossDirection = seam.across().getPositive();
        Direction face = seam.face();
        float x = alongDirection.getStepX() * along + acrossDirection.getStepX() * across + face.getStepX() * SURFACE_OFFSET;
        float y = alongDirection.getStepY() * along + acrossDirection.getStepY() * across + face.getStepY() * SURFACE_OFFSET;
        float z = alongDirection.getStepZ() * along + acrossDirection.getStepZ() * across + face.getStepZ() * SURFACE_OFFSET;
        Vec2 texture = RiftView.textureAt(start.add(x, y, z), camera, face, seam.along(), seam.across());
        buffer.addVertex(pose, x, y, z)
                .setColor(DIM_LIGHT)
                .setUv(texture.x, texture.y)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightCoordsUtil.FULL_BRIGHT)
                .setNormal(pose, face.getStepX(), face.getStepY(), face.getStepZ());
    }
}
