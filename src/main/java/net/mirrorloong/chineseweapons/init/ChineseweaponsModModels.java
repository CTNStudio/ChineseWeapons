
package net.mirrorloong.chineseweapons.init;

import net.mirrorloong.chineseweapons.client.model.*;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.api.distmarker.Dist;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = {Dist.CLIENT})
public class ChineseweaponsModModels {
	@SubscribeEvent
	public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
		event.registerLayerDefinition(Modelmountain_character_armor.LAYER_LOCATION, Modelmountain_character_armor::createBodyLayer);
		event.registerLayerDefinition(Modelearly_tang_dynasty_ming_guang_armor.LAYER_LOCATION, Modelearly_tang_dynasty_ming_guang_armor::createBodyLayer);
		event.registerLayerDefinition(Modelmiddle_tang_dynasty_ming_guang_armor.LAYER_LOCATION, Modelmiddle_tang_dynasty_ming_guang_armor::createBodyLayer);
        event.registerLayerDefinition(Modellate_tang_dynasty_ming_guang_armor.LAYER_LOCATION, Modellate_tang_dynasty_ming_guang_armor::createBodyLayer);
		event.registerLayerDefinition(Modelfootmen_armor.LAYER_LOCATION, Modelfootmen_armor::createBodyLayer);
		event.registerLayerDefinition(Modelblack_chui_armor.LAYER_LOCATION, Modelblack_chui_armor::createBodyLayer);
		event.registerLayerDefinition(Modeltang_dynasty_infantry_armor.LAYER_LOCATION, Modeltang_dynasty_infantry_armor::createBodyLayer);
		event.registerLayerDefinition(Modelfine_scale_armor.LAYER_LOCATION, Modelfine_scale_armor::createBodyLayer);
        event.registerLayerDefinition(Modelsuanni_helmet.LAYER_LOCATION, Modelsuanni_helmet::createBodyLayer);
        event.registerLayerDefinition(Modelbohai_helmet.LAYER_LOCATION, Modelbohai_helmet::createBodyLayer);
        event.registerLayerDefinition(ModelSongJavelinModel.LAYER_LOCATION, ModelSongJavelinModel::createBodyLayer);
        event.registerLayerDefinition(ModelSongStandingShield.LAYER_LOCATION, ModelSongStandingShield::createBodyLayer);
        event.registerLayerDefinition(Modelbed_crossbow.LAYER_LOCATION, Modelbed_crossbow::createBodyLayer);
        event.registerLayerDefinition(Modelbed_crossbow_bolt.LAYER_LOCATION, Modelbed_crossbow_bolt::createBodyLayer);
        event.registerLayerDefinition(Modeltraction_trebuchet.LAYER_LOCATION, Modeltraction_trebuchet::createBodyLayer);
        event.registerLayerDefinition(Modeltraction_trebuchet_shoot.LAYER_LOCATION, Modeltraction_trebuchet_shoot::createBodyLayer);
        event.registerLayerDefinition(Modelsong_dynasty_infantry_armor.LAYER_LOCATION, Modelsong_dynasty_infantry_armor::createBodyLayer);
        event.registerLayerDefinition(Modelface_guard.LAYER_LOCATION, Modelface_guard::createBodyLayer);
	}
}
