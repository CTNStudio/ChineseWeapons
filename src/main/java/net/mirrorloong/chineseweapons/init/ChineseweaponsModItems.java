package net.mirrorloong.chineseweapons.init;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.mirrorloong.chineseweapons.item.*;
import net.mirrorloong.chineseweapons.ChineseweaponsMod;

import net.minecraft.core.registries.BuiltInRegistries;
import net.mirrorloong.chineseweapons.compat.registry.RegistryObject;
import net.mirrorloong.chineseweapons.compat.registry.DeferredRegister;

import net.minecraft.world.level.block.Block;

public class ChineseweaponsModItems {
	//old api DeferredRegister.create(ForgeRegistries.ITEMS, MODID) -> new api DeferredRegister.create(BuiltInRegistries.ITEM, MODID)
	public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(BuiltInRegistries.ITEM, ChineseweaponsMod.MODID);
	public static final RegistryObject<Item> GOLDENMOUNTAINCHARACTERARMOR_HELMET = REGISTRY.register("golden_mountain_character_armor_helmet", GoldenmountaincharacterarmorItem.Helmet::new);
	public static final RegistryObject<Item> GOLDENMOUNTAINCHARACTERARMOR_CHESTPLATE = REGISTRY.register("golden_mountain_character_armor_chestplate", GoldenmountaincharacterarmorItem.Chestplate::new);
	public static final RegistryObject<Item> GOLDENMOUNTAINCHARACTERARMOR_LEGGINGS = REGISTRY.register("golden_mountain_character_armor_leggings", GoldenmountaincharacterarmorItem.Leggings::new);
	public static final RegistryObject<Item> GOLDENMOUNTAINCHARACTERARMOR_BOOTS = REGISTRY.register("golden_mountain_character_armor_boots", GoldenmountaincharacterarmorItem.Boots::new);
	public static final RegistryObject<Item> NETHERITEMOUNTAINCHARACTERARMOR_HELMET = REGISTRY.register("netherite_mountain_character_armor_helmet", NetheritemountaincharacterarmorItem.Helmet::new);
	public static final RegistryObject<Item> NETHERITEMOUNTAINCHARACTERARMOR_CHESTPLATE = REGISTRY.register("netherite_mountain_character_armor_chestplate", NetheritemountaincharacterarmorItem.Chestplate::new);
	public static final RegistryObject<Item> NETHERITEMOUNTAINCHARACTERARMOR_LEGGINGS = REGISTRY.register("netherite_mountain_character_armor_leggings", NetheritemountaincharacterarmorItem.Leggings::new);
	public static final RegistryObject<Item> NETHERITEMOUNTAINCHARACTERARMOR_BOOTS = REGISTRY.register("netherite_mountain_character_armor_boots", NetheritemountaincharacterarmorItem.Boots::new);
	public static final RegistryObject<Item> DIAMONDMOUNTAINCHARACTERARMOR_HELMET = REGISTRY.register("diamond_mountain_character_armor_helmet", DiamondmountaincharacterarmorItem.Helmet::new);
	public static final RegistryObject<Item> DIAMONDMOUNTAINCHARACTERARMOR_CHESTPLATE = REGISTRY.register("diamond_mountain_character_armor_chestplate", DiamondmountaincharacterarmorItem.Chestplate::new);
	public static final RegistryObject<Item> DIAMONDMOUNTAINCHARACTERARMOR_LEGGINGS = REGISTRY.register("diamond_mountain_character_armor_leggings", DiamondmountaincharacterarmorItem.Leggings::new);
	public static final RegistryObject<Item> DIAMONDMOUNTAINCHARACTERARMOR_BOOTS = REGISTRY.register("diamond_mountain_character_armor_boots", DiamondmountaincharacterarmorItem.Boots::new);
	public static final RegistryObject<Item> IRONMOUNTAINCHARACTERARMOR_HELMET = REGISTRY.register("iron_mountain_character_armor_helmet", IronmountaincharacterarmorItem.Helmet::new);
	public static final RegistryObject<Item> IRONMOUNTAINCHARACTERARMOR_CHESTPLATE = REGISTRY.register("iron_mountain_character_armor_chestplate", IronmountaincharacterarmorItem.Chestplate::new);
	public static final RegistryObject<Item> IRONMOUNTAINCHARACTERARMOR_LEGGINGS = REGISTRY.register("iron_mountain_character_armor_leggings", IronmountaincharacterarmorItem.Leggings::new);
	public static final RegistryObject<Item> IRONMOUNTAINCHARACTERARMOR_BOOTS = REGISTRY.register("iron_mountain_character_armor_boots", IronmountaincharacterarmorItem.Boots::new);
	public static final RegistryObject<Item> DIAMONDEARLYTANGDYNASTYMINGGUANGARMOR_HELMET = REGISTRY.register("diamond_early_tang_dynasty_ming_guang_armor_helmet", DiamondearlytangdynastymingguangarmorItem.Helmet::new);
	public static final RegistryObject<Item> DIAMONDEARLYTANGDYNASTYMINGGUANGARMOR_CHESTPLATE = REGISTRY.register("diamond_early_tang_dynasty_ming_guang_armor_chestplate", DiamondearlytangdynastymingguangarmorItem.Chestplate::new);
	public static final RegistryObject<Item> DIAMONDEARLYTANGDYNASTYMINGGUANGARMOR_LEGGINGS = REGISTRY.register("diamond_early_tang_dynasty_ming_guang_armor_leggings", DiamondearlytangdynastymingguangarmorItem.Leggings::new);
	public static final RegistryObject<Item> DIAMONDEARLYTANGDYNASTYMINGGUANGARMOR_BOOTS = REGISTRY.register("diamond_early_tang_dynasty_ming_guang_armor_boots", DiamondearlytangdynastymingguangarmorItem.Boots::new);
	public static final RegistryObject<Item> NETHERITEEARLYTANGDYNASTYMINGGUANGARMOR_HELMET = REGISTRY.register("netherite_early_tang_dynasty_ming_guang_armor_helmet", NetheriteearlytangdynastymingguangarmorItem.Helmet::new);
	public static final RegistryObject<Item> NETHERITEEARLYTANGDYNASTYMINGGUANGARMOR_CHESTPLATE = REGISTRY.register("netherite_early_tang_dynasty_ming_guang_armor_chestplate", NetheriteearlytangdynastymingguangarmorItem.Chestplate::new);
	public static final RegistryObject<Item> NETHERITEEARLYTANGDYNASTYMINGGUANGARMOR_LEGGINGS = REGISTRY.register("netherite_early_tang_dynasty_ming_guang_armor_leggings", NetheriteearlytangdynastymingguangarmorItem.Leggings::new);
	public static final RegistryObject<Item> NETHERITEEARLYTANGDYNASTYMINGGUANGARMOR_BOOTS = REGISTRY.register("netherite_early_tang_dynasty_ming_guang_armor_boots", NetheriteearlytangdynastymingguangarmorItem.Boots::new);
	public static final RegistryObject<Item> IRONEARLYTANGDYNASTYMINGGUANGARMOR_HELMET = REGISTRY.register("iron_early_tang_dynasty_ming_guang_armor_helmet", IronearlytangdynastymingguangarmorItem.Helmet::new);
	public static final RegistryObject<Item> IRONEARLYTANGDYNASTYMINGGUANGARMOR_CHESTPLATE = REGISTRY.register("iron_early_tang_dynasty_ming_guang_armor_chestplate", IronearlytangdynastymingguangarmorItem.Chestplate::new);
	public static final RegistryObject<Item> IRONEARLYTANGDYNASTYMINGGUANGARMOR_LEGGINGS = REGISTRY.register("iron_early_tang_dynasty_ming_guang_armor_leggings", IronearlytangdynastymingguangarmorItem.Leggings::new);
	public static final RegistryObject<Item> IRONEARLYTANGDYNASTYMINGGUANGARMOR_BOOTS = REGISTRY.register("iron_early_tang_dynasty_ming_guang_armor_boots", IronearlytangdynastymingguangarmorItem.Boots::new);
	public static final RegistryObject<Item> GOLDENEARLYTANGDYNASTYMINGGUANGARMOR_HELMET = REGISTRY.register("golden_early_tang_dynasty_ming_guang_armor_helmet", GoldenearlytangdynastymingguangarmorItem.Helmet::new);
	public static final RegistryObject<Item> GOLDENEARLYTANGDYNASTYMINGGUANGARMOR_CHESTPLATE = REGISTRY.register("golden_early_tang_dynasty_ming_guang_armor_chestplate", GoldenearlytangdynastymingguangarmorItem.Chestplate::new);
	public static final RegistryObject<Item> GOLDENEARLYTANGDYNASTYMINGGUANGARMOR_LEGGINGS = REGISTRY.register("golden_early_tang_dynasty_ming_guang_armor_leggings", GoldenearlytangdynastymingguangarmorItem.Leggings::new);
	public static final RegistryObject<Item> GOLDENEARLYTANGDYNASTYMINGGUANGARMOR_BOOTS = REGISTRY.register("golden_early_tang_dynasty_ming_guang_armor_boots", GoldenearlytangdynastymingguangarmorItem.Boots::new);
    public static final RegistryObject<Item> IRONFOOTMENARMOR_HELMET = REGISTRY.register("iron_footmen_armor_helmet", IronfootmenarmorItem.Helmet::new);
    public static final RegistryObject<Item> IRONFOOTMENARMOR_CHESTPLATE = REGISTRY.register("iron_footmen_armor_chestplate", IronfootmenarmorItem.Chestplate::new);
    public static final RegistryObject<Item> IRONFOOTMENARMOR_LEGGINGS = REGISTRY.register("iron_footmen_armor_leggings", IronfootmenarmorItem.Leggings::new);
    public static final RegistryObject<Item> IRONFOOTMENARMOR_BOOTS = REGISTRY.register("iron_footmen_armor_boots", IronfootmenarmorItem.Boots::new);
    public static final RegistryObject<Item> GOLDENFOOTMENARMOR_HELMET = REGISTRY.register("golden_footmen_armor_helmet", GoldenfootmenarmorItem.Helmet::new);
    public static final RegistryObject<Item> GOLDENFOOTMENARMOR_CHESTPLATE = REGISTRY.register("golden_footmen_armor_chestplate", GoldenfootmenarmorItem.Chestplate::new);
    public static final RegistryObject<Item> GOLDENFOOTMENARMOR_LEGGINGS = REGISTRY.register("golden_footmen_armor_leggings", GoldenfootmenarmorItem.Leggings::new);
    public static final RegistryObject<Item> GOLDENFOOTMENARMOR_BOOTS = REGISTRY.register("golden_footmen_armor_boots", GoldenfootmenarmorItem.Boots::new);
    public static final RegistryObject<Item> DIAMONDFOOTMENARMOR_HELMET = REGISTRY.register("diamond_footmen_armor_helmet", DiamondfootmenarmorItem.Helmet::new);
    public static final RegistryObject<Item> DIAMONDFOOTMENARMOR_CHESTPLATE = REGISTRY.register("diamond_footmen_armor_chestplate", DiamondfootmenarmorItem.Chestplate::new);
    public static final RegistryObject<Item> DIAMONDFOOTMENARMOR_LEGGINGS = REGISTRY.register("diamond_footmen_armor_leggings", DiamondfootmenarmorItem.Leggings::new);
    public static final RegistryObject<Item> DIAMONDFOOTMENARMOR_BOOTS = REGISTRY.register("diamond_footmen_armor_boots", DiamondfootmenarmorItem.Boots::new);
    public static final RegistryObject<Item> NETHERITEFOOTMENARMOR_HELMET = REGISTRY.register("netherite_footmen_armor_helmet", NetheritefootmenarmorItem.Helmet::new);
    public static final RegistryObject<Item> NETHERITEFOOTMENARMOR_CHESTPLATE = REGISTRY.register("netherite_footmen_armor_chestplate", NetheritefootmenarmorItem.Chestplate::new);
    public static final RegistryObject<Item> NETHERITEFOOTMENARMOR_LEGGINGS = REGISTRY.register("netherite_footmen_armor_leggings", NetheritefootmenarmorItem.Leggings::new);
    public static final RegistryObject<Item> NETHERITEFOOTMENARMOR_BOOTS = REGISTRY.register("netherite_footmen_armor_boots", NetheritefootmenarmorItem.Boots::new);
	public static final RegistryObject<Item> GOLDENBLACKCHUIARMOR_HELMET = REGISTRY.register("golden_black_chui_armor_helmet", GoldenblackchuiarmorItem.Helmet::new);
	public static final RegistryObject<Item> GOLDENBLACKCHUIARMOR_CHESTPLATE = REGISTRY.register("golden_black_chui_armor_chestplate", GoldenblackchuiarmorItem.Chestplate::new);
	public static final RegistryObject<Item> GOLDENBLACKCHUIARMOR_LEGGINGS = REGISTRY.register("golden_black_chui_armor_leggings", GoldenblackchuiarmorItem.Leggings::new);
	public static final RegistryObject<Item> GOLDENBLACKCHUIARMOR_BOOTS = REGISTRY.register("golden_black_chui_armor_boots", GoldenblackchuiarmorItem.Boots::new);
	public static final RegistryObject<Item> DIAMONDBLACKCHUIARMOR_HELMET = REGISTRY.register("diamond_black_chui_armor_helmet", DiamondblackchuiarmorItem.Helmet::new);
	public static final RegistryObject<Item> DIAMONDBLACKCHUIARMOR_CHESTPLATE = REGISTRY.register("diamond_black_chui_armor_chestplate", DiamondblackchuiarmorItem.Chestplate::new);
	public static final RegistryObject<Item> DIAMONDBLACKCHUIARMOR_LEGGINGS = REGISTRY.register("diamond_black_chui_armor_leggings", DiamondblackchuiarmorItem.Leggings::new);
	public static final RegistryObject<Item> DIAMONDBLACKCHUIARMOR_BOOTS = REGISTRY.register("diamond_black_chui_armor_boots", DiamondblackchuiarmorItem.Boots::new);
	public static final RegistryObject<Item> NETHERITEBLACKCHUIARMOR_HELMET = REGISTRY.register("netherite_black_chui_armor_helmet", NetheriteblackchuiarmorItem.Helmet::new);
	public static final RegistryObject<Item> NETHERITEBLACKCHUIARMOR_CHESTPLATE = REGISTRY.register("netherite_black_chui_armor_chestplate", NetheriteblackchuiarmorItem.Chestplate::new);
	public static final RegistryObject<Item> NETHERITEBLACKCHUIARMOR_LEGGINGS = REGISTRY.register("netherite_black_chui_armor_leggings", NetheriteblackchuiarmorItem.Leggings::new);
	public static final RegistryObject<Item> NETHERITEBLACKCHUIARMOR_BOOTS = REGISTRY.register("netherite_black_chui_armor_boots", NetheriteblackchuiarmorItem.Boots::new);
	public static final RegistryObject<Item> IRONBLACKCHUIARMOR_HELMET = REGISTRY.register("iron_black_chui_armor_helmet", IronblackchuiarmorItem.Helmet::new);
	public static final RegistryObject<Item> IRONBLACKCHUIARMOR_CHESTPLATE = REGISTRY.register("iron_black_chui_armor_chestplate", IronblackchuiarmorItem.Chestplate::new);
	public static final RegistryObject<Item> IRONBLACKCHUIARMOR_LEGGINGS = REGISTRY.register("iron_black_chui_armor_leggings", IronblackchuiarmorItem.Leggings::new);
	public static final RegistryObject<Item> IRONBLACKCHUIARMOR_BOOTS = REGISTRY.register("iron_black_chui_armor_boots", IronblackchuiarmorItem.Boots::new);
	public static final RegistryObject<Item> GOLDENMIDDLETANGDYNASTYMINGGUANGARMOR_HELMET = REGISTRY.register("golden_middle_tang_dynasty_ming_guang_armor_helmet", GoldenmiddletangdynastymingguangarmorItem.Helmet::new);
	public static final RegistryObject<Item> GOLDENMIDDLETANGDYNASTYMINGGUANGARMOR_CHESTPLATE = REGISTRY.register("golden_middle_tang_dynasty_ming_guang_armor_chestplate", GoldenmiddletangdynastymingguangarmorItem.Chestplate::new);
	public static final RegistryObject<Item> GOLDENMIDDLETANGDYNASTYMINGGUANGARMOR_LEGGINGS = REGISTRY.register("golden_middle_tang_dynasty_ming_guang_armor_leggings", GoldenmiddletangdynastymingguangarmorItem.Leggings::new);
	public static final RegistryObject<Item> GOLDENMIDDLETANGDYNASTYMINGGUANGARMOR_BOOTS = REGISTRY.register("golden_middle_tang_dynasty_ming_guang_armor_boots", GoldenmiddletangdynastymingguangarmorItem.Boots::new);
	public static final RegistryObject<Item> IRONMIDDLETANGDYNASTYMINGGUANGARMOR_HELMET = REGISTRY.register("iron_middle_tang_dynasty_ming_guang_armor_helmet", IronmiddletangdynastymingguangarmorItem.Helmet::new);
	public static final RegistryObject<Item> IRONMIDDLETANGDYNASTYMINGGUANGARMOR_CHESTPLATE = REGISTRY.register("iron_middle_tang_dynasty_ming_guang_armor_chestplate", IronmiddletangdynastymingguangarmorItem.Chestplate::new);
	public static final RegistryObject<Item> IRONMIDDLETANGDYNASTYMINGGUANGARMOR_LEGGINGS = REGISTRY.register("iron_middle_tang_dynasty_ming_guang_armor_leggings", IronmiddletangdynastymingguangarmorItem.Leggings::new);
	public static final RegistryObject<Item> IRONMIDDLETANGDYNASTYMINGGUANGARMOR_BOOTS = REGISTRY.register("iron_middle_tang_dynasty_ming_guang_armor_boots", IronmiddletangdynastymingguangarmorItem.Boots::new);
	public static final RegistryObject<Item> NETHERITEMIDDLETANGDYNASTYMINGGUANGARMOR_HELMET = REGISTRY.register("netherite_middle_tang_dynasty_ming_guang_armor_helmet", NetheritemiddletangdynastymingguangarmorItem.Helmet::new);
	public static final RegistryObject<Item> NETHERITEMIDDLETANGDYNASTYMINGGUANGARMOR_CHESTPLATE = REGISTRY.register("netherite_middle_tang_dynasty_ming_guang_armor_chestplate", NetheritemiddletangdynastymingguangarmorItem.Chestplate::new);
	public static final RegistryObject<Item> NETHERITEMIDDLETANGDYNASTYMINGGUANGARMOR_LEGGINGS = REGISTRY.register("netherite_middle_tang_dynasty_ming_guang_armor_leggings", NetheritemiddletangdynastymingguangarmorItem.Leggings::new);
	public static final RegistryObject<Item> NETHERITEMIDDLETANGDYNASTYMINGGUANGARMOR_BOOTS = REGISTRY.register("netherite_middle_tang_dynasty_ming_guang_armor_boots", NetheritemiddletangdynastymingguangarmorItem.Boots::new);
	public static final RegistryObject<Item> DIAMONDMIDDLETANGDYNASTYMINGGUANGARMOR_HELMET = REGISTRY.register("diamond_middle_tang_dynasty_ming_guang_armor_helmet", DiamondmiddletangdynastymingguangarmorItem.Helmet::new);
	public static final RegistryObject<Item> DIAMONDMIDDLETANGDYNASTYMINGGUANGARMOR_CHESTPLATE = REGISTRY.register("diamond_middle_tang_dynasty_ming_guang_armor_chestplate", DiamondmiddletangdynastymingguangarmorItem.Chestplate::new);
	public static final RegistryObject<Item> DIAMONDMIDDLETANGDYNASTYMINGGUANGARMOR_LEGGINGS = REGISTRY.register("diamond_middle_tang_dynasty_ming_guang_armor_leggings", DiamondmiddletangdynastymingguangarmorItem.Leggings::new);
	public static final RegistryObject<Item> DIAMONDMIDDLETANGDYNASTYMINGGUANGARMOR_BOOTS = REGISTRY.register("diamond_middle_tang_dynasty_ming_guang_armor_boots", DiamondmiddletangdynastymingguangarmorItem.Boots::new);
	public static final RegistryObject<Item> TANGDYNASTYINFANTRYARMOR_HELMET = REGISTRY.register("tang_dynasty_infantry_armor_helmet", TangdynastyinfantryarmorItem.Helmet::new);
	public static final RegistryObject<Item> TANGDYNASTYINFANTRYARMOR_CHESTPLATE = REGISTRY.register("tang_dynasty_infantry_armor_chestplate", TangdynastyinfantryarmorItem.Chestplate::new);
	public static final RegistryObject<Item> TANGDYNASTYINFANTRYARMOR_LEGGINGS = REGISTRY.register("tang_dynasty_infantry_armor_leggings", TangdynastyinfantryarmorItem.Leggings::new);
	public static final RegistryObject<Item> TANGDYNASTYINFANTRYARMOR_BOOTS = REGISTRY.register("tang_dynasty_infantry_armor_boots", TangdynastyinfantryarmorItem.Boots::new);
	public static final RegistryObject<Item> IRONFINE_SCALE_ARMOR_HELMET = REGISTRY.register("iron_fine_scale_armor_helmet", () -> new FinescalearmorItem(FinescalearmorItem.MaterialVariant.IRON, ArmorItem.Type.HELMET));
	public static final RegistryObject<Item> IRONFINE_SCALE_ARMOR_CHESTPLATE = REGISTRY.register("iron_fine_scale_armor_chestplate", () -> new FinescalearmorItem(FinescalearmorItem.MaterialVariant.IRON, ArmorItem.Type.CHESTPLATE));
	public static final RegistryObject<Item> IRONFINE_SCALE_ARMOR_LEGGINGS = REGISTRY.register("iron_fine_scale_armor_leggings", () -> new FinescalearmorItem(FinescalearmorItem.MaterialVariant.IRON, ArmorItem.Type.LEGGINGS));
	public static final RegistryObject<Item> IRONFINE_SCALE_ARMOR_BOOTS = REGISTRY.register("iron_fine_scale_armor_boots", () -> new FinescalearmorItem(FinescalearmorItem.MaterialVariant.IRON, ArmorItem.Type.BOOTS));
	public static final RegistryObject<Item> GOLDENFINE_SCALE_ARMOR_HELMET = REGISTRY.register("golden_fine_scale_armor_helmet", () -> new FinescalearmorItem(FinescalearmorItem.MaterialVariant.GOLDEN, ArmorItem.Type.HELMET));
	public static final RegistryObject<Item> GOLDENFINE_SCALE_ARMOR_CHESTPLATE = REGISTRY.register("golden_fine_scale_armor_chestplate", () -> new FinescalearmorItem(FinescalearmorItem.MaterialVariant.GOLDEN, ArmorItem.Type.CHESTPLATE));
	public static final RegistryObject<Item> GOLDENFINE_SCALE_ARMOR_LEGGINGS = REGISTRY.register("golden_fine_scale_armor_leggings", () -> new FinescalearmorItem(FinescalearmorItem.MaterialVariant.GOLDEN, ArmorItem.Type.LEGGINGS));
	public static final RegistryObject<Item> GOLDENFINE_SCALE_ARMOR_BOOTS = REGISTRY.register("golden_fine_scale_armor_boots", () -> new FinescalearmorItem(FinescalearmorItem.MaterialVariant.GOLDEN, ArmorItem.Type.BOOTS));
	public static final RegistryObject<Item> DIAMONDFINE_SCALE_ARMOR_HELMET = REGISTRY.register("diamond_fine_scale_armor_helmet", () -> new FinescalearmorItem(FinescalearmorItem.MaterialVariant.DIAMOND, ArmorItem.Type.HELMET));
	public static final RegistryObject<Item> DIAMONDFINE_SCALE_ARMOR_CHESTPLATE = REGISTRY.register("diamond_fine_scale_armor_chestplate", () -> new FinescalearmorItem(FinescalearmorItem.MaterialVariant.DIAMOND, ArmorItem.Type.CHESTPLATE));
	public static final RegistryObject<Item> DIAMONDFINE_SCALE_ARMOR_LEGGINGS = REGISTRY.register("diamond_fine_scale_armor_leggings", () -> new FinescalearmorItem(FinescalearmorItem.MaterialVariant.DIAMOND, ArmorItem.Type.LEGGINGS));
	public static final RegistryObject<Item> DIAMONDFINE_SCALE_ARMOR_BOOTS = REGISTRY.register("diamond_fine_scale_armor_boots", () -> new FinescalearmorItem(FinescalearmorItem.MaterialVariant.DIAMOND, ArmorItem.Type.BOOTS));
	public static final RegistryObject<Item> NETHERITEFINE_SCALE_ARMOR_HELMET = REGISTRY.register("netherite_fine_scale_armor_helmet", () -> new FinescalearmorItem(FinescalearmorItem.MaterialVariant.NETHERITE, ArmorItem.Type.HELMET));
	public static final RegistryObject<Item> NETHERITEFINE_SCALE_ARMOR_CHESTPLATE = REGISTRY.register("netherite_fine_scale_armor_chestplate", () -> new FinescalearmorItem(FinescalearmorItem.MaterialVariant.NETHERITE, ArmorItem.Type.CHESTPLATE));
	public static final RegistryObject<Item> NETHERITEFINE_SCALE_ARMOR_LEGGINGS = REGISTRY.register("netherite_fine_scale_armor_leggings", () -> new FinescalearmorItem(FinescalearmorItem.MaterialVariant.NETHERITE, ArmorItem.Type.LEGGINGS));
	public static final RegistryObject<Item> NETHERITEFINE_SCALE_ARMOR_BOOTS = REGISTRY.register("netherite_fine_scale_armor_boots", () -> new FinescalearmorItem(FinescalearmorItem.MaterialVariant.NETHERITE, ArmorItem.Type.BOOTS));

    public static final RegistryObject<Item> GOLDEN_DAGGER_AXE = REGISTRY.register("golden_dagger_axe", () -> new DaggerAxeItem(Tiers.GOLD, 7, 1.5F, false));
    public static final RegistryObject<Item> DIAMOND_DAGGER_AXE = REGISTRY.register("diamond_dagger_axe", () -> new DaggerAxeItem(Tiers.DIAMOND, 10, 1.9F, false));
    public static final RegistryObject<Item> IRON_DAGGER_AXE = REGISTRY.register("iron_dagger_axe", () -> new DaggerAxeItem(Tiers.IRON, 9, 1.5F, false));
    public static final RegistryObject<Item> WOODEN_DAGGER_AXE = REGISTRY.register("wooden_dagger_axe", () -> new DaggerAxeItem(Tiers.WOOD, 7, 1.9F, false));
    public static final RegistryObject<Item> NETHERITE_DAGGER_AXE = REGISTRY.register("netherite_dagger_axe", () -> new DaggerAxeItem(Tiers.NETHERITE, 11, 1.9F, true));
    public static final RegistryObject<Item> STONE_DAGGER_AXE = REGISTRY.register("stone_dagger_axe", () -> new DaggerAxeItem(Tiers.STONE, 8, 1.5F, false));

    public static final RegistryObject<Item> DIAMOND_GLAIVE = REGISTRY.register("diamond_glaive", () -> new GlaiveItem(Tiers.DIAMOND, 10, 1.2F, false));
    public static final RegistryObject<Item> GOLDEN_GLAIVE = REGISTRY.register("golden_glaive", () -> new GlaiveItem(Tiers.GOLD, 7, 1.8F, false));
    public static final RegistryObject<Item> NETHERITE_GLAIVE = REGISTRY.register("netherite_glaive", () -> new GlaiveItem(Tiers.NETHERITE, 11, 1.0F, true));
    public static final RegistryObject<Item> IRON_GLAIVE = REGISTRY.register("iron_glaive", () -> new GlaiveItem(Tiers.IRON, 9, 1.4F, false));
    public static final RegistryObject<Item> STONE_GLAIVE = REGISTRY.register("stone_glaive", () -> new GlaiveItem(Tiers.STONE, 8, 1.6F, false));
    public static final RegistryObject<Item> WOODEN_GLAIVE = REGISTRY.register("wooden_glaive", () -> new GlaiveItem(Tiers.WOOD, 7, 1.8F, false));
    public static final RegistryObject<Item> GREENLOONG_GLAIVE = REGISTRY.register("green_loong_glaive", () -> new GlaiveItem(WeaponTier.GREENLOONG_GLAIVE, 12, 1.0F, true));

    public static final RegistryObject<Item> DIAMOND_TANG_DYNASTY_HENG_SABER = REGISTRY.register("diamond_tang_dynasty_heng_saber", () -> new TangDynastyHengSaberItem(Tiers.DIAMOND, 8, 1.4F,false));
    public static final RegistryObject<Item> GOLDEN_TANG_DYNASTY_HENG_SABER = REGISTRY.register("golden_tang_dynasty_heng_saber", () -> new TangDynastyHengSaberItem(Tiers.GOLD, 5, 1.8F,false));
    public static final RegistryObject<Item> NETHERITE_TANG_DYNASTY_HENG_SABER = REGISTRY.register("netherite_tang_dynasty_heng_saber", () -> new TangDynastyHengSaberItem(Tiers.NETHERITE, 9, 1.4F,true));
    public static final RegistryObject<Item> IRON_TANG_DYNASTY_HENG_SABER = REGISTRY.register("iron_tang_dynasty_heng_saber", () -> new TangDynastyHengSaberItem(Tiers.IRON, 7, 1.6F,false));
    public static final RegistryObject<Item> STONE_TANG_DYNASTY_HENG_SABER = REGISTRY.register("stone_tang_dynasty_heng_saber", () -> new TangDynastyHengSaberItem(Tiers.STONE, 6, 1.6F,false));
    public static final RegistryObject<Item> WOODEN_TANG_DYNASTY_HENG_SABER = REGISTRY.register("wooden_tang_dynasty_heng_saber", () -> new TangDynastyHengSaberItem(Tiers.WOOD, 5, 1.8F,false));

	public static final RegistryObject<Item> WOODEN_SKY_PIERCING_HALBERD = REGISTRY.register("wooden_sky_piercing_halberd", () -> new SkyPiercingHalberdItem(Tiers.WOOD, 4, 1.4F,false));
	public static final RegistryObject<Item> STONE_SKY_PIERCING_HALBERD = REGISTRY.register("stone_sky_piercing_halberd", () -> new SkyPiercingHalberdItem(Tiers.STONE, 5, 1.4F,false));
	public static final RegistryObject<Item> GOLDEN_SKY_PIERCING_HALBERD = REGISTRY.register("golden_sky_piercing_halberd", () -> new SkyPiercingHalberdItem(Tiers.GOLD, 4, 1.4F,false));
	public static final RegistryObject<Item> IRON_SKY_PIERCING_HALBERD = REGISTRY.register("iron_sky_piercing_halberd", () -> new SkyPiercingHalberdItem(Tiers.IRON, 6, 1.2F,false));
	public static final RegistryObject<Item> DIAMOND_SKY_PIERCING_HALBERD = REGISTRY.register("diamond_sky_piercing_halberd", () -> new SkyPiercingHalberdItem(Tiers.DIAMOND, 7, 1.2F,false));
	public static final RegistryObject<Item> NETHERITE_SKY_PIERCING_HALBERD = REGISTRY.register("netherite_sky_piercing_halberd", () -> new SkyPiercingHalberdItem(Tiers.NETHERITE, 8, 1F,true));

    public static final RegistryObject<Item> WOODEN_SONG_JAVENLIN = REGISTRY.register("wooden_song_javelin", () -> new SongJavelinItem(Tiers.WOOD, 0, 1.7F,false, +20));
    public static final RegistryObject<Item> STONE_SONG_JAVENLIN = REGISTRY.register("stone_song_javelin", () -> new SongJavelinItem(Tiers.STONE, 0, 1.7F,false, +20));
    public static final RegistryObject<Item> GOLDEN_SONG_JAVENLIN = REGISTRY.register("golden_song_javelin", () -> new SongJavelinItem(Tiers.GOLD, 0, 1.7F,false, +20));
    public static final RegistryObject<Item> IRON_SONG_JAVENLIN = REGISTRY.register("iron_song_javelin", () -> new SongJavelinItem(Tiers.IRON, 0, 1.7F,false, +20));
    public static final RegistryObject<Item> DIAMOND_SONG_JAVENLIN = REGISTRY.register("diamond_song_javelin", () -> new SongJavelinItem(Tiers.DIAMOND, 0, 1.7F,false, +20));
    public static final RegistryObject<Item> NETHERITE_SONG_JAVENLIN = REGISTRY.register("netherite_song_javelin", () -> new SongJavelinItem(Tiers.NETHERITE, 0, 1.7F,true, +20));

    public static final RegistryObject<Item> WOODEN_GU_DUO = REGISTRY.register("wooden_guduo", () -> new GuDuoItem(Tiers.WOOD, 5, 1.2F,false, 89));
    public static final RegistryObject<Item> STONE_GU_DUO = REGISTRY.register("stone_guduo", () -> new GuDuoItem(Tiers.STONE, 6, 1.2F,false, 154));
    public static final RegistryObject<Item> GOLDEN_GU_DUO = REGISTRY.register("golden_guduo", () -> new GuDuoItem(Tiers.GOLD, 5, 1.4F,false, 87));
    public static final RegistryObject<Item> IRON_GU_DUO = REGISTRY.register("iron_guduo", () -> new GuDuoItem(Tiers.IRON, 7, 1.4F,false, 574));
    public static final RegistryObject<Item> DIAMOND_GU_DUO = REGISTRY.register("diamond_guduo", () -> new GuDuoItem(Tiers.DIAMOND, 8, 1.6F,false, 1572));
    public static final RegistryObject<Item> NETHERITE_GU_DUO = REGISTRY.register("netherite_guduo", () -> new GuDuoItem(Tiers.NETHERITE, 9, 1.6F,true, 2048));

	public static final RegistryObject<Item> ARMOR_CASTING_TABLE = block(ChineseweaponsModBlocks.ARMOR_CASTING_TABLE);
	public static final RegistryObject<Item> DiamondArmorPieces = REGISTRY.register("diamond_armor_pieces", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> DiamondArmorPiecesPlate = REGISTRY.register("diamond_armor_pieces_plate", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> DiamondMountainCharacterArmorPiecesPlate = REGISTRY.register("diamond_mountain_character_armor_pieces_plate", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> GoldenArmorPieces = REGISTRY.register("golden_armor_pieces", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> GoldenArmorPiecesPlate = REGISTRY.register("golden_armor_pieces_plate", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> GoldenMountainCharacterArmorPieces = REGISTRY.register("golden_mountain_character_armor_pieces", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> GoldenMountainCharacterArmorPiecesPlate = REGISTRY.register("golden_mountain_character_armor_pieces_plate", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> IronMountainCharacterArmorPieces = REGISTRY.register("iron_mountain_character_armor_pieces", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> IronMountainCharacterArmorPiecesPlate = REGISTRY.register("iron_mountain_character_armor_pieces_plate", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> StoneArmorPieces = REGISTRY.register("stone_armor_pieces", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> StoneArmorPiecesPlate = REGISTRY.register("stone_armor_pieces_plate", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> AncientGem = REGISTRY.register("ancient_gem",()->new Item(new Item.Properties()));
	public static final RegistryObject<Item> IronArmorPieces = REGISTRY.register("iron_armor_pieces",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> IronArmorPiecesPlate = REGISTRY.register("iron_armor_pieces_plate", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> DiamondMountainCharacterArmorPieces = REGISTRY.register("diamond_mountain_character_armor_pieces",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> ANCIENT_GEM_ORE = block(ChineseweaponsModBlocks.ANCIENT_GEM_ORE);
    public static final RegistryObject<Item> DeepslateANCIENT_GEM_ORE = block(ChineseweaponsModBlocks.DeepslateANCIENT_GEM_ORE);
    public static final RegistryObject<Item> EarlyTangDynastyMingGuangArmorforgingStone = REGISTRY.register("early_tang_dynasty_ming_guang_armor_forging_stone", EarlyTangDynastyMingGuangArmorforgingStone::new);
    public static final RegistryObject<Item> FootmenArmorforgingStone = REGISTRY.register("footmen_armor_forging_stone", FootmenArmorforgingStone::new);
	public static final RegistryObject<Item> TangDynastyInfantryArmorforgingStone = REGISTRY.register("tang_dynasty_infantry_armor_forging_stone", TangDynastyInfantryArmorforgingStone::new);
	public static final RegistryObject<Item> FineScaleArmorforgingStone = REGISTRY.register("fine_scale_armor_forging_stone", FineScaleArmorforgingStone::new);
	public static final RegistryObject<Item> LateTangDynastyMingGuangArmorforgingStone = REGISTRY.register("late_tang_dynasty_ming_guang_armor_forging_stone", LateTangDynastyMingGuangArmorforgingStone::new);
    public static final RegistryObject<Item> MiddleTangDynastyMingGuangArmorforgingStone = REGISTRY.register("middle_tang_dynasty_ming_guang_armor_forging_stone", MiddleTangDynastyMingGuangArmorforgingStone::new);
    public static final RegistryObject<Item> MountainCharacterArmorforgingStone = REGISTRY.register("mountain_character_armor_forging_stone", MountainCharacterArmorforgingStone::new);
    public static final RegistryObject<Item> BlackChuiArmorforgingStone = REGISTRY.register("black_chui_armor_forging_stone", BlackChuiArmorforgingStone::new);
    public static final RegistryObject<Item> DIAMONDLATETANGDYNASTYMINGGUANGARMOR_HELMET = REGISTRY.register("diamond_late_tang_dynasty_ming_guang_armor_helmet", DiamondlatetangdynastymingguangarmorItem.Helmet::new);
    public static final RegistryObject<Item> DIAMONDLATETANGDYNASTYMINGGUANGARMOR_CHESTPLATE = REGISTRY.register("diamond_late_tang_dynasty_ming_guang_armor_chestplate", DiamondlatetangdynastymingguangarmorItem.Chestplate::new);
    public static final RegistryObject<Item> DIAMONDLATETANGDYNASTYMINGGUANGARMOR_LEGGINGS = REGISTRY.register("diamond_late_tang_dynasty_ming_guang_armor_leggings", DiamondlatetangdynastymingguangarmorItem.Leggings::new);
    public static final RegistryObject<Item> DIAMONDLATETANGDYNASTYMINGGUANGARMOR_BOOTS = REGISTRY.register("diamond_late_tang_dynasty_ming_guang_armor_boots", DiamondlatetangdynastymingguangarmorItem.Boots::new);
    public static final RegistryObject<Item> GOLDENLATETANGDYNASTYMINGGUANGARMOR_HELMET = REGISTRY.register("golden_late_tang_dynasty_ming_guang_armor_helmet", GoldenlatetangdynastymingguangarmorItem.Helmet::new);
    public static final RegistryObject<Item> GOLDENLATETANGDYNASTYMINGGUANGARMOR_CHESTPLATE = REGISTRY.register("golden_late_tang_dynasty_ming_guang_armor_chestplate", GoldenlatetangdynastymingguangarmorItem.Chestplate::new);
    public static final RegistryObject<Item> GOLDENLATETANGDYNASTYMINGGUANGARMOR_LEGGINGS = REGISTRY.register("golden_late_tang_dynasty_ming_guang_armor_leggings", GoldenlatetangdynastymingguangarmorItem.Leggings::new);
    public static final RegistryObject<Item> GOLDENLATETANGDYNASTYMINGGUANGARMOR_BOOTS = REGISTRY.register("golden_late_tang_dynasty_ming_guang_armor_boots", GoldenlatetangdynastymingguangarmorItem.Boots::new);
    public static final RegistryObject<Item> IRONLATETANGDYNASTYMINGGUANGARMOR_HELMET = REGISTRY.register("iron_late_tang_dynasty_ming_guang_armor_helmet", IronlatetangdynastymingguangarmorItem.Helmet::new);
    public static final RegistryObject<Item> IRONLATETANGDYNASTYMINGGUANGARMOR_CHESTPLATE = REGISTRY.register("iron_late_tang_dynasty_ming_guang_armor_chestplate", IronlatetangdynastymingguangarmorItem.Chestplate::new);
    public static final RegistryObject<Item> IRONLATETANGDYNASTYMINGGUANGARMOR_LEGGINGS = REGISTRY.register("iron_late_tang_dynasty_ming_guang_armor_leggings", IronlatetangdynastymingguangarmorItem.Leggings::new);
    public static final RegistryObject<Item> IRONLATETANGDYNASTYMINGGUANGARMOR_BOOTS = REGISTRY.register("iron_late_tang_dynasty_ming_guang_armor_boots", IronlatetangdynastymingguangarmorItem.Boots::new);
    public static final RegistryObject<Item> NETHERITELATETANGDYNASTYMINGGUANGARMOR_HELMET = REGISTRY.register("netherite_late_tang_dynasty_ming_guang_armor_helmet", NetheritelatetangdynastymingguangarmorItem.Helmet::new);
    public static final RegistryObject<Item> NETHERITELATETANGDYNASTYMINGGUANGARMOR_CHESTPLATE = REGISTRY.register("netherite_late_tang_dynasty_ming_guang_armor_chestplate", NetheritelatetangdynastymingguangarmorItem.Chestplate::new);
    public static final RegistryObject<Item> NETHERITELATETANGDYNASTYMINGGUANGARMOR_LEGGINGS = REGISTRY.register("netherite_late_tang_dynasty_ming_guang_armor_leggings", NetheritelatetangdynastymingguangarmorItem.Leggings::new);
    public static final RegistryObject<Item> NETHERITELATETANGDYNASTYMINGGUANGARMOR_BOOTS = REGISTRY.register("netherite_late_tang_dynasty_ming_guang_armor_boots", NetheritelatetangdynastymingguangarmorItem.Boots::new);

    public static final RegistryObject<Item> SONGDYNASTYINFANTRYARMOR_HELMET = REGISTRY.register("song_dynasty_infantry_armor_helmet", SongDynastyInfantryarmorItem.Helmet::new);
    public static final RegistryObject<Item> SONGDYNASTYINFANTRYARMOR_CHESTPLATE = REGISTRY.register("song_dynasty_infantry_armor_chestplate", SongDynastyInfantryarmorItem.Chestplate::new);
    public static final RegistryObject<Item> SONGDYNASTYINFANTRYARMOR_LEGGINGS = REGISTRY.register("song_dynasty_infantry_armor_leggings", SongDynastyInfantryarmorItem.Leggings::new);
    public static final RegistryObject<Item> SONGDYNASTYINFANTRYARMOR_BOOTS = REGISTRY.register("song_dynasty_infantry_armor_boots", SongDynastyInfantryarmorItem.Boots::new);

    public static final RegistryObject<Item> TangDynastyShield = REGISTRY.register("tang_dynasty_shield", TangDynastyShield::new);
    public static final RegistryObject<Item> SongStandingShield = REGISTRY.register("song_standing_shield", SongStandingShield::new);

    public static final RegistryObject<Item> DIAMOND_SUANNI_HELMET = REGISTRY.register("diamond_suanni_helmet", DiamondSuanniHelmetItem.Helmet::new);
    public static final RegistryObject<Item> IRON_SUANNI_HELMET = REGISTRY.register("iron_suanni_helmet", IronSuanniHelmetItem.Helmet::new);
    public static final RegistryObject<Item> NETHERITE_SUANNI_HELMET = REGISTRY.register("netherite_suanni_helmet", NetheriteSuanniHelmetItem.Helmet::new);
    public static final RegistryObject<Item> GOLDEN_SUANNI_HELMET = REGISTRY.register("golden_suanni_helmet", GoldenSuanniHelmetItem.Helmet::new);

    public static final RegistryObject<Item> DIAMOND_BOHAI_HELMET = REGISTRY.register("diamond_bohai_helmet", DiamondBohaiHelmetItem.Helmet::new);
    public static final RegistryObject<Item> IRON_BOHAI_HELMET = REGISTRY.register("iron_bohai_helmet", IronBohaiHelmetItem.Helmet::new);
    public static final RegistryObject<Item> NETHERITE_BOHAI_HELMET = REGISTRY.register("netherite_bohai_helmet", NetheriteBohaiHelmetItem.Helmet::new);
    public static final RegistryObject<Item> GOLDEN_BOHAI_HELMET = REGISTRY.register("golden_bohai_helmet", GoldenBohaiHelmetItem.Helmet::new);

    public static final RegistryObject<Item> DIAMOND_FACE_GUARD_HELMET = REGISTRY.register("diamond_face_guard_helmet", DiamondFaceGuardHelmetItem.Helmet::new);
    public static final RegistryObject<Item> IRON_FACE_GUARD_HELMET = REGISTRY.register("iron_face_guard_helmet", IronFaceGuardHelmetItem.Helmet::new);
    public static final RegistryObject<Item> NETHERITE_FACE_GUARD_HELMET = REGISTRY.register("netherite_face_guard_helmet", NetheriteFaceGuardHelmetItem.Helmet::new);
    public static final RegistryObject<Item> GOLDEN_FACE_GUARD_HELMET = REGISTRY.register("golden_face_guard_helmet", GoldenFaceGuardHelmetItem.Helmet::new);

    public static final RegistryObject<Item> BED_CROSSBOW_ITEM = REGISTRY.register("bed_crossbow_item", BedCrossbowItem::new);
    public static final RegistryObject<Item> SPEAR_THREE_SWORD_BOLT = REGISTRY.register("spear_three_sword_bolt",
            () -> new BedCrossbowBoltItem(BedCrossbowBoltItem.BoltKind.SPEAR_THREE_SWORD,
                    new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> TREAD_PEG_BOLT = REGISTRY.register("tread_peg_bolt",
            () -> new BedCrossbowBoltItem(BedCrossbowBoltItem.BoltKind.TREAD_PEG,
                    new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> TRACTION_TREBUCHET = REGISTRY.register("traction_trebuchet",
            TractionTrebuchetItem::new);
    public static final RegistryObject<Item> CHINA_CALTROP = REGISTRY.register("china_caltrop",
            () -> new TrebuchetBombItem(TrebuchetBombKind.CHINA_CALTROP));
    public static final RegistryObject<Item> IRON_CALTROP = REGISTRY.register("iron_caltrop",
            () -> new TrebuchetBombItem(TrebuchetBombKind.IRON_CALTROP));
    public static final RegistryObject<Item> TRACTION_TREBUCHET_SHOOT = REGISTRY.register("traction_trebuchet_shoot",
            () -> new TrebuchetBombItem(TrebuchetBombKind.SMOKE_BALL));

    public static final RegistryObject<Item> DIAMOND_TANG_DYNASTY_HORSE = REGISTRY.register("diamond_tang_dynasty_horse_armor", () -> new TangDynastyHorseItem(18, new ResourceLocation(ChineseweaponsMod.MODID, "textures/entities/horse/armor/diamond_tang_dynasty_horse_armor.png")));
    public static final RegistryObject<Item> IRON_TANG_DYNASTY_HORSE = REGISTRY.register("iron_tang_dynasty_horse_armor", () -> new TangDynastyHorseItem(8, new ResourceLocation(ChineseweaponsMod.MODID, "textures/entities/horse/armor/iron_tang_dynasty_horse_armor.png")));
    public static final RegistryObject<Item> NETHERITE_TANG_DYNASTY_HORSE = REGISTRY.register("netherite_tang_dynasty_horse_armor", () -> new TangDynastyHorseItem(25, new ResourceLocation(ChineseweaponsMod.MODID, "textures/entities/horse/armor/netherite_tang_dynasty_horse_armor.png")));
    public static final RegistryObject<Item> GOLDEN_TANG_DYNASTY_HORSE = REGISTRY.register("golden_tang_dynasty_horse_armor", () -> new TangDynastyHorseItem(11, new ResourceLocation(ChineseweaponsMod.MODID, "textures/entities/horse/armor/golden_tang_dynasty_horse_armor.png")));

    public static final RegistryObject<Item> ANCIENT_GEM_BLOCK = block(ChineseweaponsModBlocks.ANCIENT_GEM_BLOCK);

    private static RegistryObject<Item> block(RegistryObject<Block> block) {
        return REGISTRY.register(block.getId().getPath(), () -> new BlockItem(block.get(), new Item.Properties()));
    }

            public static void bootstrap() {
    }
}
