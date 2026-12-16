package net.mirrorloong.chineseweapons.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.mirrorloong.chineseweapons.ChineseweaponsMod;
import net.mirrorloong.chineseweapons.entity.TractionTrebuchetPartEntity;

public class TractionTrebuchetPartRenderer extends EntityRenderer<TractionTrebuchetPartEntity> {

    private static final ResourceLocation EMPTY =
            ResourceLocation.fromNamespaceAndPath(ChineseweaponsMod.MODID, "textures/entity/traction_trebuchet.png");

    public TractionTrebuchetPartRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(TractionTrebuchetPartEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
    }

    @Override
    public ResourceLocation getTextureLocation(TractionTrebuchetPartEntity entity) {
        return EMPTY;
    }
}
