package net.mirrorloong.chineseweapons.recipes;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.mirrorloong.chineseweapons.ChineseweaponsMod;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;

import java.util.stream.Stream;

/**
 * Matches drinkable, splash, and lingering poison potions, including strong and long variants.
 */
public class PoisonPotionIngredient implements ICustomIngredient {

    public static final PoisonPotionIngredient INSTANCE = new PoisonPotionIngredient();
    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(ChineseweaponsMod.MODID, "poison_potion");

    public static final MapCodec<PoisonPotionIngredient> CODEC = MapCodec.unit(INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, PoisonPotionIngredient> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    public static IngredientType<PoisonPotionIngredient> TYPE;

    private PoisonPotionIngredient() {
    }

    @Override
    public boolean test(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        if (!stack.is(Items.POTION) && !stack.is(Items.SPLASH_POTION)
                && !stack.is(Items.LINGERING_POTION)) {
            return false;
        }
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        if (contents == null) {
            return false;
        }
        return contents.is(Potions.POISON)
                || contents.is(Potions.STRONG_POISON)
                || contents.is(Potions.LONG_POISON);
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public Stream<ItemStack> getItems() {
        return Stream.of(
                PotionContents.createItemStack(Items.POTION, Potions.POISON),
                PotionContents.createItemStack(Items.POTION, Potions.STRONG_POISON),
                PotionContents.createItemStack(Items.POTION, Potions.LONG_POISON),
                PotionContents.createItemStack(Items.SPLASH_POTION, Potions.POISON),
                PotionContents.createItemStack(Items.SPLASH_POTION, Potions.STRONG_POISON),
                PotionContents.createItemStack(Items.SPLASH_POTION, Potions.LONG_POISON),
                PotionContents.createItemStack(Items.LINGERING_POTION, Potions.POISON),
                PotionContents.createItemStack(Items.LINGERING_POTION, Potions.STRONG_POISON),
                PotionContents.createItemStack(Items.LINGERING_POTION, Potions.LONG_POISON)
        );
    }

    @Override
    public IngredientType<?> getType() {
        return TYPE;
    }

    public static Ingredient of() {
        return INSTANCE.toVanilla();
    }
}
