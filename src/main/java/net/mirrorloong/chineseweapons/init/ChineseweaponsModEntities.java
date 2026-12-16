package net.mirrorloong.chineseweapons.init;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.mirrorloong.chineseweapons.ChineseweaponsMod;
import net.mirrorloong.chineseweapons.entity.*;

public class ChineseweaponsModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, ChineseweaponsMod.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<SongJavelinProjectile>> SONG_JAVELIN_PROJECTILE =
            ENTITIES.register("song_javelin",
                    () -> EntityType.Builder.<SongJavelinProjectile>of(
                                    (type, level) -> new SongJavelinProjectile(type, level), MobCategory.MISC)
                            .sized(0.5F, 0.5F)
                            .clientTrackingRange(4)
                            .updateInterval(20)
                            .build("song_javelin"));

    public static final DeferredHolder<EntityType<?>, EntityType<SongStandingShieldEntity>> STANDING_SHIELD =
            ENTITIES.register("standing_shield",
                    () -> EntityType.Builder.<SongStandingShieldEntity>of(
                                    (type, level) -> new SongStandingShieldEntity(type, level), MobCategory.MISC)
                            .sized(0.8f, 2.8f)
                            .fireImmune()
                            .build(String.valueOf(ResourceLocation.fromNamespaceAndPath(
                                    ChineseweaponsMod.MODID, "standing_shield"))));

    public static final DeferredHolder<EntityType<?>, EntityType<BedCrossbowEntity>> BED_CROSSBOW =
            ENTITIES.register("bed_crossbow",
                    () -> EntityType.Builder.<BedCrossbowEntity>of(
                                    (type, level) -> new BedCrossbowEntity(type, level), MobCategory.MISC)
                            .sized(2.4F, 1.4F)
                            .clientTrackingRange(10)
                            .updateInterval(1)
                            .build(ChineseweaponsMod.MODID + ":bed_crossbow"));

    public static final DeferredHolder<EntityType<?>, EntityType<BedCrossbowBoltEntity>> BED_CROSSBOW_BOLT =
            ENTITIES.register("bed_crossbow_bolt",
                    () -> EntityType.Builder.<BedCrossbowBoltEntity>of(
                                    (type, level) -> new BedCrossbowBoltEntity(type, level), MobCategory.MISC)
                            .sized(2.0F, 0.6F)
                            .clientTrackingRange(10)
                            .updateInterval(1)
                            .build(ChineseweaponsMod.MODID + ":bed_crossbow_bolt"));

    public static final DeferredHolder<EntityType<?>, EntityType<TractionTrebuchetEntity>> TRACTION_TREBUCHET =
            ENTITIES.register("traction_trebuchet",
                    () -> EntityType.Builder.<TractionTrebuchetEntity>of(
                                    (type, level) -> new TractionTrebuchetEntity(type, level), MobCategory.MISC)
                            .build(ChineseweaponsMod.MODID + ":traction_trebuchet"));

    public static final DeferredHolder<EntityType<?>, EntityType<TrebuchetBombEntity>> TREBUCHET_BOMB =
            ENTITIES.register("trebuchet_bomb",
                    () -> EntityType.Builder.<TrebuchetBombEntity>of(
                                    (type, level) -> new TrebuchetBombEntity(type, level), MobCategory.MISC)
                            .build(ChineseweaponsMod.MODID + ":trebuchet_bomb"));

    public static final DeferredHolder<EntityType<?>, EntityType<TractionTrebuchetPartEntity>> TRACTION_TREBUCHET_PART =
            ENTITIES.register("traction_trebuchet_part",
                    () -> EntityType.Builder.<TractionTrebuchetPartEntity>of(
                                    (type, level) -> new TractionTrebuchetPartEntity(type, level), MobCategory.MISC)
                            .build(ChineseweaponsMod.MODID + ":traction_trebuchet_part"));

    public static final DeferredHolder<EntityType<?>, EntityType<BlockDisguiseEntity>> BLOCK_DISGUISE =
            ENTITIES.register("block_disguise",
                    () -> EntityType.Builder.<BlockDisguiseEntity>of(
                                    (type, level) -> new BlockDisguiseEntity(type, level), MobCategory.MISC)
                            .build(ChineseweaponsMod.MODID + ":block_disguise"));

    public static void register(IEventBus eventBus) {
        ENTITIES.register(eventBus);
    }
}
