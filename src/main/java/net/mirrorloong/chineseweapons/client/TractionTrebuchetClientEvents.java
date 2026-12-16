package net.mirrorloong.chineseweapons.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.client.player.Input;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.IArmPoseTransformer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.mirrorloong.chineseweapons.ChineseweaponsMod;
import net.mirrorloong.chineseweapons.entity.TractionTrebuchetEntity;
import net.mirrorloong.chineseweapons.network.TractionTrebuchetWindPacket;

@EventBusSubscriber(modid = ChineseweaponsMod.MODID, value = Dist.CLIENT)
public final class TractionTrebuchetClientEvents {

    @OnlyIn(Dist.CLIENT)
    public static final class EnumParams {
        public static final EnumProxy<HumanoidModel.ArmPose> OPERATING_POSE_PROXY =
                new EnumProxy<>(
                        HumanoidModel.ArmPose.class,
                        false,
                        (IArmPoseTransformer) (model, entity, arm) -> {
                            if (!(entity instanceof Player player)) {
                                return;
                            }
                            TractionTrebuchetEntity trebuchet = TractionTrebuchetEntity.findOperating(player);
                            if (trebuchet == null) {
                                return;
                            }
                            BedCrossbowClientEvents.applyChargeArmPose(model, arm,
                                    BedCrossbowClientEvents.handStroke(trebuchet.getChargeRatio()));
                        }
                );
    }

    private static final HumanoidModel.ArmPose OPERATING_POSE =
            HumanoidModel.ArmPose.valueOf("CHINESEWEAPONS_TRACTION_TREBUCHET_OPERATE");

    private static boolean windDown;
    private static double orbitRadius;
    private static float lastViewYaw;
    private static float lastViewPitch;
    private static boolean viewSensitivityInit;

    private TractionTrebuchetClientEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        LocalPlayer player = Minecraft.getInstance().player;
        TractionTrebuchetEntity trebuchet = TractionTrebuchetEntity.findOperating(player);
        if (trebuchet == null) {
            windDown = false;
            return;
        }
        boolean down = Minecraft.getInstance().options.keyUse.isDown();
        if (down != windDown) {
            windDown = down;
            PacketDistributor.sendToServer(new TractionTrebuchetWindPacket(down));
        }
    }

    @SubscribeEvent
    public static void onMovementInput(MovementInputUpdateEvent event) {
        if (!(event.getEntity() instanceof LocalPlayer player)) {
            return;
        }
        TractionTrebuchetEntity trebuchet = TractionTrebuchetEntity.findOperating(player);
        if (trebuchet == null) {
            orbitRadius = 0.0D;
            return;
        }
        Input input = event.getInput();
        input.forwardImpulse = 0.0F;
        input.leftImpulse = 0.0F;
        input.jumping = false;

        Minecraft minecraft = Minecraft.getInstance();
        boolean left = minecraft.options.keyLeft.isDown();
        boolean right = minecraft.options.keyRight.isDown();
        if (left == right) {
            return;
        }

        Vec3 center = trebuchet.position();
        double dx = player.getX() - center.x;
        double dz = player.getZ() - center.z;
        double radius = Math.sqrt(dx * dx + dz * dz);
        if (radius < 0.8D || radius > 4.0D) {
            return;
        }
        if (orbitRadius <= 0.0D) {
            orbitRadius = radius;
        }

        double angle = Math.atan2(dx, dz);
        double dir = right ? 1.0D : -1.0D;
        double tx = Math.cos(angle) * dir;
        double tz = -Math.sin(angle) * dir;

        double ux = dx / radius;
        double uz = dz / radius;
        double error = (orbitRadius - radius) * 0.35D;
        tx += ux * error;
        tz += uz * error;
        double length = Math.sqrt(tx * tx + tz * tz);
        if (length < 1.0E-4D) {
            return;
        }
        tx /= length;
        tz /= length;

        float yaw = player.getYRot();
        double fx = -Math.sin(Math.toRadians(yaw));
        double fz = Math.cos(Math.toRadians(yaw));
        double lx = Math.cos(Math.toRadians(yaw));
        double lz = Math.sin(Math.toRadians(yaw));
        input.forwardImpulse = (float) (tx * fx + tz * fz);
        input.leftImpulse = (float) (tx * lx + tz * lz);
    }

    @SubscribeEvent
    public static void onRenderFrame(RenderFrameEvent.Pre event) {
        LocalPlayer player = Minecraft.getInstance().player;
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

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        LocalPlayer player = Minecraft.getInstance().player;
        TractionTrebuchetEntity trebuchet = TractionTrebuchetEntity.findOperating(player);
        if (trebuchet == null) {
            return;
        }
        Vec3 center = trebuchet.position();
        double dx = player.getX() - center.x;
        double dz = player.getZ() - center.z;
        float radialYaw = dx * dx + dz * dz < 1.0E-4D
                ? trebuchet.getYRot()
                : (float) (Math.atan2(-dx, dz) * (180.0D / Math.PI)) + 180.0F;
        float diff = Mth.wrapDegrees(event.getYaw() - radialYaw);
        if (diff > 30.0F) {
            event.setYaw(Mth.rotLerp(0.35F, event.getYaw(), radialYaw + 30.0F));
        } else if (diff < -30.0F) {
            event.setYaw(Mth.rotLerp(0.35F, event.getYaw(), radialYaw - 30.0F));
        }
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.isInvisible()) {
            return;
        }
        TractionTrebuchetEntity trebuchet = TractionTrebuchetEntity.findOperating(player);
        if (trebuchet == null) {
            return;
        }
        event.setCanceled(true);
        BedCrossbowClientEvents.renderFirstPersonArms(event, player, OPERATING_POSE);
    }

    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();
        TractionTrebuchetEntity trebuchet = TractionTrebuchetEntity.findOperating(player);
        if (trebuchet == null) {
            return;
        }
        PlayerModel<AbstractClientPlayer> model = event.getRenderer().getModel();
        model.rightArmPose = OPERATING_POSE;
        model.leftArmPose = OPERATING_POSE;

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
}
