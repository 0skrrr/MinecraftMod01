package dev.oskrrr.backrooms.features.rifts.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.oskrrr.backrooms.features.rifts.RiftSeam;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;

public final class RiftRenderer {
    private static final double MAX_VIEW_DISTANCE = 64.0;
    private static final float SURFACE_OFFSET = 0.004F;
    private static final float CORE_HALF_WIDTH = (float) RiftSeam.WIDTH / 4;
    private static final float EDGE_HALF_WIDTH = (float) RiftSeam.WIDTH / 2;
    private static final float EDGE_TAPER = 2.0F / 16.0F;
    private static final int CORE_COLOR = ARGB.color(255, 0, 0, 0);
    private static final int EDGE_COLOR = ARGB.color(130, 0, 0, 0);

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
        Vec3 offset = Vec3.atLowerCornerOf(seam.origin()).subtract(camera);
        poseStack.pushPose();
        poseStack.translate(offset.x, offset.y, offset.z);
        collector.submitCustomGeometry(poseStack, RenderTypes.debugQuads(), (pose, buffer) -> drawSeam(pose, buffer, seam));
        poseStack.popPose();
    }

    private static void drawSeam(PoseStack.Pose pose, VertexConsumer buffer, RiftSeam seam) {
        float edgeStart = EDGE_TAPER;
        float edgeEnd = seam.length() - EDGE_TAPER;
        drawStripe(pose, buffer, seam, 0, seam.length(), -CORE_HALF_WIDTH, CORE_HALF_WIDTH, CORE_COLOR);
        drawStripe(pose, buffer, seam, edgeStart, edgeEnd, -EDGE_HALF_WIDTH, -CORE_HALF_WIDTH, EDGE_COLOR);
        drawStripe(pose, buffer, seam, edgeStart, edgeEnd, CORE_HALF_WIDTH, EDGE_HALF_WIDTH, EDGE_COLOR);
    }

    private static void drawStripe(PoseStack.Pose pose, VertexConsumer buffer, RiftSeam seam,
                                   float start, float end, float left, float right, int color) {
        drawCorner(pose, buffer, seam, start, left, color);
        drawCorner(pose, buffer, seam, start, right, color);
        drawCorner(pose, buffer, seam, end, right, color);
        drawCorner(pose, buffer, seam, end, left, color);
    }

    private static void drawCorner(PoseStack.Pose pose, VertexConsumer buffer, RiftSeam seam, float along, float across, int color) {
        Direction alongDirection = seam.along().getPositive();
        Direction acrossDirection = seam.across().getPositive();
        Direction face = seam.face();
        buffer.addVertex(pose,
                alongDirection.getStepX() * along + acrossDirection.getStepX() * across + face.getStepX() * SURFACE_OFFSET,
                alongDirection.getStepY() * along + acrossDirection.getStepY() * across + face.getStepY() * SURFACE_OFFSET,
                alongDirection.getStepZ() * along + acrossDirection.getStepZ() * across + face.getStepZ() * SURFACE_OFFSET
        ).setColor(color);
    }
}
