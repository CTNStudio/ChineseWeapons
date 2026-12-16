package net.mirrorloong.chineseweapons.init;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.mirrorloong.chineseweapons.ChineseweaponsMod;
import net.mirrorloong.chineseweapons.entity.*;

public class ChineseweaponsModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ChineseweaponsMod.MODID);

    public static final RegistryObject<EntityType<SongJavelinProjectile>> SONG_JAVELIN_PROJECTILE =
            ENTITIES.register("song_javelin",
                    () -> EntityType.Builder.<SongJavelinProjectile>of(
                                    (type, level) -> new SongJavelinProjectile(type, level), MobCategory.MISC)
                            .sized(0.5F, 0.5F)
                            .clientTrackingRange(4)
                            .updateInterval(20)
                            .build("song_javelin"));

    public static final RegistryObject<EntityType<SongStandingShieldEntity>> STANDING_SHIELD =
            ENTITIES.register("standing_shield",
                    () -> EntityType.Builder.<SongStandingShieldEntity>of(
                                    (type, level) -> new SongStandingShieldEntity(type, level), MobCategory.MISC)
                            .sized(0.8f, 2.8f)
                            .fireImmune()
                            .build(String.valueOf(ResourceLocation.fromNamespaceAndPath(
                                    ChineseweaponsMod.MODID, "standing_shield"))));

    public static final RegistryObject<EntityType<BedCrossbowEntity>> BED_CROSSBOW =
            ENTITIES.register("bed_crossbow",
                    () -> EntityType.Builder.<BedCrossbowEntity>of(
                                    (type, level) -> new BedCrossbowEntity(type, level), MobCategory.MISC)
                            .sized(2.4F, 1.4F)
                            .clientTrackingRange(10)
                            .updateInterval(1)
                            .build(ChineseweaponsMod.MODID + ":bed_crossbow"));

    public static final RegistryObject<EntityType<BedCrossbowBoltEntity>> BED_CROSSBOW_BOLT =            
			ENTITIES.register("bed_crossbow_bolt",
                    () -> EntityType.Builder.<BedCrossbowBoltEntity>of(
                                    (type, level) -> new BedCrossbowBoltEntity(type, level), MobCategory.MISC)
                            .sized(2.0F, 0.6F)
                            .clientTrackingRange(10)
                            .updateInterval(1)
                            .build(ChineseweaponsMod.MODID + ":bed_crossbow_bolt"));

    public static final RegistryObject<EntityType<TractionTrebuchetEntity>> TRACTION_TREBUCHET =
            ENTITIES.register("traction_trebuchet",
                    () -> EntityType.Builder.<TractionTrebuchetEntity>of(
                                    (type, level) -> new TractionTrebuchetEntity(type, level), MobCategory.MISC)
                            .sized(4.0F, 4.0F)
                            .fireImmune()
                            .clientTrackingRange(10)
                            .updateInterval(1)
                            .build(ChineseweaponsMod.MODID + ":traction_trebuchet"));

    public static final RegistryObject<EntityType<TrebuchetBombEntity>> TREBUCHET_BOMB =
            ENTITIES.register("trebuchet_bomb",
                    () -> EntityType.Builder.<TrebuchetBombEntity>of(
                                    (type, level) -> new TrebuchetBombEntity(type, level), MobCategory.MISC)
                            .sized(0.5F, 0.5F)
                            .fireImmune()
                            .clientTrackingRange(8)
                            .updateInterval(1)
                            .build(ChineseweaponsMod.MODID + ":trebuchet_bomb"));

    public static final RegistryObject<EntityType<TractionTrebuchetPartEntity>> TRACTION_TREBUCHET_PART =
            ENTITIES.register("traction_trebuchet_part",
                    () -> EntityType.Builder.<TractionTrebuchetPartEntity>of(
                                    (type, level) -> new TractionTrebuchetPartEntity(type, level), MobCategory.MISC)
                            .sized(1.0F, 1.0F)
                            .clientTrackingRange(10)
                            .updateInterval(1)
                            .build(ChineseweaponsMod.MODID + ":traction_trebuchet_part"));

    public static final RegistryObject<EntityType<BlockDisguiseEntity>> BLOCK_DISGUISE =
            ENTITIES.register("block_disguise",
                    () -> EntityType.Builder.<BlockDisguiseEntity>of(
                                    (type, level) -> new BlockDisguiseEntity(type, level), MobCategory.MISC)
                            .sized(1.0F, 1.0F)
                            .fireImmune()
                            .clientTrackingRange(8)
                            .updateInterval(1)
                            .build(ChineseweaponsMod.MODID + ":block_disguise"));

    public static void register(IEventBus eventBus) {
        ENTITIES.register(eventBus);
    }
}