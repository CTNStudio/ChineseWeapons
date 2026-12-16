package net.mirrorloong.chineseweapons.init;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.mirrorloong.chineseweapons.ChineseweaponsMod;
import net.mirrorloong.chineseweapons.renderer.*;

@Mod.EventBusSubscriber(modid = ChineseweaponsMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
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