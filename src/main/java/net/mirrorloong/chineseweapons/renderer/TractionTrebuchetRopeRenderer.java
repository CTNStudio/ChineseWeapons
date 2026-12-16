package net.mirrorloong.chineseweapons.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.mirrorloong.chineseweapons.ChineseweaponsMod;
import net.mirrorloong.chineseweapons.entity.TractionTrebuchetEntity;
import org.joml.Matrix4f;

@Mod.EventBusSubscriber(modid = ChineseweaponsMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class TractionTrebuchetRopeRenderer {

    private static final int SEGMENTS = 24;

    private TractionTrebuchetRopeRenderer() {
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        for (TractionTrebuchetEntity trebuchet : player.level().getEntitiesOfClass(
                TractionTrebuchetEntity.class, player.getBoundingBox().inflate(20.0D))) {
            if (!trebuchet.isTowedBy(player)) {
                continue;
            }
            Vec3 start = player.getRopeHoldPosition(event.getPartialTick());
            Vec3 end = trebuchet.getRopeMainPos();
            drawRope(event.getPoseStack(), event.getCamera().getPosition(), start, end);
        }
    }

    private static void drawRope(PoseStack poseStack, Vec3 camera, Vec3 start, Vec3 end) {
        double length = start.distanceTo(end);
        double sag = Math.min(1.15D, length * 0.16D);
        PoseStack.Pose pose = poseStack.last();
        MultiBufferSource.BufferSource buffer =
                Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer consumer = buffer.getBuffer(RenderType.leash());
        Matrix4f matrix = pose.pose();

        Vec3 direction = end.subtract(start);
        Vec3 side = new Vec3(-direction.z, 0.0D, direction.x);
        if (side.lengthSqr() < 1.0E-6D) {
            side = new Vec3(0.025D, 0.0D, 0.0D);
        } else {
            side = side.normalize().scale(0.035D);
        }

        for (int i = 0; i <= SEGMENTS; i++) {
            double t = i / (double) SEGMENTS;
            Vec3 point = start.lerp(end, t);
            point = point.add(0.0D, -Math.sin(Math.PI * t) * sag, 0.0D);
            addPoint(consumer, matrix, camera, point, side);
        }
        buffer.endBatch(RenderType.leash());
    }

    private static void addPoint(VertexConsumer consumer, Matrix4f matrix, Vec3 camera,
                                 Vec3 point, Vec3 side) {
        Vec3 left = point.add(side);
        Vec3 right = point.subtract(side);
        consumer.vertex(matrix, (float) (left.x - camera.x), (float) (left.y - camera.y),
                        (float) (left.z - camera.z))
                .color(0.55F, 0.38F, 0.22F, 1.0F)
                .uv2(net.minecraft.client.renderer.LightTexture.FULL_BRIGHT)
                .endVertex();
        consumer.vertex(matrix, (float) (right.x - camera.x), (float) (right.y - camera.y),
                        (float) (right.z - camera.z))
                .color(0.55F, 0.38F, 0.22F, 1.0F)
                .uv2(net.minecraft.client.renderer.LightTexture.FULL_BRIGHT)
                .endVertex();
    }
}
