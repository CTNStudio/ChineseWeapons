package net.mirrorloong.chineseweapons.recipes;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.AbstractIngredient;
import net.minecraftforge.common.crafting.IIngredientSerializer;
import net.mirrorloong.chineseweapons.ChineseweaponsMod;
import org.jetbrains.annotations.Nullable;

/**
 * Matches drinkable, splash, and lingering poison potions, including strong and long variants.
 */
public class PoisonPotionIngredient extends AbstractIngredient {

    public static final PoisonPotionIngredient INSTANCE = new PoisonPotionIngredient();
    public static final ResourceLocation ID =
            new ResourceLocation(ChineseweaponsMod.MODID, "poison_potion");

    private PoisonPotionIngredient() {
    }

    @Override
    public boolean test(@Nullable ItemStack stack) {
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

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public ItemStack[] getItems() {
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

    @Override
    public IIngredientSerializer<? extends Ingredient> getSerializer() {
        return Serializer.INSTANCE;
    }

    @Override
    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("type", ID.toString());
        return json;
    }

    public static final class Serializer implements IIngredientSerializer<PoisonPotionIngredient> {
        public static final Serializer INSTANCE = new Serializer();

        @Override
        public PoisonPotionIngredient parse(FriendlyByteBuf buffer) {
            return PoisonPotionIngredient.INSTANCE;
        }

        @Override
        public PoisonPotionIngredient parse(JsonObject json) {
            return PoisonPotionIngredient.INSTANCE;
        }

        @Override
        public void write(FriendlyByteBuf buffer, PoisonPotionIngredient ingredient) {
        }
    }
}
