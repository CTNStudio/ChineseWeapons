package net.mirrorloong.chineseweapons.init;

import net.mirrorloong.chineseweapons.ChineseweaponsMod;
import net.mirrorloong.chineseweapons.renderer.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = ChineseweaponsMod.MODID, value = Dist.CLIENT)
public class ChineseweaponsModEvents {

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {

        event.registerEntityRenderer(ChineseweaponsModEntities.SONG_JAVELIN_PROJECTILE.get(),
                SongJavelinRenderer::new);

        event.registerEntityRenderer(ChineseweaponsModEntities.STANDING_SHIELD.get(),
                SongStandingShieldRenderer::new);

        event.registerEntityRenderer(ChineseweaponsModEntities.BED_CROSSBOW.get(),
                BedCrossbowRenderer::new);

        event.registerEntityRenderer(ChineseweaponsModEntities.BED_CROSSBOW_BOLT.get(),
                BedCrossbowBoltRenderer::new);

        event.registerEntityRenderer(ChineseweaponsModEntities.TRACTION_TREBUCHET.get(),
                TractionTrebuchetRenderer::new);

        event.registerEntityRenderer(ChineseweaponsModEntities.TREBUCHET_BOMB.get(),
                TrebuchetBombRenderer::new);

        event.registerEntityRenderer(ChineseweaponsModEntities.TRACTION_TREBUCHET_PART.get(),
                TractionTrebuchetPartRenderer::new);

        event.registerEntityRenderer(ChineseweaponsModEntities.BLOCK_DISGUISE.get(),
                BlockDisguiseRenderer::new);
    }
}
