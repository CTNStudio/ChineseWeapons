package net.mirrorloong.chineseweapons;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.server.level.ServerPlayer;
import net.mirrorloong.chineseweapons.procedures.item.TrebuchetBombInventoryProcedure;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraft.world.entity.LivingEntity;
import net.mirrorloong.chineseweapons.entity.TractionTrebuchetEntity;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.mirrorloong.chineseweapons.gui.recipe.DeferredGui;
import net.mirrorloong.chineseweapons.init.*;
import net.mirrorloong.chineseweapons.item.*;
import net.mirrorloong.chineseweapons.network.*;
import net.mirrorloong.chineseweapons.procedures.SectionBanner;
import net.mirrorloong.chineseweapons.recipes.DeferredRecipe;
import net.mirrorloong.chineseweapons.recipes.DyeableArmorRecipe;
import net.mirrorloong.chineseweapons.recipes.PoisonPotionIngredient;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.mirrorloong.chineseweapons.compat.WeaponScriptSettings;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.util.thread.SidedThreadGroups;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.FriendlyByteBuf;

import java.util.*;
import java.util.function.Supplier;
import java.util.function.Function;
import java.util.function.BiConsumer;
import java.util.concurrent.ConcurrentLinkedQueue;

@Mod(ChineseweaponsMod.MODID)
public class ChineseweaponsMod {
	public static final Logger LOGGER = LogManager.getLogger(ChineseweaponsMod.class);
	public static final String MODID = "chineseweapons";

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, ChineseweaponsMod.MODID);

    public static final RegistryObject<RecipeSerializer<DyeableArmorRecipe>> DYEABLE_ARMOR_RECIPE =
            RECIPE_SERIALIZERS.register("crafting_special_dyeablearmor",
                    () -> DyeableArmorRecipe.SERIALIZER);

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ChineseweaponsMod.MODID);

    public static final RegistryObject<SoundEvent> GUDUO =
            SOUNDS.register("guduo", () -> SoundEvent.createVariableRangeEvent(
                    new ResourceLocation(ChineseweaponsMod.MODID, "guduo")
            ));

    public static final RegistryObject<SoundEvent> LOAD_AMMUNITION =
            SOUNDS.register("load_ammunition", () -> SoundEvent.createVariableRangeEvent(
                    new ResourceLocation(ChineseweaponsMod.MODID, "load_ammunition")
            ));

    //握手
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MODID, "main"), () -> "1", "1"::equals, "1"::equals);

    public ChineseweaponsMod(FMLJavaModLoadingContext context) {
        IEventBus bus = context.getModEventBus();

        MinecraftForge.EVENT_BUS.register(this);
        DeferredRecipe.DeferredRecipeSer.register(bus);
        DeferredRecipe.DeferredRecipe.register(bus);
        CraftingHelper.register(PoisonPotionIngredient.ID,
                PoisonPotionIngredient.Serializer.INSTANCE);
        DeferredGui.Deferred.register(bus);
        ChineseweaponsModBlocks.REGISTRY.register(bus);
        ChineseweaponsModItems.REGISTRY.register(bus);
        ChineseweaponsModTabs.REGISTRY.register(bus);
        ChineseWeaponsModEffects.REGISTER.register(bus);
        ChineseWeaponsModEnchantments.REGISTRY.register(bus);
        ChineseweaponsModEntities.ENTITIES.register(bus);
        ChineseweaponsMod.SOUNDS.register(bus);
        RECIPE_SERIALIZERS.register(bus);
        ChineseweaponsModBlockEntities.REGISTRY.register(bus);
        bus.addListener(ChineseweaponsMod::network);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            bus.addListener(ChineseweaponsMod::registerKeys);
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

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent e) {
        e.register(ChineseweaponsModKeyHandler.ACTION_KEY);
    }

    @SubscribeEvent
    public static void network(FMLCommonSetupEvent event) {
        ChineseweaponsMod.CHANNEL.registerMessage(
                0,
                GuDuoItem.SquashPacket.class,
                GuDuoItem.SquashPacket::encode,
                GuDuoItem.SquashPacket::decode,
                GuDuoItem.SquashPacket::handle);
        ChineseweaponsMod.CHANNEL.registerMessage(
                1,
                ShieldActionPacket.class,
                ShieldActionPacket::encode,
                ShieldActionPacket::new,
                ShieldActionPacket::handle);
        ChineseweaponsMod.CHANNEL.registerMessage(
                2,
                ArmorCastingTableBlockProgressPacket.class,
                ArmorCastingTableBlockProgressPacket::encode,
                ArmorCastingTableBlockProgressPacket::decode,
                ArmorCastingTableBlockProgressPacket::handle);
        ChineseweaponsMod.CHANNEL.registerMessage(
                3,
                BedCrossbowReleasePacket.class,
                BedCrossbowReleasePacket::encode,
                BedCrossbowReleasePacket::new,
                BedCrossbowReleasePacket::handle);
        ChineseweaponsMod.CHANNEL.registerMessage(
                4,
                BedCrossbowWindPacket.class,
                BedCrossbowWindPacket::encode,
                BedCrossbowWindPacket::new,
                BedCrossbowWindPacket::handle);
        ChineseweaponsMod.CHANNEL.registerMessage(
                5,
                BedCrossbowShakePacket.class,
                BedCrossbowShakePacket::encode,
                BedCrossbowShakePacket::new,
                BedCrossbowShakePacket::handle);
        ChineseweaponsMod.CHANNEL.registerMessage(
                6,
                TractionTrebuchetWindPacket.class,
                TractionTrebuchetWindPacket::encode,
                TractionTrebuchetWindPacket::new,
                TractionTrebuchetWindPacket::handle);
    }

	private static final Random random = new Random();
	@Mod.EventBusSubscriber(modid = ChineseweaponsMod.MODID,bus= Mod.EventBusSubscriber.Bus.FORGE)
	public static class ForgeEvent{
		@SubscribeEvent
		public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
			if (event.phase != TickEvent.Phase.END
					|| !(event.player instanceof ServerPlayer player)) {
				return;
			}
			TrebuchetBombInventoryProcedure.tick(player);
		}

		@SubscribeEvent
		public static void onLivingHurt(LivingHurtEvent event){
			if( event.getEntity().getVehicle() !=null){
				DamageSource source = event.getSource();
				if(source.getEntity() instanceof Player player){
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
	}
	private static final String PROTOCOL_VERSION = "1";
	public static final SimpleChannel PACKET_HANDLER = NetworkRegistry.newSimpleChannel(new ResourceLocation(MODID, MODID), () -> PROTOCOL_VERSION, PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals);
	private static int messageID = 0;

	public static <T> void addNetworkMessage(Class<T> messageType, BiConsumer<T, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, T> decoder, BiConsumer<T, Supplier<NetworkEvent.Context>> messageConsumer) {
		PACKET_HANDLER.registerMessage(messageID, messageType, encoder, decoder, messageConsumer);
		messageID++;
	}
	private static final Collection<AbstractMap.SimpleEntry<Runnable, Integer>> workQueue = new ConcurrentLinkedQueue<>();

	public static void queueServerWork(int tick, Runnable action) {
		if (Thread.currentThread().getThreadGroup() == SidedThreadGroups.SERVER)
			workQueue.add(new AbstractMap.SimpleEntry<>(action, tick));
	}

	@SubscribeEvent
	public void tick(TickEvent.ServerTickEvent event) {
		if (event.phase == TickEvent.Phase.END) {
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
}
