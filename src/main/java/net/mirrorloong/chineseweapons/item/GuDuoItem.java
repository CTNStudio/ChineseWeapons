package net.mirrorloong.chineseweapons.item;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.phys.Vec3;
import net.mirrorloong.chineseweapons.ChineseweaponsMod;
import net.mirrorloong.chineseweapons.compat.WeaponScriptSettings;
import net.mirrorloong.chineseweapons.entity.TractionTrebuchetEntity;
import net.mirrorloong.chineseweapons.init.ChineseWeaponsModEffects;
import net.mirrorloong.chineseweapons.network.ModPacket;
import net.mirrorloong.chineseweapons.network.NetworkHandler;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class GuDuoItem extends SixBlockReachSwordItem {

        public static final Map<Integer, Long> SQUASH = new ConcurrentHashMap<>();
    public static final long T1 = 300L, T2 = 800L;
    public static final float MIN = 0.6F;

    public GuDuoItem(Tier tier, int displayedAttackDamage, float speed,
                     boolean fireResistant, int durabilityOffset) {
        super(
                tier,
                Math.round(displayedAttackDamage - 1.0F - tier.getAttackDamageBonus()),
                speed - 4.0F,
                makeProperties(fireResistant, durabilityOffset)
        );
    }

    private static Properties makeProperties(boolean fireResistant, int durability) {
        Properties p = new Properties().durability(durability);
        if (fireResistant) p.fireResistant();
        return p;
    }

    @Override
    public boolean canPerformSweepAttack(ItemStack stack) {
        return false;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!attacker.level().isClientSide()) {
            boolean captive = target.getVehicle() instanceof TractionTrebuchetEntity trebuchet
                    && trebuchet.isCaptive(target);
            if (captive && target.getVehicle() instanceof TractionTrebuchetEntity trebuchet) {
                trebuchet.lockCaptive();
                if (attacker instanceof ServerPlayer serverPlayer) {
                    TractionTrebuchetEntity.awardAdvancement(serverPlayer, "please_die");
                }
            }
            if (attacker instanceof Player player && !player.getCooldowns().isOnCooldown(stack.getItem())) {
                if (!attacker.onGround()) {
                    HurtFlyyy(stack, target, attacker);
                } else if (attacker.isShiftKeyDown() && !captive) {
                    HurtStopHo(stack, target, attacker);
                } else {
                    DFHurt(stack, target, attacker);
                }
            }
            HurtShieldBreak(target, stack);
        }
        stack.hurtAndBreak(2, attacker, (p) -> p.broadcastBreakEvent(InteractionHand.MAIN_HAND));
        return super.hurtEnemy(stack, target, attacker);
    }

    private static void DFHurt(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        target.addEffect(new MobEffectInstance(
                ChineseWeaponsModEffects.BleedEffectSupplier.get(), 60, 0));

        double GL = WeaponScriptSettings.getThreshold(
                stack.getItem(),
                WeaponScriptSettings.ALLWeapon.GUDUO_ARMORBLINDNESS, 4.0);

        if (attacker.getAttributeValue(Attributes.ARMOR) <= GL) {
            if (attacker.getRandom().nextFloat() < 0.5F) {
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
            }
            if (attacker.getRandom().nextFloat() < 0.5F) {
                target.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 60, 0));
            }
        }
    }

    private static void HurtShieldBreak(LivingEntity target, ItemStack stack) {
        if (!(target instanceof Player victim)) return;

        double CoolChance = WeaponScriptSettings.getThreshold(
                stack.getItem(),
                WeaponScriptSettings.ALLWeapon.GUDUO_HURTSKILLTICK, 0.6D);

        double CoolTick = WeaponScriptSettings.getThreshold(
                stack.getItem(),
                WeaponScriptSettings.ALLWeapon.GUDUO_HURTSKILLTICK, 40D);

        if (victim.getRandom().nextFloat() >= CoolChance) return;
        victim.getCooldowns().addCooldown(Items.SHIELD, (int) CoolTick);

        if (victim.isUsingItem() && victim.getUseItem().is(Items.SHIELD)) {
            victim.stopUsingItem();
        }
    }

    private static void HurtFlyyy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        float Volume = WeaponScriptSettings.getChance(
                stack.getItem(),
                WeaponScriptSettings.Skill.GUDUO_VolumeChance, 0.2F);

        attacker.level().playSound(
                null,
                attacker.blockPosition(),
                ChineseweaponsMod.GUDUO.get(),
                SoundSource.PLAYERS,
                Volume,
                1.0F
        );

        float weaponDamage = attacker instanceof Player p
                ? (float) p.getAttributeValue(Attributes.ATTACK_DAMAGE)
                : 2.0F;
        target.hurt(attacker.damageSources().mobAttack(attacker), weaponDamage + 2.0F);

        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 0));

        if (target.isInWater()) {
            target.setAirSupply(target.getAirSupply() - 3);
            target.push(0.0D, -4D, 0.0D);
        } else {
            Vec3 dir = target.position().subtract(attacker.position());
            Vec3 back = new Vec3(dir.x, 0, dir.z).normalize().scale(1D);

            target.teleportTo(
                    target.getX() + back.x,
                    target.getY() + 1.5D,
                    target.getZ() + back.z
            );

            double downward_o = WeaponScriptSettings.getThreshold(
                    stack.getItem(),
                    WeaponScriptSettings.ALLWeapon.GUDUO_HURTDOWNWARD, 1D);

            double downward = 0.3D + attacker.getRandom().nextDouble() * (downward_o - 0.1D);
            target.push(0.0D, -downward, 0.0D);

                        if (target.level() instanceof ServerLevel sl) {
                SquashPacket pkt = new SquashPacket(target.getId());
                for (ServerPlayer sp : sl.players()) {
                    if (sp.distanceToSqr(target) < 4096) {
                        //old api ChineseweaponsMod.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sp), pkt) -> new api NetworkHandler.sendToPlayer(sp, pkt)
                        NetworkHandler.sendToPlayer(sp, pkt);
                    }
                }
            }
        }

        double tick = WeaponScriptSettings.getThreshold(
                stack.getItem(),
                WeaponScriptSettings.ALLWeapon.GUDUO_HURTSKILLTICK, 10D);

        if (attacker instanceof Player p) {
            p.getCooldowns().addCooldown(stack.getItem(), (int) Math.round(tick));
        }
    }

    private static void HurtStopHo(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!target.isPassenger()) return;

        float chance = WeaponScriptSettings.getChance(
                stack.getItem(),
                WeaponScriptSettings.Skill.GUDUO_STOPRIDING, 0.3F);
        if (attacker.getRandom().nextFloat() >= chance) return;

        target.stopRiding();

        float damage = attacker instanceof Player p
                ? (float) p.getAttributeValue(Attributes.ATTACK_DAMAGE)
                : 1.0F;
        target.hurt(attacker.damageSources().mobAttack(attacker), damage);

        if (attacker instanceof Player p) {
            p.getCooldowns().addCooldown(stack.getItem(), 60);
        }

        if (target.getVehicle() != null) {
            target.getVehicle().hurt(attacker.damageSources().mobAttack(attacker), damage);
        }
    }

        public static float scaleY(long t) {
        if (t < T1) {
                        float x = t / (float) T1;
            float ease = 1.0F - (float) Math.pow(1.0F - x, 3);
            return 1.0F - (1.0F - MIN) * ease;
        }
                float x = (t - T1) / (float) (T2 - T1);
        return MIN + (1.0F - MIN) * (x * x * x);
    }

        //old api SimpleChannel#registerMessage + Supplier<NetworkEvent.Context> -> new api implements ModPacket + NetworkHandler
    public record SquashPacket(int id) implements ModPacket {

        public static final int ID = 0;

        @Override
        public int id() {
            return ID;
        }

        public static void encode(SquashPacket m, FriendlyByteBuf b) {
            b.writeVarInt(m.id);
        }

        //old api static encode(SquashPacket, FriendlyByteBuf) -> new api ModPacket#encode(FriendlyByteBuf)
        @Override
        public void encode(FriendlyByteBuf b) {
            b.writeVarInt(this.id);
        }

        public static SquashPacket decode(FriendlyByteBuf b) {
            return new SquashPacket(b.readVarInt());
        }

                public void handleClient() {
            SQUASH.put(this.id, System.currentTimeMillis());
        }

                public void handleClientOnly() {
            this.handleClient();
        }
    }

            public static class Client {

        public static Long pollStart(int id) {
            Long start = SQUASH.get(id);
            if (start == null) return null;

            long elapsed = System.currentTimeMillis() - start;
            if (elapsed >= T2) {
                SQUASH.remove(id);
                return null;
            }
            return start;
        }

        public static void clear(int id) {
            SQUASH.remove(id);
        }
    }
}
