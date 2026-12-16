package net.mirrorloong.chineseweapons.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.mirrorloong.chineseweapons.client.event.ArmPoseEvents;
import net.mirrorloong.chineseweapons.client.event.HandRenderEvents;
import net.mirrorloong.chineseweapons.entity.TractionTrebuchetEntity;
import net.mirrorloong.chineseweapons.network.NetworkHandler;
import net.mirrorloong.chineseweapons.network.TractionTrebuchetWindPacket;

public final class TractionTrebuchetClientEvents {

    private static boolean registered;
    private static boolean windDown;
    private static double orbitRadius;
    private static float lastViewYaw;
    private static float lastViewPitch;
    private static boolean viewSensitivityInit;
    private static double lastGroundX;
    private static double lastGroundZ;

    private TractionTrebuchetClientEvents() {
    }

    public static void init() {
        if (registered) {
            return;
        }
        registered = true;
        ArmPoseEvents.registerPre(TractionTrebuchetClientEvents::applyOperatingPre);
        ArmPoseEvents.register(TractionTrebuchetClientEvents::applyOperatingPose);
        HandRenderEvents.registerFull(TractionTrebuchetClientEvents::onRenderHand);
        ClientTickEvents.END_CLIENT_TICK.register(TractionTrebuchetClientEvents::onClientTick);
        WorldRenderEvents.START.register(context -> smoothOperatingView());
    }

    private static void applyOperatingPre(HumanoidModel<?> model, LivingEntity entity) {
        if (!(entity instanceof Player player)) {
            return;
        }
        TractionTrebuchetEntity trebuchet = TractionTrebuchetEntity.findOperating(player);
        if (trebuchet == null) {
            return;
        }
        Vec3 center = trebuchet.position();
        double dx = player.getX() - center.x;
        double dz = player.getZ() - center.z;
        float bodyYaw = dx * dx + dz * dz < 1.0E-4D
                ? trebuchet.getYRot()
                : (float) (Math.atan2(-dx, dz) * (180.0D / Math.PI)) + 180.0F;
        player.yBodyRot = bodyYaw;
        player.yBodyRotO = bodyYaw;
        player.yHeadRot = player.getYRot();
        player.yHeadRotO = player.getYRot();
    }

    private static void applyOperatingPose(HumanoidModel<?> model, LivingEntity entity) {
        if (!(entity instanceof Player player)) {
            return;
        }
        TractionTrebuchetEntity trebuchet = TractionTrebuchetEntity.findOperating(player);
        if (trebuchet == null) {
            return;
        }
        float stroke = BedCrossbowClientEvents.handStroke(trebuchet.getChargeRatio());
        BedCrossbowClientEvents.applyChargeArmPose(model, HumanoidArm.RIGHT, stroke);
        BedCrossbowClientEvents.applyChargeArmPose(model, HumanoidArm.LEFT, stroke);
    }

    private static boolean onRenderHand(PoseStack poseStack, Player player, InteractionHand hand,
                                        net.minecraft.world.item.ItemStack stack, float partialTick,
                                        MultiBufferSource buffer, int packedLight) {
        LocalPlayer localPlayer = Minecraft.getInstance().player;
        if (localPlayer == null || localPlayer.isInvisible()) {
            return false;
        }
        TractionTrebuchetEntity trebuchet = TractionTrebuchetEntity.findOperating(localPlayer);
        if (trebuchet == null) {
            return false;
        }
        BedCrossbowClientEvents.renderFirstPersonArms(poseStack, buffer, packedLight, localPlayer,
                BedCrossbowClientEvents.handStroke(trebuchet.getChargeRatio()));
        return true;
    }

    private static void onClientTick(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return;
        }
        TractionTrebuchetEntity trebuchet = TractionTrebuchetEntity.findOperating(player);
        if (trebuchet == null) {
            windDown = false;
            orbitRadius = 0.0D;
            lastGroundX = player.getX();
            lastGroundZ = player.getZ();
            return;
        }

        boolean down = minecraft.options.keyUse.isDown();
        if (down != windDown) {
            windDown = down;
            NetworkHandler.sendToServer(new TractionTrebuchetWindPacket(down));
        }

        applyMovementLock(player, trebuchet);
    }

    private static void applyMovementLock(LocalPlayer player, TractionTrebuchetEntity trebuchet) {
        player.setPos(lastGroundX, player.getY(), lastGroundZ);
        player.setDeltaMovement(0.0D, player.getDeltaMovement().y, 0.0D);

        Minecraft minecraft = Minecraft.getInstance();
        boolean left = minecraft.options.keyLeft.isDown();
        boolean right = minecraft.options.keyRight.isDown();
        if (left == right) {
            lastGroundX = player.getX();
            lastGroundZ = player.getZ();
            return;
        }

        Vec3 center = trebuchet.position();
        double dx = player.getX() - center.x;
        double dz = player.getZ() - center.z;
        double radius = Math.sqrt(dx * dx + dz * dz);
        if (radius >= 0.8D && radius <= 4.0D) {
            double step = (right ? 1.0D : -1.0D) * 0.035D;
            double angle = Math.atan2(dx, dz) + step;
            player.setPos(center.x + Math.sin(angle) * radius, player.getY(), center.z + Math.cos(angle) * radius);
        }

        lastGroundX = player.getX();
        lastGroundZ = player.getZ();
    }

    public static float clampCameraYaw(float cameraYaw) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return cameraYaw;
        }
        TractionTrebuchetEntity trebuchet = TractionTrebuchetEntity.findOperating(player);
        if (trebuchet == null) {
            return cameraYaw;
        }
        Vec3 center = trebuchet.position();
        double dx = player.getX() - center.x;
        double dz = player.getZ() - center.z;
        float radialYaw = dx * dx + dz * dz < 1.0E-4D
                ? trebuchet.getYRot()
                : (float) (Math.atan2(-dx, dz) * (180.0D / Math.PI)) + 180.0F;
        float diff = Mth.wrapDegrees(cameraYaw - radialYaw);
        if (diff > 30.0F) {
            return Mth.rotLerp(0.35F, cameraYaw, radialYaw + 30.0F);
        }
        if (diff < -30.0F) {
            return Mth.rotLerp(0.35F, cameraYaw, radialYaw - 30.0F);
        }
        return cameraYaw;
    }

    private static void smoothOperatingView() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return;
        }
        TractionTrebuchetEntity trebuchet = TractionTrebuchetEntity.findOperating(player);
        if (trebuchet == null) {
            viewSensitivityInit = false;
            return;
        }
        if (!viewSensitivityInit) {
            lastViewYaw = player.getYRot();
            lastViewPitch = player.getXRot();
            viewSensitivityInit = true;
            return;
        }

        float yawDelta = Mth.wrapDegrees(player.getYRot() - lastViewYaw);
        player.setYRot(lastViewYaw + yawDelta * 0.28F);
        float pitchDelta = player.getXRot() - lastViewPitch;
        player.setXRot(lastViewPitch + pitchDelta * 0.20F);

        Vec3 center = trebuchet.position();
        double dx = player.getX() - center.x;
        double dz = player.getZ() - center.z;
        float radialYaw = dx * dx + dz * dz < 1.0E-4D
                ? trebuchet.getYRot()
                : (float) (Math.atan2(-dx, dz) * (180.0D / Math.PI)) + 180.0F;
        float diff = Mth.wrapDegrees(player.getYRot() - radialYaw);
        if (diff > 30.0F) {
            player.setYRot(Mth.rotLerp(0.35F, player.getYRot(), radialYaw + 30.0F));
        } else if (diff < -30.0F) {
            player.setYRot(Mth.rotLerp(0.35F, player.getYRot(), radialYaw - 30.0F));
        }

        lastViewYaw = player.getYRot();
        lastViewPitch = player.getXRot();
    }
}
