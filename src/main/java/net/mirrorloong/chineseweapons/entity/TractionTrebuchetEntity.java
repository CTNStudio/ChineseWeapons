package net.mirrorloong.chineseweapons.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.mirrorloong.chineseweapons.ChineseweaponsMod;
import net.mirrorloong.chineseweapons.network.BedCrossbowShakePacket;
import net.mirrorloong.chineseweapons.network.NetworkHandler;
import net.mirrorloong.chineseweapons.init.ChineseweaponsModEntities;
import net.mirrorloong.chineseweapons.item.TractionTrebuchetItem;
import net.mirrorloong.chineseweapons.item.TrebuchetBombItem;
import net.mirrorloong.chineseweapons.item.TrebuchetBombKind;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TractionTrebuchetEntity extends Entity {

    public static final double MODEL_GROUND_OFFSET = 0.13D;
    public static final float MAX_AIM_YAW = 30.0F;
    private static final int MIN_READY_CHARGE = 2;

    public static final byte STATE_IDLE = 0;
    public static final byte STATE_LOADING = 1;
    public static final byte STATE_TOWED = 3;
    public static final byte STATE_FIRING = 4;
    public static final byte STATE_OPERATING = 5;

    private static final EntityDataAccessor<Byte> DATA_STATE =
            SynchedEntityData.defineId(TractionTrebuchetEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Integer> DATA_CHARGE =
            SynchedEntityData.defineId(TractionTrebuchetEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Byte> DATA_KIND =
            SynchedEntityData.defineId(TractionTrebuchetEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> DATA_LOADED =
            SynchedEntityData.defineId(TractionTrebuchetEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<String> DATA_OPERATOR =
            SynchedEntityData.defineId(TractionTrebuchetEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> DATA_WINDING =
            SynchedEntityData.defineId(TractionTrebuchetEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<String> DATA_TOW_PLAYER =
            SynchedEntityData.defineId(TractionTrebuchetEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> DATA_TOW_MOVING =
            SynchedEntityData.defineId(TractionTrebuchetEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<BlockState> DATA_BLOCK_AMMO =
            SynchedEntityData.defineId(TractionTrebuchetEntity.class, EntityDataSerializers.BLOCK_STATE);
    private static final EntityDataAccessor<Float> DATA_HEALTH =
            SynchedEntityData.defineId(TractionTrebuchetEntity.class, EntityDataSerializers.FLOAT);

    public final AnimationState chargeAnimation = new AnimationState();
    public final AnimationState okChargeAnimation = new AnimationState();
    public final AnimationState loadAnimation = new AnimationState();
    public final AnimationState releaseAnimation = new AnimationState();
    public final AnimationState goAnimation = new AnimationState();
    private int releaseTicks;
    private int pendingLaunchChargeTicks;
    private UUID firingPlayerUUID;
    private boolean pendingLaunchDone;
    private boolean pendingLaunchBlock;
    private int explosionShieldTicks;
    private boolean restoreDockedBomb;
    private int recoverTicks;
    private UUID recoverPlayerUUID;
    private Vec3 recoverAnchor;
    private boolean towLeadConsumed;

    private ItemStack storedItem = ItemStack.EMPTY;
    private float health = 6000.0F;
    private int loadingTicks = 50;
    private int chargeTicks;
    private int ammoEntityId = -1;
    private int blockAmmoEntityId = -1;
    private UUID towPlayerUUID;
    private UUID loadingPlayerUUID;
    private UUID chargePlayerUUID;
    private int clientLoadStartTick = -1;
    private int clientCaptiveStartTick = -1;
    private Vec3 operateAnchor;
    private UUID enteringPlayerUUID;
    private Vec3 enteringStartPos;
    private int enteringTicks;
    private int enteringDuration;
    private final List<TractionTrebuchetPartEntity> parts = new ArrayList<>();
    private boolean partsSpawned;
    private double loadX;
    private double loadY;
    private double loadZ;
    private float baseYaw;
    private UUID captiveUUID;
    private UUID launchPlayerUUID;
    private UUID pendingLaunchCaptiveUUID;
    private UUID pendingCaptiveUUID;
    private UUID pendingHookerUUID;
    private int pendingCaptiveTicks;
    private UUID launchedCaptiveUUID;
    private double launchedCaptiveOriginY;
    private boolean captiveEscapeLocked;
    private boolean captiveReleaseInProgress;
    private boolean captiveHadNoGravity;
    private int captiveTicks;

    public TractionTrebuchetEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = false;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_STATE, STATE_IDLE);
        this.entityData.define(DATA_CHARGE, 0);
        this.entityData.define(DATA_KIND, (byte) 0);
        this.entityData.define(DATA_LOADED, false);
        this.entityData.define(DATA_OPERATOR, "");
        this.entityData.define(DATA_WINDING, false);
        this.entityData.define(DATA_TOW_PLAYER, "");
        this.entityData.define(DATA_TOW_MOVING, false);
        this.entityData.define(DATA_BLOCK_AMMO, Blocks.AIR.defaultBlockState());
        this.entityData.define(DATA_HEALTH, 6000.0F);
    }

    public byte getState() {
        return this.entityData.get(DATA_STATE);
    }

    private void setState(byte state) {
        this.entityData.set(DATA_STATE, state);
    }

    public int getChargeTicks() {
        return this.entityData.get(DATA_CHARGE);
    }

    public float getChargeRatio() {
        return Mth.clamp(this.getChargeTicks() / 120.0F, 0.0F, 1.0F);
    }

    public boolean isWinding() {
        return this.entityData.get(DATA_WINDING);
    }

    public boolean isTowMoving() {
        return this.entityData.get(DATA_TOW_MOVING);
    }

    public boolean hasReadyShot() {
        return this.getState() == STATE_IDLE
                && (this.getCaptive() != null || this.hasBlockAmmo()
                || (this.isLoaded() && this.getAmmoEntity() != null))
                && this.getChargeTicks() >= MIN_READY_CHARGE;
    }

    public boolean hasBlockAmmo() {
        return !this.entityData.get(DATA_BLOCK_AMMO).isAir();
    }

    public BlockState getBlockAmmo() {
        return this.entityData.get(DATA_BLOCK_AMMO);
    }

    public LivingEntity getCaptive() {
        if (this.captiveUUID == null) {
            for (Entity passenger : this.getPassengers()) {
                if (passenger instanceof LivingEntity living) {
                    this.captiveUUID = living.getUUID();
                    this.captiveEscapeLocked = false;
                    this.captiveTicks = 0;
                    this.captiveHadNoGravity = living.isNoGravity();
                    return living;
                }
            }
            return null;
        }
        for (Entity passenger : this.getPassengers()) {
            if (passenger.getUUID().equals(this.captiveUUID)
                    && passenger instanceof LivingEntity living) {
                return living;
            }
        }
        return null;
    }

    public boolean isCaptive(Entity entity) {
        return entity != null && this.captiveUUID != null
                && this.captiveUUID.equals(entity.getUUID());
    }

    public boolean isCaptiveEscapeInProgress() {
        return this.captiveReleaseInProgress;
    }

    private boolean forceEjectPassengers;

    @Override
    public void ejectPassengers() {
        this.forceEjectPassengers = true;
        super.ejectPassengers();
        this.forceEjectPassengers = false;
    }

    @Override
    protected void removePassenger(Entity passenger) {
        if (!this.level().isClientSide
                && !this.forceEjectPassengers
                && passenger instanceof LivingEntity living
                && this.isCaptive(living)
                && !this.isCaptiveEscapeInProgress()) {
            return;
        }
        super.removePassenger(passenger);
    }

    public void queueCaptive(LivingEntity target, Player hooker) {
        if (target == null || this.getCaptive() != null
                || target.getBbWidth() > 2.0F || target.getBbHeight() > 3.0F) {
            return;
        }
        this.pendingCaptiveUUID = target.getUUID();
        this.pendingHookerUUID = hooker == null ? null : hooker.getUUID();
        this.pendingCaptiveTicks = 20;
    }

    private void tickPendingCaptive() {
        if (this.pendingCaptiveUUID == null) {
            return;
        }
        if (--this.pendingCaptiveTicks <= 0 || this.getCaptive() != null) {
            this.clearPendingCaptive();
            return;
        }
        for (LivingEntity living : this.level().getEntitiesOfClass(LivingEntity.class,
                this.getBoundingBox().inflate(8.0D))) {
            if (living.getUUID().equals(this.pendingCaptiveUUID)) {
                Player hooker = this.pendingHookerUUID == null ? null
                        : this.level().getPlayerByUUID(this.pendingHookerUUID);
                this.boardCaptive(living, hooker);
                this.clearPendingCaptive();
                return;
            }
        }
    }

    private void clearPendingCaptive() {
        this.pendingCaptiveUUID = null;
        this.pendingHookerUUID = null;
        this.pendingCaptiveTicks = 0;
    }

    public void lockCaptive() {
        if (this.getCaptive() != null) {
            this.captiveEscapeLocked = true;
        }
    }

    public void boardCaptive(LivingEntity target, Player hooker) {
        if (target == null || this.getCaptive() != null
                || target.getBbWidth() > 2.0F || target.getBbHeight() > 3.0F
                || target.level() != this.level() || !target.isAlive()) {
            return;
        }
        if (target.getVehicle() != null) {
            target.stopRiding();
        }
        if (!target.startRiding(this, true)) {
            return;
        }
        this.captiveUUID = target.getUUID();
        this.captiveEscapeLocked = false;
        this.captiveTicks = 0;
        this.captiveHadNoGravity = target.isNoGravity();
        target.setNoGravity(true);
        target.setDeltaMovement(Vec3.ZERO);
        if (hooker instanceof ServerPlayer serverPlayer) {
            awardAdvancement(serverPlayer, "take_a_seat");
        }
    }

    public void releaseCaptive(boolean pushAway) {
        LivingEntity captive = this.getCaptive();
        if (captive == null) {
            this.captiveUUID = null;
            return;
        }
        this.captiveReleaseInProgress = true;
        try {
            captive.stopRiding();
        } finally {
            this.captiveReleaseInProgress = false;
        }
        captive.setNoGravity(this.captiveHadNoGravity);
        captive.setDeltaMovement(Vec3.ZERO);
        if (pushAway) {
            captive.push((this.random.nextDouble() - 0.5D) * 0.8D, 0.35D,
                    (this.random.nextDouble() - 0.5D) * 0.8D);
        }
        this.captiveUUID = null;
        this.captiveEscapeLocked = false;
        this.captiveTicks = 0;
    }

    private void tickVerticalGravity() {
        if (this.isNoGravity()) {
            return;
        }
        Vec3 motion = this.getDeltaMovement();
        if (!this.onGround()) {
            double vertical = Math.max(-3.0D, motion.y - 0.08D);
            this.setDeltaMovement(0.0D, vertical, 0.0D);
            this.move(MoverType.SELF, this.getDeltaMovement());
        } else if (motion.y < 0.0D) {
            this.setDeltaMovement(0.0D, 0.0D, 0.0D);
        }
    }

    private void tickLaunchedCaptive() {
        if (this.launchedCaptiveUUID == null) {
            return;
        }
        LivingEntity launched = null;
        Player online = this.level().getPlayerByUUID(this.launchedCaptiveUUID);
        if (online != null) {
            launched = online;
        } else {
            for (LivingEntity living : this.level().getEntitiesOfClass(LivingEntity.class,
                    this.getBoundingBox().inflate(64.0D))) {
                if (living.getUUID().equals(this.launchedCaptiveUUID)) {
                    launched = living;
                    break;
                }
            }
        }
        if (launched == null || launched.onGround()) {
            this.launchedCaptiveUUID = null;
            return;
        }
        if (launched.getY() > this.launchedCaptiveOriginY + 40.0D) {
            this.captiveUUID = null;
            if (launched.getVehicle() == this) {
                this.captiveReleaseInProgress = true;
                try {
                    launched.stopRiding();
                } finally {
                    this.captiveReleaseInProgress = false;
                }
            }
            this.launchedCaptiveUUID = null;
        }
    }

    private void tickCaptive() {
        LivingEntity captive = this.getCaptive();
        if (captive == null) {
            this.captiveUUID = null;
            this.captiveEscapeLocked = false;
            this.captiveTicks = 0;
            return;
        }
        if (!captive.isAlive()) {
            this.releaseCaptive(false);
            return;
        }
        captive.setNoGravity(true);
        captive.setDeltaMovement(Vec3.ZERO);
        if (captive instanceof net.minecraft.world.entity.Mob mob) {
            mob.getNavigation().stop();
            mob.setTarget(null);
        }
        if (this.captiveTicks % 20 == 0) {
            Vec3 seat = this.getPouchPos().add(0.0D, -0.2D, 0.0D);
            if (captive.distanceToSqr(seat) > 4.0D) {
                if (captive instanceof ServerPlayer serverPlayer) {
                    serverPlayer.connection.teleport(seat.x, seat.y, seat.z,
                            serverPlayer.getYRot(), serverPlayer.getXRot());
                } else {
                    captive.moveTo(seat.x, seat.y, seat.z,
                            captive.getYRot(), captive.getXRot());
                }
            }
        }
        this.captiveTicks++;
        if (!this.captiveEscapeLocked && this.captiveTicks % 20 == 0
                && this.random.nextFloat() < 0.10F) {
            this.releaseCaptive(true);
        }
    }

    public static void awardAdvancement(ServerPlayer player, String id) {
        var advancement = player.server.getAdvancements().getAdvancement(
                new ResourceLocation(ChineseweaponsMod.MODID, id));
        if (advancement != null) {
            player.getAdvancements().award(advancement, "code");
        }
    }

    public boolean hasOperator() {
        return !this.entityData.get(DATA_OPERATOR).isEmpty();
    }

    public boolean isOperating(Player player) {
        return player != null && !this.entityData.get(DATA_OPERATOR).isEmpty()
                && this.entityData.get(DATA_OPERATOR).equals(player.getUUID().toString());
    }

    public TrebuchetBombKind getLoadedKind() {
        return TrebuchetBombKind.byId(this.entityData.get(DATA_KIND));
    }

    public ItemStack getLoadedStack() {
        if (this.hasBlockAmmo()) {
            return new ItemStack(this.getBlockAmmo().getBlock());
        }
        TrebuchetBombEntity ammo = this.getAmmoEntity();
        if (ammo != null) {
            return ammo.getItemStack();
        }
        return switch (this.getLoadedKind()) {
            case CHINA_CALTROP -> new ItemStack(
                    net.mirrorloong.chineseweapons.init.ChineseweaponsModItems.CHINA_CALTROP.get());
            case IRON_CALTROP -> new ItemStack(
                    net.mirrorloong.chineseweapons.init.ChineseweaponsModItems.IRON_CALTROP.get());
            case SMOKE_BALL -> new ItemStack(
                    net.mirrorloong.chineseweapons.init.ChineseweaponsModItems.TRACTION_TREBUCHET_SHOOT.get());
        };
    }

    public boolean isLoaded() {
        return this.entityData.get(DATA_LOADED);
    }

    public float getHealth() {
        return this.entityData.get(DATA_HEALTH);
    }

    public void setHealth(float health) {
        this.health = health;
        this.entityData.set(DATA_HEALTH, health);
    }

    public ItemStack getStoredItem() {
        return this.storedItem.copy();
    }

    public void setStoredItem(ItemStack stack) {
        this.storedItem = stack.copy();
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction moveFunction) {
        Vec3 pos = this.getPouchPos().add(0.0D, -0.2D, 0.0D);
        moveFunction.accept(passenger, pos.x, pos.y, pos.z);
    }

    public Vec3 getPouchPos() {
        float yaw = this.getYRot() * (float) Math.PI / 180.0F;
        Vec3 right = new Vec3(Math.cos(yaw), 0.0D, Math.sin(yaw));
        return this.position()
                .add(right.scale(-0.0312D))
                .add(this.getForward().scale(4.1606D))
                .add(0.0D, 1.2353D, 0.0D);
    }

    public Vec3 getReleaseArcPos() {
        //release 动画时间
        double time = Mth.clamp((57 - this.releaseTicks) / 20.0D, 0.0D, 2.8333D);
        double throwX = Math.toRadians(-17.5D + sampleKeyframes(time,
                new double[][]{{0.0D, 0.0D}, {0.375D, 10.0D}, {0.625D, 7.5D},
                        {0.9583D, -95.0D}, {1.2083D, -95.0D}, {1.4583D, 0.0D},
                        {1.9167D, 0.0D}}));
        double stoneX = Math.toRadians(sampleKeyframes(time,
                new double[][]{{0.2083D, 0.0D}, {0.625D, 35.0D}, {0.8333D, 35.0D},
                        {1.25D, -42.5D}, {1.6667D, 20.0D}, {2.125D, 5.0D},
                        {2.375D, 20.0D}}));
        double pouchZ = Math.toRadians(sampleKeyframes(time,
                new double[][]{{0.625D, 0.0D}, {0.9583D, 82.5D}, {1.9167D, 82.5D},
                        {2.375D, 82.5D}}));
        double pouchY = Math.toRadians(sampleKeyframes(time,
                new double[][]{{0.625D, 0.0D}, {1.9167D, -17.5D}, {2.375D, 10.0D}}));

        // pouch_2 几何中心
        double px = 4.4571D;
        double py = 0.851D;
        double pz = 0.0D;

        double cosZ = Math.cos(pouchZ);
        double sinZ = Math.sin(pouchZ);
        double rx = px * cosZ - py * sinZ;
        double ry = px * sinZ + py * cosZ;
        px = rx;
        py = ry;

        double cosY = Math.cos(pouchY);
        double sinY = Math.sin(pouchY);
        rx = px * cosY + pz * sinY;
        double rz = -px * sinY + pz * cosY;
        px = rx;
        pz = rz;

        // pouch_2 pivot -> stone_pouch
        px += -4.4571D;
        py += 14.578D;

        // stone_pouch 旋转 -> throw_arm
        double cosS = Math.cos(stoneX);
        double sinS = Math.sin(stoneX);
        ry = py * cosS - pz * sinS;
        rz = py * sinS + pz * cosS;
        py = ry;
        pz = rz;
        px += 0.18D;
        py += 67.0476D;
        pz += -42.1344D;

        // throw_arm 旋转 -> root
        double cosT = Math.cos(throwX);
        double sinT = Math.sin(throwX);
        ry = py * cosT - pz * sinT;
        rz = py * sinT + pz * cosT;
        py = ry;
        pz = rz;
        px += -19.68D;
        py += -85.1536D;
        pz += 16.2243D;

        // root pivot -> 模型空间 -> 世界局部坐标
        px += 19.0D;
        py += 24.0D;
        pz += -18.0D;
        px /= 16.0D;
        py /= 16.0D;
        pz /= 16.0D;

        float yaw = this.getYRot() * (float) Math.PI / 180.0F;
        Vec3 right = new Vec3(Math.cos(yaw), 0.0D, Math.sin(yaw));
        return this.position()
                .add(right.scale(px))
                .add(this.getForward().scale(-pz))
                .add(0.0D, 1.5D - py, 0.0D);
    }

    private static double sampleKeyframes(double time, double[][] frames) {
        if (time <= frames[0][0]) {
            return frames[0][1];
        }
        if (time >= frames[frames.length - 1][0]) {
            return frames[frames.length - 1][1];
        }
        for (int i = 0; i < frames.length - 1; i++) {
            if (time <= frames[i + 1][0]) {
                double p = (time - frames[i][0]) / (frames[i + 1][0] - frames[i][0]);
                double p0 = i > 0 ? frames[i - 1][1] : frames[i][1];
                double p1 = frames[i][1];
                double p2 = frames[i + 1][1];
                double p3 = i + 2 < frames.length ? frames[i + 2][1] : frames[i + 1][1];
                return Mth.catmullrom((float) p, (float) p0, (float) p1,
                        (float) p2, (float) p3);
            }
        }
        return frames[frames.length - 1][1];
    }

    public Vec3 getRopeMainPos() {
        Vec3 forward = this.getForward();
        return this.position().subtract(forward.scale(2.2D)).add(0.0D, 1.4D, 0.0D);
    }

    public Vec3 getForward() {
        float yaw = this.getYRot() * (float) Math.PI / 180.0F;
        return new Vec3(-Math.sin(yaw), 0.0D, Math.cos(yaw));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.updateClientAnimations();
            return;
        }
        this.ensureParts();
        this.tickVerticalGravity();
        this.tickPendingCaptive();
        this.tickLaunchedCaptive();
        this.tickCaptive();
        if (this.recoverTicks > 0) {
            this.tickRecover();
            return;
        }
        if (this.restoreDockedBomb) {
            this.restoreDockedBomb = false;
            if (this.isLoaded() && !this.hasBlockAmmo() && this.getAmmoEntity() == null) {
                this.spawnDockedBomb();
            } else if (this.isLoaded() && this.hasBlockAmmo()
                    && this.getBlockAmmoEntity() == null) {
                this.spawnDockedBlock();
            }
        }
        if (this.explosionShieldTicks > 0) {
            this.explosionShieldTicks--;
        }
        this.tickEntering();
        if (this.getState() == STATE_LOADING) {
            this.tickLoading();
        } else if (this.getState() == STATE_OPERATING) {
            this.tickOperating();
        } else if (this.getState() == STATE_TOWED) {
            this.tickTowed();
        } else if (this.getState() == STATE_FIRING) {
            int elapsed = 57 - this.releaseTicks;
            if (this.pendingLaunchCaptiveUUID != null) {
                LivingEntity captive = this.getCaptive();
                if (!this.pendingLaunchDone) {
                    if (captive == null) {
                        this.pendingLaunchDone = true;
                        this.pendingLaunchCaptiveUUID = null;
                    } else if (elapsed >= 23) {
                        this.pendingLaunchDone = true;
                        this.launchCaptive(captive);
                    }
                }
            } else if (this.pendingLaunchBlock) {
                BlockState blockState = this.getBlockAmmo();
                if (!this.pendingLaunchDone) {
                    if (blockState.isAir()) {
                        this.pendingLaunchDone = true;
                    } else if (elapsed >= 23) {
                        this.pendingLaunchDone = true;
                        Vec3 arc = this.getReleaseArcPos();
                        Player launcher = this.launchPlayerUUID == null ? null
                                : this.level().getPlayerByUUID(this.launchPlayerUUID);
                        LivingEntity owner = launcher;
                        if (this.level() instanceof ServerLevel serverLevel) {
                            BlockDisguiseEntity.spawnFromTrebuchet(serverLevel, blockState, owner,
                                    arc, this.getLaunchVelocity());
                        }
                        this.discardBlockAmmoEntity();
                        this.entityData.set(DATA_BLOCK_AMMO, Blocks.AIR.defaultBlockState());
                        this.entityData.set(DATA_LOADED, false);
                        this.sendFiringShake();
                    }
                }
            } else {
                TrebuchetBombEntity ammo = this.getAmmoEntity();
                if (!this.pendingLaunchDone) {
                    if (ammo == null) {
                        this.pendingLaunchDone = true;
                        this.entityData.set(DATA_LOADED, false);
                    } else {
                        ammo.setPos(this.getReleaseArcPos().x, this.getReleaseArcPos().y,
                                this.getReleaseArcPos().z);
                        if (elapsed >= 23) {
                            this.pendingLaunchDone = true;
                            ammo.launch(this.getLaunchVelocity());
                            this.sendFiringShake();
                            this.entityData.set(DATA_LOADED, false);
                        }
                    }
                }
            }
            if (--this.releaseTicks <= 0) {
                this.setState(STATE_IDLE);
                this.firingPlayerUUID = null;
                this.launchPlayerUUID = null;
                this.pendingLaunchCaptiveUUID = null;
                this.pendingLaunchBlock = false;
            }
        }
        if (this.health <= 0.0F) {
            this.dropAndDiscard();
        }
    }

    private Vec3 getLaunchVelocity() {
        double range = Math.max(2.0D, Math.min(120, this.pendingLaunchChargeTicks));
        double gravity = 0.04D;
        double angle = Math.PI / 4.0D;
        double speed = Math.sqrt(range * gravity / Math.sin(2.0D * angle));
        Vec3 forward = this.getForward().scale(-1.0D);
        return forward.scale(speed * Math.cos(angle))
                .add(0.0D, speed * Math.sin(angle), 0.0D);
    }

    private void launchCaptive(LivingEntity captive) {
        Vec3 launchPos = this.getReleaseArcPos();
        this.captiveReleaseInProgress = true;
        try {
            captive.stopRiding();
        } finally {
            this.captiveReleaseInProgress = false;
        }
        captive.setNoGravity(false);
        if (captive instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.teleport(launchPos.x, launchPos.y, launchPos.z,
                    serverPlayer.getYRot(), serverPlayer.getXRot());
        } else {
            captive.setPos(launchPos.x, launchPos.y, launchPos.z);
        }
        captive.setDeltaMovement(this.getLaunchVelocity());
        captive.hurtMarked = true;
        this.launchedCaptiveUUID = captive.getUUID();
        this.launchedCaptiveOriginY = launchPos.y;
        this.captiveUUID = null;
        this.captiveEscapeLocked = false;
        this.captiveTicks = 0;
        this.pendingLaunchCaptiveUUID = null;
        this.sendFiringShake();
        if (this.launchPlayerUUID != null && this.level() instanceof ServerLevel serverLevel) {
            ServerPlayer launcher = serverLevel.getServer().getPlayerList()
                    .getPlayer(this.launchPlayerUUID);
            if (launcher != null) {
                awardAdvancement(launcher, "to_the_sky");
            }
        }
    }

    private void updateClientAnimations() {
        boolean loading = this.getState() == STATE_LOADING;
        boolean firing = this.getState() == STATE_FIRING;
        boolean loaded = this.isLoaded() && !loading;
        boolean captive = !this.getPassengers().isEmpty();
        if (this.getState() == STATE_TOWED && this.isTowMoving()) {
            this.goAnimation.animateWhen(true, this.tickCount);
            this.chargeAnimation.stop();
            this.okChargeAnimation.stop();
            this.loadAnimation.stop();
            this.releaseAnimation.stop();
            return;
        }
        this.goAnimation.stop();
        if (firing) {
            this.releaseAnimation.animateWhen(true, this.tickCount);
            this.chargeAnimation.stop();
            this.okChargeAnimation.stop();
            return;
        }
        this.releaseAnimation.stop();
        if (loading && this.clientLoadStartTick < 0) {
            this.clientLoadStartTick = this.tickCount;
        } else if (!loading) {
            this.clientLoadStartTick = -1;
        }
        if (captive) {
            if (this.clientCaptiveStartTick < 0) {
                this.clientCaptiveStartTick = this.tickCount;
            }
            boolean putboom = this.tickCount - this.clientCaptiveStartTick < 11;
            this.loadAnimation.animateWhen(putboom, this.tickCount);
            this.chargeAnimation.stop();
            this.okChargeAnimation.animateWhen(!putboom, this.tickCount);
            return;
        }
        this.clientCaptiveStartTick = -1;
        boolean showLoad = loading && this.clientLoadStartTick >= 0
                && this.tickCount - this.clientLoadStartTick >= 39;
        this.loadAnimation.animateWhen(showLoad, this.tickCount);
        this.chargeAnimation.animateWhen(!showLoad && (loading || (!loaded && !loading)),
                this.tickCount);
        this.okChargeAnimation.animateWhen(loaded && !showLoad, this.tickCount);
    }

    private void ensureParts() {
        if (this.partsSpawned) {
            return;
        }
        this.partsSpawned = true;
        this.spawnPart("body", 0.0D, 0.5D, 0.0625D, 2.625F, 1.0F, 4.625F);
        this.spawnPart("throw_arm", 0.0D, 3.3D, 0.8D, 0.7142F, 3.6F, 1.0F);
        this.spawnPart("pouch_2", -0.0312D, 1.2353D, 4.1606D, 0.7015F, 0.3343F, 0.6422F);
        this.spawnPart("rope_main", 0.0D, 5.324D, -1.7856D, 0.4375F, 2.7154F, 0.6704F);
        this.spawnPart("wheel_front", 0.0D, 0.25D, 1.8125D, 3.125F, 0.75F, 0.75F);
        this.spawnPart("wheel_behind", 0.0D, 0.25D, -1.625D, 3.125F, 0.75F, 0.75F);
    }

    private void spawnPart(String name, double x, double y, double z,
                           float width, float height, float length) {
        TractionTrebuchetPartEntity part = TractionTrebuchetPartEntity.create(
                this.level(), this, name, new Vec3(x, y, z), width, height, length);
        if (part != null) {
            this.parts.add(part);
            this.level().addFreshEntity(part);
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!this.level().isClientSide) {
            for (TractionTrebuchetPartEntity part : this.parts) {
                part.discard();
            }
            this.parts.clear();
        }
        super.remove(reason);
    }

    private void tickLoading() {
        Player player = this.loadingPlayerUUID == null ? null : this.level().getPlayerByUUID(this.loadingPlayerUUID);
        if (player != null) {
            player.setDeltaMovement(Vec3.ZERO);
            player.fallDistance = 0.0F;
            if (player.distanceToSqr(this.loadX, this.loadY, this.loadZ) > 0.01D) {
                player.teleportTo(this.loadX, this.loadY, this.loadZ);
            }
        }
        if (--this.loadingTicks > 0) {
            return;
        }
        this.entityData.set(DATA_LOADED, true);
        this.setState(STATE_IDLE);
        if (!this.hasBlockAmmo()) {
            this.spawnDockedBomb();
        } else {
            this.spawnDockedBlock();
        }
        this.level().playSound(null, this.blockPosition(), SoundEvents.ZOMBIE_ATTACK_IRON_DOOR,
                SoundSource.BLOCKS, 0.9F, 1.2F);
        this.sendShake(8.0D, 0.50F);
    }

    private void spawnDockedBlock() {
        if (!this.hasBlockAmmo()) {
            return;
        }
        BlockDisguiseEntity display = ChineseweaponsModEntities.BLOCK_DISGUISE.get().create(this.level());
        if (display == null) {
            return;
        }
        display.setBlockState(this.getBlockAmmo());
        display.setDocked(this);
        this.level().addFreshEntity(display);
        this.blockAmmoEntityId = display.getId();
    }

    private BlockDisguiseEntity getBlockAmmoEntity() {
        if (this.blockAmmoEntityId < 0) {
            return null;
        }
        Entity entity = this.level().getEntity(this.blockAmmoEntityId);
        return entity instanceof BlockDisguiseEntity block ? block : null;
    }

    private void discardBlockAmmoEntity() {
        BlockDisguiseEntity display = this.getBlockAmmoEntity();
        if (display != null) {
            display.discard();
        }
        this.blockAmmoEntityId = -1;
    }

    private void spawnDockedBomb() {
        TrebuchetBombEntity bomb = ChineseweaponsModEntities.TREBUCHET_BOMB.get().create(this.level());
        if (bomb == null) {
            return;
        }
        bomb.setKind(this.getLoadedKind());
        bomb.setDocked(this);
        if (this.loadingPlayerUUID != null) {
            Player loader = this.level().getPlayerByUUID(this.loadingPlayerUUID);
            if (loader != null) {
                bomb.setOwner(loader);
            }
        }
        this.level().addFreshEntity(bomb);
        this.ammoEntityId = bomb.getId();
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CRIT,
                    this.getPouchPos().x, this.getPouchPos().y, this.getPouchPos().z,
                    8, 0.2D, 0.2D, 0.2D, 0.02D);
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        return this.interactPart(player, hand, "body");
    }

    public InteractionResult interactPart(Player player, InteractionHand hand, String part) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        if (this.isOperating(player) && !player.isShiftKeyDown()
                && player.getItemInHand(hand).is(Items.SPYGLASS)) {
            return InteractionResult.PASS;
        }
        if (this.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (this.getState() == STATE_LOADING) {
            return InteractionResult.CONSUME;
        }
        if (this.getState() == STATE_FIRING) {
            return InteractionResult.CONSUME;
        }

        ItemStack held = player.getItemInHand(hand);
        if (player.isShiftKeyDown() && held.getItem() instanceof TrebuchetBombItem) {
            return InteractionResult.PASS;
        }

        if (this.isOperating(player)) {
            if (player.isShiftKeyDown()) {
                this.releaseOperating();
                return InteractionResult.CONSUME;
            }
            if (held.is(Items.SPYGLASS)) {
                return InteractionResult.PASS;
            }
            return InteractionResult.CONSUME;
        }

        if (player.isShiftKeyDown()) {
            if (this.towPlayerUUID == null && this.hasReadyShot()
                    && player instanceof ServerPlayer serverPlayer) {
                this.fire(serverPlayer);
                return InteractionResult.CONSUME;
            }
            if (this.towPlayerUUID != null) {
                this.toggleTow(player);
                return InteractionResult.CONSUME;
            }
            if (!this.isNearRope(player) || !this.hasLead(player)) {
                return InteractionResult.PASS;
            }
            this.toggleTow(player);
            return InteractionResult.CONSUME;
        }

        if (part.equals("pouch_2")) {
            if (held.getItem() instanceof TrebuchetBombItem bomb && !this.isLoaded()) {
                if (TrebuchetBombItem.isActive(held)) {
                    return InteractionResult.PASS;
                }
                this.startLoading(player, bomb.getKind(), held, hand);
                return InteractionResult.CONSUME;
            }
            if (held.getItem() instanceof BlockItem blockItem && !this.isLoaded()) {
                this.startLoadingBlock(player, blockItem.getBlock().defaultBlockState(), held, hand);
                return InteractionResult.CONSUME;
            }
            if (held.isEmpty() && this.isLoaded()) {
                this.unloadAmmo(player);
                return InteractionResult.CONSUME;
            }
            if (held.isEmpty() && this.isNearOperatingSide(player)) {
                this.startOperating(player);
                return InteractionResult.CONSUME;
            }
            return InteractionResult.PASS;
        }

        if (held.isEmpty() && this.isNearOperatingSide(player)) {
            this.startOperating(player);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    private boolean isNearOperatingSide(Player player) {
        return player.distanceToSqr(this) <= 16.0D;
    }

    private void unloadAmmo(Player player) {
        if (this.hasBlockAmmo()) {
            this.discardBlockAmmoEntity();
            ItemStack blockStack = new ItemStack(this.getBlockAmmo().getBlock());
            if (!player.getInventory().add(blockStack)) {
                player.drop(blockStack, false);
            }
            this.entityData.set(DATA_BLOCK_AMMO, Blocks.AIR.defaultBlockState());
        }
        TrebuchetBombEntity ammo = this.getAmmoEntity();
        if (ammo != null) {
            ItemStack stack = ammo.getItemStack();
            if (!player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
            ammo.discard();
        }
        this.entityData.set(DATA_LOADED, false);
        this.ammoEntityId = -1;
        this.chargeTicks = 0;
        this.entityData.set(DATA_CHARGE, 0);
        this.releaseOperating();
        this.setState(STATE_IDLE);
    }

    private boolean hasLead(Player player) {
        return player.getMainHandItem().is(Items.LEAD) || player.getOffhandItem().is(Items.LEAD);
    }

    private boolean consumeLead(Player player) {
        if (player.getMainHandItem().is(Items.LEAD)) {
            if (!player.getAbilities().instabuild) {
                player.getMainHandItem().shrink(1);
                this.towLeadConsumed = true;
            }
            return true;
        }
        if (player.getOffhandItem().is(Items.LEAD)) {
            if (!player.getAbilities().instabuild) {
                player.getOffhandItem().shrink(1);
                this.towLeadConsumed = true;
            }
            return true;
        }
        return false;
    }

    private void returnLead(Player player) {
        if (!this.towLeadConsumed) {
            return;
        }
        this.towLeadConsumed = false;
        ItemStack lead = new ItemStack(Items.LEAD);
        if (player == null || !player.getInventory().add(lead)) {
            if (player != null) {
                player.drop(lead, false);
            } else {
                this.spawnAtLocation(lead);
            }
        }
    }

    public boolean isTowedBy(Player player) {
        return player != null && player.getUUID().toString().equals(
                this.entityData.get(DATA_TOW_PLAYER));
    }

    private boolean isNearRope(Player player) {
        Vec3 rope = this.getRopeMainPos();
        Vec3 eye = player.getEyePosition();
        Vec3 toRope = new Vec3(rope.x - eye.x, 0.0D, rope.z - eye.z);
        Vec3 look = new Vec3(player.getLookAngle().x, 0.0D, player.getLookAngle().z);
        if (toRope.lengthSqr() < 1.0E-4D || look.lengthSqr() < 1.0E-4D) {
            return false;
        }
        return toRope.length() <= 3.0D && look.normalize().dot(toRope.normalize()) >= 0.15D;
    }

    private void startLoading(Player player, TrebuchetBombKind kind, ItemStack stack, InteractionHand hand) {
        this.entityData.set(DATA_KIND, (byte) kind.ordinal());
        this.entityData.set(DATA_BLOCK_AMMO, Blocks.AIR.defaultBlockState());
        this.chargeTicks = 0;
        this.entityData.set(DATA_CHARGE, 0);
        this.setState(STATE_LOADING);
        this.loadingTicks = 50;
        this.loadingPlayerUUID = player.getUUID();
        this.loadX = player.getX();
        this.loadY = player.getY();
        this.loadZ = player.getZ();
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        this.level().playSound(null, this.blockPosition(), ChineseweaponsMod.LOAD_AMMUNITION.get(),
                SoundSource.BLOCKS, 0.9F, 1.0F);
        this.sendShake(8.0D, 0.60F);
    }

    private void startLoadingBlock(Player player, BlockState state, ItemStack stack, InteractionHand hand) {
        if (state.isAir()) {
            return;
        }
        this.entityData.set(DATA_BLOCK_AMMO, state);
        this.chargeTicks = 0;
        this.entityData.set(DATA_CHARGE, 0);
        this.setState(STATE_LOADING);
        this.loadingTicks = 50;
        this.loadingPlayerUUID = player.getUUID();
        this.loadX = player.getX();
        this.loadY = player.getY();
        this.loadZ = player.getZ();
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        this.level().playSound(null, this.blockPosition(), ChineseweaponsMod.LOAD_AMMUNITION.get(),
                SoundSource.BLOCKS, 0.9F, 1.0F);
        this.sendShake(8.0D, 0.60F);
    }

    public void startOperating(Player player) {
        if (this.getState() != STATE_IDLE || this.enteringPlayerUUID != null) {
            return;
        }
        if (!this.hasReadyShot()) {
            this.chargeTicks = 0;
            this.entityData.set(DATA_CHARGE, 0);
        }
        this.chargePlayerUUID = player.getUUID();
        this.baseYaw = this.getYRot();
        Vec3 back = this.position().subtract(this.getForward().scale(2.9D));
        this.operateAnchor = new Vec3(back.x, player.getY(), back.z);
        this.enteringPlayerUUID = player.getUUID();
        this.enteringStartPos = player.position();
        this.enteringTicks = 0;
        this.enteringDuration = Mth.clamp((int) (player.position().distanceTo(this.operateAnchor) / 0.22D),
                8, 24);
    }

    private void tickEntering() {
        if (this.enteringPlayerUUID == null) {
            return;
        }
        Player player = this.level().getPlayerByUUID(this.enteringPlayerUUID);
        if (player == null || player.isSpectator() || player.isShiftKeyDown()
                || player.distanceToSqr(this) > 64.0D) {
            this.enteringPlayerUUID = null;
            this.enteringStartPos = null;
            this.operateAnchor = null;
            this.chargePlayerUUID = null;
            return;
        }
        this.enteringTicks++;
        float progress = Math.min(1.0F, this.enteringTicks / (float) this.enteringDuration);
        float eased = progress * progress * (3.0F - 2.0F * progress);
        Vec3 next = this.enteringStartPos.lerp(this.operateAnchor, eased);
        this.moveOperatorTo(player, next);
        if (progress < 1.0F) {
            return;
        }
        this.enteringPlayerUUID = null;
        this.enteringStartPos = null;
        this.entityData.set(DATA_OPERATOR, player.getUUID().toString());
        this.entityData.set(DATA_WINDING, false);
        this.setState(STATE_OPERATING);
        if (player instanceof ServerPlayer serverPlayer) {
            awardAdvancement(serverPlayer, "first_trebuchet_operate");
            serverPlayer.displayClientMessage(Component.translatable(this.isLoaded()
                    ? "message.chineseweapons.traction_trebuchet.press_back"
                    : "message.chineseweapons.traction_trebuchet.no_ammo"), true);
        }
    }

    private void moveOperatorTo(Player operator, Vec3 next) {
        operator.setPos(next.x, next.y, next.z);
        operator.setDeltaMovement(Vec3.ZERO);
        operator.fallDistance = 0.0F;
        if (operator instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.teleport(next.x, next.y, next.z,
                    serverPlayer.getYRot(), serverPlayer.getXRot());
        }
    }

    public void setWinding(boolean winding) {
        if (winding && !this.isLoaded() && this.getCaptive() == null) {
            this.entityData.set(DATA_WINDING, false);
            return;
        }
        if (this.getState() != STATE_OPERATING) {
            return;
        }
        this.entityData.set(DATA_WINDING, winding);
    }

    private void tickOperating() {
        String uuid = this.entityData.get(DATA_OPERATOR);
        Player operator = null;
        try {
            operator = uuid.isEmpty() ? null : this.level().getPlayerByUUID(UUID.fromString(uuid));
        } catch (IllegalArgumentException ignored) {
        }
        if (operator == null || operator.isSpectator() || operator.distanceToSqr(this) > 64.0D
                || operator.isShiftKeyDown()) {
            this.releaseOperating();
            return;
        }
        if (this.isLoaded() && !this.hasBlockAmmo() && this.getAmmoEntity() == null) {
            this.entityData.set(DATA_LOADED, false);
        }
        double dx = operator.getX() - this.getX();
        double dz = operator.getZ() - this.getZ();
        float radialYaw = dx * dx + dz * dz < 1.0E-4D
                ? this.baseYaw
                : (float) (Math.atan2(-dx, dz) * (180.0D / Math.PI)) + 180.0F;
        float fineYaw = Mth.clamp(Mth.wrapDegrees(operator.getYRot() - radialYaw),
                -MAX_AIM_YAW, MAX_AIM_YAW);
        this.setYRot(Mth.rotLerp(0.35F, this.getYRot(), radialYaw + fineYaw));

        MobEffectInstance slow = operator.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
        if (slow == null || slow.getDuration() <= 1) {
            operator.addEffect(new MobEffectInstance(
                    MobEffects.MOVEMENT_SLOWDOWN, 40, 3, false, false));
        }
        if (this.isWinding() && (this.isLoaded() || this.getCaptive() != null)) {
            this.chargeTicks = Math.min(120, this.chargeTicks + 1);
            this.entityData.set(DATA_CHARGE, this.chargeTicks);
        }
    }

    public void releaseOperating() {
        if (this.getState() == STATE_OPERATING) {
            this.setState(STATE_IDLE);
        }
        this.entityData.set(DATA_OPERATOR, "");
        this.entityData.set(DATA_WINDING, false);
        this.enteringPlayerUUID = null;
        this.enteringStartPos = null;
        this.chargePlayerUUID = null;
        this.operateAnchor = null;
        if (this.getChargeTicks() < MIN_READY_CHARGE) {
            this.chargeTicks = 0;
            this.entityData.set(DATA_CHARGE, 0);
        }
    }

    public void fire(ServerPlayer player) {
        boolean readyShot = this.hasReadyShot();
        if ((this.getState() != STATE_OPERATING && !readyShot)
                || this.getChargeTicks() <= 0) {
            return;
        }
        LivingEntity captive = this.getCaptive();
        TrebuchetBombEntity ammo = this.getAmmoEntity();
        boolean blockAmmo = this.hasBlockAmmo();
        if (captive == null && !blockAmmo && (!this.isLoaded() || ammo == null)) {
            if (this.isLoaded()) {
                this.entityData.set(DATA_LOADED, false);
            }
            return;
        }
        this.health = Math.max(0.0F, this.health - 20.0F);
        this.entityData.set(DATA_HEALTH, this.health);
        if (this.health <= 0.0F) {
            this.dropAndDiscard();
            return;
        }
        int ticks = Math.max(1, Math.min(120, this.getChargeTicks()));
        this.pendingLaunchChargeTicks = ticks;
        this.firingPlayerUUID = player == null ? null : player.getUUID();
        this.launchPlayerUUID = player == null ? null : player.getUUID();
        this.pendingLaunchCaptiveUUID = captive == null ? null : captive.getUUID();
        this.pendingLaunchBlock = blockAmmo;
        this.pendingLaunchDone = false;
        if (ammo != null) {
            ammo.setExcludedTrebuchet(this);
            ammo.setTrebuchetShot(true);
            if (player != null) {
                ammo.setOwner(player);
            }
        }

        this.entityData.set(DATA_CHARGE, 0);
        this.entityData.set(DATA_OPERATOR, "");
        this.entityData.set(DATA_WINDING, false);
        this.chargeTicks = 0;
        this.chargePlayerUUID = null;
        this.releaseTicks = 57;
        this.setState(STATE_FIRING);
        this.level().playSound(null, this.blockPosition(), SoundEvents.CROSSBOW_SHOOT,
                SoundSource.BLOCKS, 1.2F, 0.7F);
    }

    public TrebuchetBombEntity getAmmoEntity() {        if (this.ammoEntityId < 0) {
            return null;
        }
        Entity entity = this.level().getEntity(this.ammoEntityId);
        return entity instanceof TrebuchetBombEntity bomb ? bomb : null;
    }

    private void toggleTow(Player player) {
        if (this.towPlayerUUID != null) {
            this.returnLead(player);
            this.towPlayerUUID = null;
            this.entityData.set(DATA_TOW_PLAYER, "");
            this.entityData.set(DATA_TOW_MOVING, false);
            this.setState(STATE_IDLE);
            return;
        }
        if (!this.consumeLead(player)) {
            return;
        }
        this.chargeTicks = 0;
        this.entityData.set(DATA_CHARGE, 0);
        this.towPlayerUUID = player.getUUID();
        this.entityData.set(DATA_TOW_PLAYER, player.getUUID().toString());
        this.entityData.set(DATA_TOW_MOVING, false);
        this.setState(STATE_TOWED);
        this.level().playSound(null, this.blockPosition(), SoundEvents.LEASH_KNOT_PLACE,
                SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    private void tickTowed() {
        Player player = this.towPlayerUUID == null ? null : this.level().getPlayerByUUID(this.towPlayerUUID);
        if (player == null || player.distanceToSqr(this) > 225.0D) {
            this.returnLead(player);
            this.towPlayerUUID = null;
            this.entityData.set(DATA_TOW_PLAYER, "");
            this.entityData.set(DATA_TOW_MOVING, false);
            this.entityData.set(DATA_TOW_MOVING, false);
            this.setState(STATE_IDLE);
            return;
        }
        Vec3 target = player.position();
        Vec3 direction = target.subtract(this.position());
        boolean moving = direction.lengthSqr() > 36.0D;
        this.entityData.set(DATA_TOW_MOVING, moving);
        if (moving) {
            float targetYaw = (float) (Math.atan2(-direction.x, direction.z)
                    * (180.0D / Math.PI)) + 180.0F;
            float deltaYaw = Mth.wrapDegrees(targetYaw - this.getYRot());
            this.setYRot(this.getYRot() + Mth.clamp(deltaYaw, -3.0F, 3.0F));
            Vec3 step = direction.normalize().scale(0.24D);
            this.move(MoverType.SELF, new Vec3(step.x, 0.0D, step.z));
        }
    }

    public boolean isChargingPlayer(Player player) {
        return this.isOperating(player)
                && (this.getCaptive() != null || this.hasBlockAmmo()
                || (this.isLoaded() && this.getAmmoEntity() != null));
    }

    public static TractionTrebuchetEntity findOperating(Player player) {
        if (player == null) {
            return null;
        }
        for (TractionTrebuchetEntity trebuchet : player.level().getEntitiesOfClass(
                TractionTrebuchetEntity.class, player.getBoundingBox().inflate(8.0D))) {
            if (trebuchet.isOperating(player)) {
                return trebuchet;
            }
        }
        return null;
    }

    public static TractionTrebuchetEntity findCharging(Player player) {
        if (player == null) {
            return null;
        }
        for (TractionTrebuchetEntity trebuchet : player.level().getEntitiesOfClass(
                TractionTrebuchetEntity.class, player.getBoundingBox().inflate(8.0D))) {
            if (trebuchet.isChargingPlayer(player)) {
                return trebuchet;
            }
        }
        return null;
    }

    public static TractionTrebuchetEntity findTarget(Player player) {
        if (player == null) {
            return null;
        }
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getLookAngle().scale(6.0D));
        TractionTrebuchetEntity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (TractionTrebuchetEntity trebuchet : player.level().getEntitiesOfClass(
                TractionTrebuchetEntity.class, player.getBoundingBox().inflate(6.0D))) {
            var hit = trebuchet.getBoundingBox().inflate(2.5D).clip(eye, end);
            if (hit.isEmpty()) {
                continue;
            }
            double distance = eye.distanceToSqr(hit.get());
            if (distance < bestDistance) {
                bestDistance = distance;
                best = trebuchet;
            }
        }
        if (best != null) {
            return best;
        }
        for (TractionTrebuchetPartEntity part : player.level().getEntitiesOfClass(
                TractionTrebuchetPartEntity.class, player.getBoundingBox().inflate(6.0D))) {
            var hit = part.getBoundingBox().inflate(0.2D).clip(eye, end);
            if (hit.isEmpty()) {
                continue;
            }
            Entity parent = player.level().getEntity(part.getParentId());
            if (!(parent instanceof TractionTrebuchetEntity trebuchet)) {
                continue;
            }
            double distance = eye.distanceToSqr(hit.get());
            if (distance < bestDistance) {
                bestDistance = distance;
                best = trebuchet;
            }
        }
        return best;
    }

    public void recover(Player player) {
        if (this.level().isClientSide || this.recoverTicks > 0
                || this.getState() == STATE_FIRING || this.getState() == STATE_LOADING
                || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        if (this.health <= 0.0F) {
            this.dropAndDiscard();
            return;
        }
        if (this.towPlayerUUID != null) {
            this.returnLead(player);
            this.towPlayerUUID = null;
            this.entityData.set(DATA_TOW_PLAYER, "");
            this.entityData.set(DATA_TOW_MOVING, false);
        }
        this.recoverPlayerUUID = serverPlayer.getUUID();
        this.recoverTicks = 60;
        this.recoverAnchor = serverPlayer.position();
        this.releaseOperating();
        this.setState(STATE_IDLE);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.WOODEN_TRAPDOOR_CLOSE, SoundSource.PLAYERS, 1.0F, 0.7F);
    }

    private void tickRecover() {
        ServerPlayer player = this.recoverPlayerUUID == null || !(this.level() instanceof ServerLevel serverLevel)
                ? null
                : serverLevel.getServer().getPlayerList().getPlayer(this.recoverPlayerUUID);
        if (player == null || !player.isAlive() || player.isSpectator()
                || player.level() != this.level()
                || player.distanceToSqr(this) > 64.0D) {
            this.recoverTicks = 0;
            this.recoverPlayerUUID = null;
            this.recoverAnchor = null;
            return;
        }
        if (this.recoverAnchor != null) {
            player.setDeltaMovement(Vec3.ZERO);
            if (player.distanceToSqr(this.recoverAnchor) > 0.09D) {
                player.connection.teleport(this.recoverAnchor.x, this.recoverAnchor.y,
                        this.recoverAnchor.z, player.getYRot(), player.getXRot());
            }
        }
        if (--this.recoverTicks <= 0) {
            this.finishRecover(player);
        } else if (this.recoverTicks % 10 == 0) {
            player.displayClientMessage(Component.translatable(
                    "message.chineseweapons.bed_crossbow.recover_status",
                    String.format("%.1f", this.recoverTicks / 20.0F) + "s"), true);
        }
    }

    private void finishRecover(ServerPlayer player) {
        this.recoverTicks = 0;
        this.recoverPlayerUUID = null;
        this.recoverAnchor = null;
        this.releaseCaptive(true);

        if (this.isLoaded()) {
            this.unloadAmmo(player);
        }
        ItemStack out = this.storedItem.isEmpty()
                ? new ItemStack(net.mirrorloong.chineseweapons.init.ChineseweaponsModItems.TRACTION_TREBUCHET.get())
                : this.storedItem.copy();
        int max = out.getMaxDamage();
        if (max > 0) {
            out.setDamageValue(Mth.clamp(max - (int) this.health, 0, max));
        }
        if (!player.getInventory().add(out)) {
            player.drop(out, false);
        }
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 1.0F, 0.9F);
        this.discard();
    }

    private void dropAndDiscard() {
        this.releaseCaptive(true);
        if (this.towLeadConsumed) {
            this.towLeadConsumed = false;
            this.spawnAtLocation(new ItemStack(Items.LEAD));
        }
        ItemStack out = this.storedItem.isEmpty()
                ? new ItemStack(net.mirrorloong.chineseweapons.init.ChineseweaponsModItems.TRACTION_TREBUCHET.get())
                : this.storedItem.copy();
        int max = out.getMaxDamage();
        if (max > 0) {
            out.setDamageValue(Mth.clamp(max - (int) this.health, 0, max));
        }
        this.spawnAtLocation(out);
        TrebuchetBombEntity ammo = this.getAmmoEntity();
        if (ammo != null) {
            this.spawnAtLocation(ammo.getItemStack());
            ammo.discard();
        } else if (this.hasBlockAmmo()) {
            this.discardBlockAmmoEntity();
            this.spawnAtLocation(new ItemStack(this.getBlockAmmo().getBlock()));
            this.entityData.set(DATA_BLOCK_AMMO, Blocks.AIR.defaultBlockState());
        }
        this.discard();
    }

    public void shieldExplosions(int ticks) {
        this.explosionShieldTicks = Math.max(this.explosionShieldTicks, ticks);
    }

    private void sendFiringShake() {
        this.sendShake(12.0D, 0.75F);
    }

    private void sendShake(double radius, float strength) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        double radiusSqr = radius * radius;
        for (ServerPlayer player : serverLevel.players()) {
            if (player.distanceToSqr(this) <= radiusSqr) {
                NetworkHandler.sendToPlayer(player, new BedCrossbowShakePacket(strength));
            }
        }
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        if (this.explosionShieldTicks > 0
                && source.is(net.minecraft.world.damagesource.DamageTypes.EXPLOSION)) {
            return false;
        }
        if (this.level().isClientSide || this.isRemoved()) {
            return false;
        }
        this.health -= amount;
        this.entityData.set(DATA_HEALTH, Math.max(0.0F, this.health));
        this.markHurt();
        if (this.health <= 0.0F) {
            this.dropAndDiscard();
        }
        return true;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.setHealth(tag.contains("Health") ? tag.getFloat("Health") : 6000.0F);
        this.setState(tag.getByte("State"));
        this.entityData.set(DATA_CHARGE, tag.getInt("Charge"));
        this.entityData.set(DATA_KIND, tag.getByte("Kind"));
        if (tag.contains("BlockAmmo")) {
            this.entityData.set(DATA_BLOCK_AMMO, net.minecraft.nbt.NbtUtils.readBlockState(
                    this.level().holderLookup(net.minecraft.core.registries.Registries.BLOCK),
                    tag.getCompound("BlockAmmo")));
        }
        this.entityData.set(DATA_LOADED, tag.getBoolean("Loaded"));
        this.chargeTicks = tag.getInt("Charge");
        this.loadingTicks = tag.getInt("LoadingTicks");
        this.ammoEntityId = tag.getInt("Ammo");
        this.baseYaw = tag.getFloat("BaseYaw");
        this.ammoEntityId = -1;
        this.blockAmmoEntityId = -1;
        this.restoreDockedBomb = this.isLoaded();
        if (this.getState() == STATE_OPERATING || this.getState() == STATE_FIRING
                || this.getState() == STATE_LOADING) {
            this.setState(STATE_IDLE);
            this.entityData.set(DATA_CHARGE, 0);
        }
        if (tag.contains("Stored")) {
            this.storedItem = ItemStack.of(tag.getCompound("Stored"));
        }
        if (tag.hasUUID("TowPlayer")) {
            this.towPlayerUUID = tag.getUUID("TowPlayer");
            this.entityData.set(DATA_TOW_PLAYER, this.towPlayerUUID.toString());
        }
        this.towLeadConsumed = tag.getBoolean("TowLeadConsumed");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("Health", this.health);
        tag.putByte("State", this.getState());
        tag.putInt("Charge", this.getChargeTicks());
        tag.putByte("Kind", this.entityData.get(DATA_KIND));
        if (this.hasBlockAmmo()) {
            tag.put("BlockAmmo", net.minecraft.nbt.NbtUtils.writeBlockState(this.getBlockAmmo()));
        }
        tag.putBoolean("Loaded", this.isLoaded());
        tag.putInt("LoadingTicks", this.loadingTicks);
        tag.putInt("Ammo", this.ammoEntityId);
        tag.putFloat("BaseYaw", this.baseYaw);
        if (!this.storedItem.isEmpty()) {
            tag.put("Stored", this.storedItem.save(new CompoundTag()));
        }
        if (this.towPlayerUUID != null) {
            tag.putUUID("TowPlayer", this.towPlayerUUID);
        }
        tag.putBoolean("TowLeadConsumed", this.towLeadConsumed);
    }
}
