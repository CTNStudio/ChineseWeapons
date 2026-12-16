package net.mirrorloong.chineseweapons.init;

import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.mirrorloong.chineseweapons.renderer.SongJavelinRenderer;
import net.mirrorloong.chineseweapons.renderer.SongStandingShieldRenderer;
import net.mirrorloong.chineseweapons.renderer.BedCrossbowRenderer;
import net.mirrorloong.chineseweapons.renderer.BedCrossbowBoltRenderer;
import net.mirrorloong.chineseweapons.renderer.TractionTrebuchetRenderer;
import net.mirrorloong.chineseweapons.renderer.TractionTrebuchetPartRenderer;
import net.mirrorloong.chineseweapons.renderer.TrebuchetBombRenderer;
import net.mirrorloong.chineseweapons.renderer.BlockDisguiseRenderer;

public class ChineseweaponsModEvents {
    //old api @SubscribeEvent registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) -> new api EntityRendererRegistry.register(...)
    public static void registerEntityRenderers() {
                EntityRendererRegistry.register(ChineseweaponsModEntities.SONG_JAVELIN_PROJECTILE.get(),
                SongJavelinRenderer::new);
                EntityRendererRegistry.register(ChineseweaponsModEntities.STANDING_SHIELD.get(),
                SongStandingShieldRenderer::new);
                EntityRendererRegistry.register(ChineseweaponsModEntities.BED_CROSSBOW.get(),
                BedCrossbowRenderer::new);
                EntityRendererRegistry.register(ChineseweaponsModEntities.BED_CROSSBOW_BOLT.get(),
                BedCrossbowBoltRenderer::new);
                EntityRendererRegistry.register(ChineseweaponsModEntities.TRACTION_TREBUCHET.get(),
                TractionTrebuchetRenderer::new);
                EntityRendererRegistry.register(ChineseweaponsModEntities.TRACTION_TREBUCHET_PART.get(),
                TractionTrebuchetPartRenderer::new);
                EntityRendererRegistry.register(ChineseweaponsModEntities.TREBUCHET_BOMB.get(),
                TrebuchetBombRenderer::new);
                EntityRendererRegistry.register(ChineseweaponsModEntities.BLOCK_DISGUISE.get(),
                BlockDisguiseRenderer::new);
    }
}
