package net.mirrorloong.chineseweapons.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.mirrorloong.chineseweapons.ChineseweaponsMod;
import net.mirrorloong.chineseweapons.client.model.Modeltraction_trebuchet_shoot;
import net.mirrorloong.chineseweapons.entity.TrebuchetBombEntity;
import net.mirrorloong.chineseweapons.item.TrebuchetBombKind;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class TrebuchetBombRenderer extends EntityRenderer<TrebuchetBombEntity> {

    private final Modeltraction_trebuchet_shoot<TrebuchetBombEntity> model;

    public TrebuchetBombRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new Modeltraction_trebuchet_shoot<>(context.bakeLayer(Modeltraction_trebuchet_shoot.LAYER_LOCATION));
        this.shadowRadius = 0.25F;
    }

    @Override
    public void render(TrebuchetBombEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float yaw = Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot());
        boolean flash = entity.getFuseProgress() >= 0.95F && entity.tickCount % 4 < 2;
        float greenBlue = flash ? 0.15F : 1.0F;

        poseStack.pushPose();
        Vec3 motion = entity.getDeltaMovement();
        double horizontal = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
        if (horizontal > 0.01D) {
            double pivotY = entity.getBbHeight() * 0.5D;
            Vector3f axis = new Vector3f((float) motion.z, 0.0F, (float) -motion.x).normalize();
            poseStack.translate(0.0D, pivotY, 0.0D);
            poseStack.mulPose(new Quaternionf().rotateAxis(
                    (float) Math.toRadians(entity.getRollAngle()), axis));
            poseStack.translate(0.0D, -pivotY, 0.0D);
        }
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0D, -1.5D, 0.0D);
        this.model.setupAnim(entity, 0.0F, 0.0F, entity.tickCount + partialTick, 0.0F, 0.0F);
        this.model.renderToBuffer(poseStack,
                buffer.getBuffer(RenderType.entityCutoutNoCull(this.texture(entity.getKind()))),
                packedLight, OverlayTexture.NO_OVERLAY,
                packColor(greenBlue));
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    private static int packColor(float greenBlue) {
        int green = Mth.clamp((int) (greenBlue * 255.0F), 0, 255);
        return 0xFF000000 | (255 << 16) | (green << 8) | green;
    }

    private ResourceLocation texture(TrebuchetBombKind kind) {
        String path = switch (kind) {
            case CHINA_CALTROP -> "textures/block/item/china_caltrop.png";
            case IRON_CALTROP -> "textures/block/item/iron_caltrop.png";
            case SMOKE_BALL -> "textures/block/item/traction_trebuchet_shoot.png";
        };
        return ResourceLocation.fromNamespaceAndPath(ChineseweaponsMod.MODID, path);
    }

    @Override
    public ResourceLocation getTextureLocation(TrebuchetBombEntity entity) {
        return this.texture(entity.getKind());
    }
}
