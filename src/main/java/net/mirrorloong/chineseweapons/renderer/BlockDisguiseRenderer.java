package net.mirrorloong.chineseweapons.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.mirrorloong.chineseweapons.entity.BlockDisguiseEntity;

public class BlockDisguiseRenderer extends EntityRenderer<BlockDisguiseEntity> {

    private final BlockRenderDispatcher blockRenderer;

    public BlockDisguiseRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.blockRenderer = Minecraft.getInstance().getBlockRenderer();
        this.shadowRadius = 0.0F;
    }

    @Override
    public void render(BlockDisguiseEntity entity, float yaw, float partialTick,
                       PoseStack pose, MultiBufferSource buffer, int light) {
        BlockState state = entity.getBlockState();
        if (state.isAir()) {
            return;
        }
        pose.pushPose();
        pose.translate(-0.5D, 0.0D, -0.5D);
        if (state.getRenderShape() == RenderShape.MODEL) {
            this.blockRenderer.renderSingleBlock(state, pose, buffer, light,
                    OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
        }
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(BlockDisguiseEntity entity) {
        return ResourceLocation.fromNamespaceAndPath("minecraft", "textures/misc/white.png");
    }
}
