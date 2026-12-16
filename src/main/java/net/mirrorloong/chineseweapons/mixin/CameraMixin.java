package net.mirrorloong.chineseweapons.mixin;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.mirrorloong.chineseweapons.client.BedCrossbowClientEvents;
import net.mirrorloong.chineseweapons.client.TractionTrebuchetClientEvents;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {

    @Shadow
    private float yRot;

    @Shadow
    private float xRot;

    @Shadow
    @Final
    private Quaternionf rotation;

    @Shadow
    protected abstract void setRotation(float yRot, float xRot);

    @Inject(
            method = "setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V",
            at = @At("TAIL")
    )
    private void chineseweapons$cameraAngles(BlockGetter level, Entity entity, boolean detached,
                                             boolean thirdPersonReverse, float partialTick, CallbackInfo ci) {
        float yaw = TractionTrebuchetClientEvents.clampCameraYaw(this.yRot);
        float pitch = this.xRot;
        boolean changed = yaw != this.yRot;

        if (BedCrossbowClientEvents.hasCameraShake()) {
            yaw += BedCrossbowClientEvents.shakeYaw(partialTick);
            pitch += BedCrossbowClientEvents.shakePitch(partialTick);
            changed = true;
        }

        if (changed) {
            this.setRotation(yaw, pitch);
        }

        if (BedCrossbowClientEvents.hasCameraShake()) {
            this.rotation.rotateZ((float) Math.toRadians(
                    BedCrossbowClientEvents.shakeRoll(partialTick)));
        }
    }
}
