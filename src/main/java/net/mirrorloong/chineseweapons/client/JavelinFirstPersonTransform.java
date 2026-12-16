package net.mirrorloong.chineseweapons.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.mirrorloong.chineseweapons.client.event.HandRenderEvents;
import net.mirrorloong.chineseweapons.item.SongJavelinItem;

public final class JavelinFirstPersonTransform {

    private static boolean registered;

    private JavelinFirstPersonTransform() {
    }

    public static void init() {
        if (registered) {
            return;
        }
        registered = true;
        HandRenderEvents.registerTransform(JavelinFirstPersonTransform::transform);
    }

    private static boolean transform(PoseStack poseStack, Player player, InteractionHand hand,
                                     ItemStack itemInHand, float partialTick,
                                     float equipProcess, float swingProcess) {
        if (!(itemInHand.getItem() instanceof SongJavelinItem) || !player.isUsingItem()) {
            return false;
        }
        InteractionHand usingHand = player.getUsedItemHand();
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND
                ? player.getMainArm() : player.getMainArm().getOpposite();
        boolean isRightArm = arm == HumanoidArm.RIGHT;
        boolean usingRightArm = (usingHand == InteractionHand.MAIN_HAND) == isRightArm;
        if (!usingRightArm) {
            return false;
        }

        int k = isRightArm ? 1 : -1;

        poseStack.translate(k * 0.56F, -0.52F + equipProcess * -0.6F, -0.72F);

        poseStack.translate(k * -0.5F, 0.7F, 0.1F);
        poseStack.mulPose(Axis.XP.rotationDegrees(-55.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(k * 35.3F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(k * -9.785F));

        float useDuration = itemInHand.getUseDuration();
        float f7 = useDuration - (player.getUseItemRemainingTicks() - partialTick + 1.0F);
        float f11 = f7 / 10.0F;
        if (f11 > 1.0F) {
            f11 = 1.0F;
        }

        if (f11 > 0.1F) {
            float f14 = Mth.sin((f7 - 0.1F) * 1.3F);
            float f17 = f11 - 0.1F;
            float f19 = f14 * f17;
            poseStack.translate(f19 * 0.0F, f19 * 0.004F, f19 * 0.0F);
        }

        poseStack.translate(0.0F, 0.0F, f11 * 0.2F);
        poseStack.scale(1.0F, 1.0F, 1.0F + f11 * 0.2F);
        poseStack.mulPose(Axis.YN.rotationDegrees(k * 45.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(-5.0F));

        return true;
    }
}
