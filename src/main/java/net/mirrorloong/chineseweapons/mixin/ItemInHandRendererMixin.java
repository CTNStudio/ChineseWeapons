package net.mirrorloong.chineseweapons.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.mirrorloong.chineseweapons.client.event.HandRenderEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {

    @Inject(
            method = "renderArmWithItem(Lnet/minecraft/client/player/AbstractClientPlayer;FFLnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void chineseweapons$renderHand(AbstractClientPlayer player, float frameInterp, float pitch,
                                           InteractionHand hand, float swingProgress, ItemStack stack,
                                           float equipProgress, PoseStack poseStack,
                                           MultiBufferSource buffer, int combinedLight, CallbackInfo ci) {
        if (player.isScoping()) {
            return;
        }
        float partialTick = Minecraft.getInstance().getFrameTime();
        if (HandRenderEvents.invokeTransforms(poseStack, player, hand, stack, partialTick,
                equipProgress, swingProgress)) {
            Minecraft minecraft = Minecraft.getInstance();
            ItemRenderer itemRenderer = minecraft.getItemRenderer();
            boolean leftHand = player.getMainArm() == HumanoidArm.LEFT;
            ItemDisplayContext context;
            if (hand == InteractionHand.MAIN_HAND) {
                context = player.getMainArm() == HumanoidArm.RIGHT
                        ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
                        : ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
            } else {
                context = player.getMainArm() == HumanoidArm.RIGHT
                        ? ItemDisplayContext.FIRST_PERSON_LEFT_HAND
                        : ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
            }
            BakedModel model = itemRenderer.getModel(stack, player.level(), player, 0);
            itemRenderer.render(stack, context, leftHand, poseStack, buffer,
                    combinedLight, OverlayTexture.NO_OVERLAY, model);
            ci.cancel();
            return;
        }
        if (HandRenderEvents.invokeAll(poseStack, player, hand, stack, partialTick, buffer, combinedLight)) {
            ci.cancel();
        }
    }
}
