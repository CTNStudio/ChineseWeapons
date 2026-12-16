package net.mirrorloong.chineseweapons.recipes;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.mirrorloong.chineseweapons.ChineseweaponsMod;

public final class PoisonPotionIngredient {

    public static final ResourceLocation ID =
            new ResourceLocation(ChineseweaponsMod.MODID, "poison_potion");

    private PoisonPotionIngredient() {
    }

    public static Ingredient ingredient() {
        return Ingredient.of(stacks());
    }

    public static boolean test(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        if (!stack.is(Items.POTION) && !stack.is(Items.SPLASH_POTION)
                && !stack.is(Items.LINGERING_POTION)) {
            return false;
        }
        var potion = PotionUtils.getPotion(stack);
        return potion == Potions.POISON
                || potion == Potions.STRONG_POISON
                || potion == Potions.LONG_POISON;
    }

    private static ItemStack[] stacks() {
        return new ItemStack[]{
                potion(Items.POTION, Potions.POISON),
                potion(Items.POTION, Potions.STRONG_POISON),
                potion(Items.POTION, Potions.LONG_POISON),
                potion(Items.SPLASH_POTION, Potions.POISON),
                potion(Items.SPLASH_POTION, Potions.STRONG_POISON),
                potion(Items.SPLASH_POTION, Potions.LONG_POISON),
                potion(Items.LINGERING_POTION, Potions.POISON),
                potion(Items.LINGERING_POTION, Potions.STRONG_POISON),
                potion(Items.LINGERING_POTION, Potions.LONG_POISON)
        };
    }

    private static ItemStack potion(net.minecraft.world.item.Item item,
                                    net.minecraft.world.item.alchemy.Potion potion) {
        return PotionUtils.setPotion(new ItemStack(item), potion);
    }
}
