package net.mirrorloong.chineseweapons.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;
import net.mirrorloong.chineseweapons.ChineseweaponsMod;
import net.mirrorloong.chineseweapons.entity.TractionTrebuchetEntity;
import net.mirrorloong.chineseweapons.init.ChineseweaponsModEntities;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = ChineseweaponsMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class TractionTrebuchetItem extends Item {

    public static final int PLACE_DELAY_TICKS = 60;
    private static final Map<UUID, PendingPlacement> PENDING = new ConcurrentHashMap<>();

    public TractionTrebuchetItem() {
        super(new Properties().durability(6000));
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.chineseweapons.traction_trebuchet.place_hint")
                .withStyle(ChatFormatting.GRAY));
    }

    public static boolean startPlacement(ServerPlayer player, ItemStack stack) {
        if (!player.isShiftKeyDown() || !(player.level() instanceof ServerLevel level)) {
            return false;
        }
        if (PENDING.containsKey(player.getUUID())) {
            return true;
        }
        Vec3 eye = player.getEyePosition();
        BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(player.getLookAngle().scale(8.0D)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (hit.getType() != HitResult.Type.BLOCK || hit.getDirection() != Direction.UP) {
            return false;
        }
        BlockPos ground = hit.getBlockPos();
        if (!level.mayInteract(player, ground)) {
            return false;
        }
        double x = ground.getX() + 0.5D;
        double y = hit.getLocation().y;
        double z = ground.getZ() + 0.5D;
        if (!level.isEmptyBlock(ground.above()) || !level.isEmptyBlock(ground.above(2))) {
            return false;
        }
        PENDING.put(player.getUUID(), new PendingPlacement(level, x, y, z, player.getYRot(),
                level.getGameTime(), player.getX(), player.getY(), player.getZ()));
        player.getCooldowns().addCooldown(stack.getItem(), PLACE_DELAY_TICKS);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WOODEN_TRAPDOOR_CLOSE, SoundSource.PLAYERS, 1.0F, 0.7F);
        return true;
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || PENDING.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, PendingPlacement>> iterator = PENDING.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, PendingPlacement> entry = iterator.next();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            PendingPlacement pending = entry.getValue();
            if (player == null || !player.isAlive() || player.level() != pending.level) {
                iterator.remove();
                continue;
            }
            if (pending.level.getGameTime() - pending.startTick < PLACE_DELAY_TICKS) {
                freeze(player, pending);
                continue;
            }
            iterator.remove();
            ItemStack held = player.getMainHandItem();
            if (!(held.getItem() instanceof TractionTrebuchetItem)) {
                continue;
            }
            if (!pending.level.isEmptyBlock(BlockPos.containing(pending.x, pending.y + 1.0D, pending.z))
                    || !pending.level.isEmptyBlock(BlockPos.containing(pending.x, pending.y + 2.0D, pending.z))) {
                continue;
            }
            TractionTrebuchetEntity trebuchet = ChineseweaponsModEntities.TRACTION_TREBUCHET.get().create(pending.level);
            if (trebuchet == null) {
                continue;
            }
            trebuchet.moveTo(pending.x,
                    pending.y + TractionTrebuchetEntity.MODEL_GROUND_OFFSET,
                    pending.z, pending.yaw, 0.0F);
            trebuchet.setStoredItem(held.copy());
            trebuchet.setHealth(6000.0F);
            pending.level.addFreshEntity(trebuchet);
            pending.level.playSound(null, pending.x, pending.y, pending.z,
                    SoundEvents.WOODEN_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 1.0F, 0.7F);
            if (!player.getAbilities().instabuild) {
                held.shrink(1);
            }
        }
    }

    private static void freeze(ServerPlayer player, PendingPlacement pending) {
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0.0F;
        if (player.distanceToSqr(pending.anchorX, pending.anchorY, pending.anchorZ) > 0.0025D) {
            player.connection.teleport(pending.anchorX, pending.anchorY, pending.anchorZ,
                    player.getYRot(), player.getXRot());
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        PENDING.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        PENDING.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onServerStopped(net.minecraftforge.event.server.ServerStoppedEvent event) {
        PENDING.clear();
    }

    private record PendingPlacement(ServerLevel level, double x, double y, double z, float yaw,
                                    long startTick, double anchorX, double anchorY, double anchorZ) {
    }
}
