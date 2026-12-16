package net.mirrorloong.chineseweapons.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.mirrorloong.chineseweapons.entity.TractionTrebuchetEntity;
import net.mirrorloong.chineseweapons.entity.TrebuchetBombEntity;
import net.mirrorloong.chineseweapons.init.ChineseweaponsModItems;

import java.util.List;
import java.util.Locale;

public class TrebuchetBombItem extends Item {

    public static final String TAG_FUSE = "BombFuse";
    public static final int DEFAULT_FUSE_TICKS = 160;

    private final TrebuchetBombKind kind;

    public TrebuchetBombItem(TrebuchetBombKind kind) {
        super(new Properties().stacksTo(16));
        this.kind = kind;
    }

    public TrebuchetBombKind getKind() {
        return this.kind;
    }

    private static CompoundTag customTag(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? new CompoundTag() : data.copyTag();
    }

    public static boolean isActive(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && data.copyTag().contains(TAG_FUSE);
    }

    public static int getFuseTicks(ItemStack stack) {
        if (isActive(stack)) {
            return Math.max(0, customTag(stack).getInt(TAG_FUSE));
        }
        return DEFAULT_FUSE_TICKS;
    }

    public static void setFuseTicks(ItemStack stack, int ticks) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(TAG_FUSE, Math.max(0, ticks)));
    }

    public static ItemStack createStack(TrebuchetBombKind kind) {
        return switch (kind) {
            case CHINA_CALTROP -> new ItemStack(ChineseweaponsModItems.CHINA_CALTROP.get());
            case IRON_CALTROP -> new ItemStack(ChineseweaponsModItems.IRON_CALTROP.get());
            case SMOKE_BALL -> new ItemStack(ChineseweaponsModItems.TRACTION_TREBUCHET_SHOOT.get());
        };
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (isActive(stack)) {
            if (level.isClientSide) {
                return InteractionResultHolder.success(stack);
            }
            this.throwBomb(level, player, stack, getFuseTicks(stack));
            return InteractionResultHolder.consume(stack);
        }
        if (!player.isShiftKeyDown()
                && TractionTrebuchetEntity.findOperating(player) == null) {
            return InteractionResultHolder.pass(stack);
        }
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }

        this.roll(level, player, stack);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        ItemStack stack = context.getItemInHand();
        if (isActive(stack)) {
            if (context.getLevel().isClientSide) {
                return InteractionResult.SUCCESS;
            }
            this.throwBomb(context.getLevel(), player, stack, getFuseTicks(stack));
            return InteractionResult.CONSUME;
        }
        if (!player.isShiftKeyDown()
                && TractionTrebuchetEntity.findOperating(player) == null) {
            return InteractionResult.PASS;
        }
        if (context.getLevel().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        this.roll(context.getLevel(), player, stack);
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        int ticks = getFuseTicks(stack);
        tooltip.add(Component.translatable("tooltip.chineseweapons.trebuchet_bomb.explosion_time",
                        String.format(Locale.ROOT, "%.1f", ticks / 20.0F))
                .withStyle(ChatFormatting.GOLD));
        boolean active = isActive(stack);
        tooltip.add(Component.translatable("tooltip.chineseweapons.trebuchet_bomb.state")
                .append(Component.translatable(active
                                ? "tooltip.chineseweapons.trebuchet_bomb.active"
                                : "tooltip.chineseweapons.trebuchet_bomb.inactive")
                        .withStyle(active ? ChatFormatting.RED : ChatFormatting.GREEN)));
    }

    private void roll(Level level, Player player, ItemStack stack) {
        TrebuchetBombEntity bomb = new TrebuchetBombEntity(level, player, this.kind);
        TractionTrebuchetEntity operating = TractionTrebuchetEntity.findOperating(player);
        if (operating != null) {
            bomb.setPos(operating.getPouchPos().x, operating.getPouchPos().y,
                    operating.getPouchPos().z);
            bomb.launch(player.getLookAngle().scale(1.15D).add(0.0D, 0.35D, 0.0D));
            bomb.setExcludedTrebuchet(operating);
        } else {
            bomb.setPos(player.getX(), player.getEyeY() - 0.25D, player.getZ());
            bomb.setRolling(player.getLookAngle().scale(0.55D).add(0.0D, 0.12D, 0.0D));
        }
        level.addFreshEntity(bomb);
        level.playSound(null, bomb.blockPosition(), SoundEvents.SNOWBALL_THROW,
                SoundSource.PLAYERS, 1.0F, 0.8F);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        player.getCooldowns().addCooldown(this, 6);
    }

    private void throwBomb(Level level, Player player, ItemStack stack, int fuseTicks) {
        TrebuchetBombEntity bomb = new TrebuchetBombEntity(level, player, this.kind);
        bomb.setPos(player.getX(), player.getEyeY() - 0.25D, player.getZ());
        bomb.setRolling(player.getLookAngle().scale(0.55D).add(0.0D, 0.12D, 0.0D));
        bomb.setInitialFuse(fuseTicks);
        level.addFreshEntity(bomb);
        level.playSound(null, bomb.blockPosition(), SoundEvents.SNOWBALL_THROW,
                SoundSource.PLAYERS, 1.0F, 0.8F);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        player.getCooldowns().addCooldown(this, 6);
    }
}
