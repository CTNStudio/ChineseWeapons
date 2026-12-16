package net.mirrorloong.chineseweapons;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.mirrorloong.chineseweapons.entity.TractionTrebuchetEntity;
import net.mirrorloong.chineseweapons.gui.recipe.DeferredGui;
import net.mirrorloong.chineseweapons.init.*;
import net.mirrorloong.chineseweapons.item.*;
import net.mirrorloong.chineseweapons.network.ArmorCastingTableBlockProgressPacket;
import net.mirrorloong.chineseweapons.network.BedCrossbowReleasePacket;
import net.mirrorloong.chineseweapons.network.BedCrossbowShakePacket;
import net.mirrorloong.chineseweapons.network.BedCrossbowWindPacket;
import net.mirrorloong.chineseweapons.network.ShieldActionPacket;
import net.mirrorloong.chineseweapons.network.TractionTrebuchetWindPacket;
import net.mirrorloong.chineseweapons.procedures.item.TrebuchetBombInventoryProcedure;
import net.mirrorloong.chineseweapons.recipes.DeferredRecipe;
import net.mirrorloong.chineseweapons.recipes.DyeableArmorRecipe;
import net.mirrorloong.chineseweapons.recipes.PoisonPotionIngredient;
import net.mirrorloong.chineseweapons.compat.WeaponScriptSettings;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

@Mod(ChineseweaponsMod.MODID)
public class ChineseweaponsMod {
    public static final Logger LOGGER = LogManager.getLogger(ChineseweaponsMod.class);
    public static final String MODID = "chineseweapons";

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, ChineseweaponsMod.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<DyeableArmorRecipe>> DYEABLE_ARMOR_RECIPE =
            RECIPE_SERIALIZERS.register("crafting_special_dyeablearmor",
                    () -> DyeableArmorRecipe.SERIALIZER);

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, ChineseweaponsMod.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> GUDUO =
            SOUNDS.register("guduo", () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(ChineseweaponsMod.MODID, "guduo")
            ));

    public static final DeferredHolder<SoundEvent, SoundEvent> LOAD_AMMUNITION =
            SOUNDS.register("load_ammunition", () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(ChineseweaponsMod.MODID, "load_ammunition")
            ));

    public static final DeferredRegister<IngredientType<?>> INGREDIENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.INGREDIENT_TYPES, ChineseweaponsMod.MODID);

    public static final DeferredHolder<IngredientType<?>, IngredientType<PoisonPotionIngredient>> POISON_POTION_INGREDIENT =
            INGREDIENT_TYPES.register("poison_potion", () -> {
                IngredientType<PoisonPotionIngredient> type = new IngredientType<>(
                        PoisonPotionIngredient.CODEC, PoisonPotionIngredient.STREAM_CODEC);
                PoisonPotionIngredient.TYPE = type;
                return type;
            });

    public ChineseweaponsMod(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.register(this);

        DeferredRecipe.DeferredRecipeSer.register(modEventBus);
        DeferredRecipe.DeferredRecipe.register(modEventBus);
        DeferredGui.Deferred.register(modEventBus);
        ChineseweaponsModBlocks.REGISTRY.register(modEventBus);
        ChineseweaponsModItems.REGISTRY.register(modEventBus);
        ChineseweaponsModTabs.REGISTRY.register(modEventBus);
        ChineseWeaponsModEffects.REGISTER.register(modEventBus);
        ChineseWeaponsModEnchantments.REGISTRY.register(modEventBus);
        ChineseweaponsModEntities.ENTITIES.register(modEventBus);
        SOUNDS.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);
        ChineseweaponsModBlockEntities.REGISTRY.register(modEventBus);
        ChineseWeaponsModHorseArmorMaterials.REGISTRY.register(modEventBus);
        INGREDIENT_TYPES.register(modEventBus);

        modEventBus.addListener(this::registerPayloads);
        if(FMLEnvironment.dist.isClient()){
            modEventBus.addListener(this::registerKeys);
        }
    }

    public void registerKeys(RegisterKeyMappingsEvent e) {
        e.register(ChineseweaponsModKeyHandler.ACTION_KEY);
    }

    public void registerPayloads(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");
        registrar.playBidirectional(
                GuDuoItem.SquashPacket.TYPE,
                GuDuoItem.SquashPacket.STREAM_CODEC,
                GuDuoItem.SquashPacket::handle
        );
        registrar.playBidirectional(
                ShieldActionPacket.TYPE,
                ShieldActionPacket.STREAM_CODEC,
                ShieldActionPacket::handle
        );
        registrar.playBidirectional(
                ArmorCastingTableBlockProgressPacket.TYPE,
                ArmorCastingTableBlockProgressPacket.STREAM_CODEC,
                ArmorCastingTableBlockProgressPacket::handle
        );
        registrar.playBidirectional(
                BedCrossbowReleasePacket.TYPE,
                BedCrossbowReleasePacket.STREAM_CODEC,
                BedCrossbowReleasePacket::handle
        );
        registrar.playBidirectional(
                BedCrossbowWindPacket.TYPE,
                BedCrossbowWindPacket.STREAM_CODEC,
                BedCrossbowWindPacket::handle
        );
        registrar.playBidirectional(
                BedCrossbowShakePacket.TYPE,
                BedCrossbowShakePacket.STREAM_CODEC,
                BedCrossbowShakePacket::handle
        );
        registrar.playBidirectional(
                TractionTrebuchetWindPacket.TYPE,
                TractionTrebuchetWindPacket.STREAM_CODEC,
                TractionTrebuchetWindPacket::handle
        );
    }

    private static final Random random = new Random();

    @EventBusSubscriber(modid = ChineseweaponsMod.MODID)
    public static class ForgeEvent {
        @SubscribeEvent
        public static void onPlayerTick(PlayerTickEvent.Post event) {
            if (!(event.getEntity() instanceof ServerPlayer player)) {
                return;
            }
            TrebuchetBombInventoryProcedure.tick(player);
        }

        @SubscribeEvent
        public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
            if (event.getEntity().getVehicle() != null) {
                DamageSource source = event.getSource();
                if (source.getEntity() instanceof Player player) {
                    Item item = player.getMainHandItem().getItem();
                    if(item instanceof GlaiveItem){
                        float chance = WeaponScriptSettings.getChance(item, WeaponScriptSettings.Skill.GLAIVE_DISMOUNT, 0.60F);
                        if (random.nextFloat() < chance) {
                            event.getEntity().stopRiding();
                        }
                    }
                }
            }
        }

        @SubscribeEvent
        public static void onEntityMount(EntityMountEvent event) {
            if (event.isDismounting()
                    && event.getEntityMounting() instanceof LivingEntity living
                    && event.getEntityBeingMounted() instanceof TractionTrebuchetEntity trebuchet
                    && trebuchet.isCaptive(living)
                    && !trebuchet.isCaptiveEscapeInProgress()) {
                event.setCanceled(true);
            }
        }
    }

    private static final Collection<AbstractMap.SimpleEntry<Runnable, Integer>> workQueue =
            new ConcurrentLinkedQueue<>();

    public static void queueServerWork(int tick, Runnable action) {
        if (ServerLifecycleHooks.getCurrentServer() != null) {
            workQueue.add(new AbstractMap.SimpleEntry<>(action, tick));
        }
    }

    @SubscribeEvent
    public void tick(ServerTickEvent.Post event) {
        List<AbstractMap.SimpleEntry<Runnable, Integer>> actions = new ArrayList<>();
        workQueue.forEach(work -> {
            work.setValue(work.getValue() - 1);
            if (work.getValue() == 0)
                actions.add(work);
        });
        actions.forEach(e -> e.getKey().run());
        workQueue.removeAll(actions);
    }
}