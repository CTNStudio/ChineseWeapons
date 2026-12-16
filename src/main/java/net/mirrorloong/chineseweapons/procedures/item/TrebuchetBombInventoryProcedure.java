package net.mirrorloong.chineseweapons.procedures.item;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.mirrorloong.chineseweapons.ChineseweaponsMod;
import net.mirrorloong.chineseweapons.entity.TrebuchetBombEntity;
import net.mirrorloong.chineseweapons.item.TrebuchetBombItem;
import net.mirrorloong.chineseweapons.item.TrebuchetBombKind;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class TrebuchetBombInventoryProcedure {

    private static final String TAG_SLOW_TIMER = "BombSlowTimer";
    private static final Random RANDOM = new Random();

    private TrebuchetBombInventoryProcedure() {
    }

    public static void tick(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator() || player.level().isClientSide()) {
            return;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!TrebuchetBombItem.isActive(stack)) {
                continue;
            }
            int fuse = TrebuchetBombItem.getFuseTicks(stack);
            if (fuse <= 0) {
                detonate(player, i);
                return;
            }
            fuse--;
            TrebuchetBombItem.setFuseTicks(stack, fuse);
            if (fuse <= 0) {
                detonate(player, i);
                return;
            }
            int timer = stack.getOrCreateTag().getInt(TAG_SLOW_TIMER) + 1;
            if (timer >= 20) {
                timer = 0;
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 1));
            }
            stack.getOrCreateTag().putInt(TAG_SLOW_TIMER, timer);
        }
    }

    private static void detonate(ServerPlayer player, int bombSlot) {
        ItemStack bombStack = player.getInventory().getItem(bombSlot);
        TrebuchetBombKind kind = bombStack.getItem() instanceof TrebuchetBombItem bomb
                ? bomb.getKind() : TrebuchetBombKind.CHINA_CALTROP;
        player.getInventory().setItem(bombSlot, ItemStack.EMPTY);

        List<Integer> candidates = new ArrayList<>();
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (i == bombSlot) {
                continue;
            }
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && !(stack.getItem() instanceof TrebuchetBombItem)) {
                candidates.add(i);
            }
        }
        Collections.shuffle(candidates, RANDOM);
        int removeCount = Math.min(candidates.size(), 1 + RANDOM.nextInt(3));
        for (int i = 0; i < removeCount; i++) {
            int slot = candidates.get(i);
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.isDamageableItem() && stack.getMaxDamage() > 0) {
                int remaining = stack.getMaxDamage() - stack.getDamageValue();
                int damage = Math.max(1, (int) (remaining * 0.25F));
                int newDamage = Math.min(stack.getMaxDamage(), stack.getDamageValue() + damage);
                stack.setDamageValue(newDamage);
                if (newDamage >= stack.getMaxDamage()) {
                    player.getInventory().setItem(slot, ItemStack.EMPTY);
                }
            } else {
                stack.shrink(1);
                if (stack.isEmpty()) {
                    player.getInventory().setItem(slot, ItemStack.EMPTY);
                }
            }
        }

        TrebuchetBombEntity bomb = new TrebuchetBombEntity(player.level(), player, kind);
        bomb.setPos(player.getX(), player.getY() + 0.25D, player.getZ());
        bomb.explode(false);
    }
}
